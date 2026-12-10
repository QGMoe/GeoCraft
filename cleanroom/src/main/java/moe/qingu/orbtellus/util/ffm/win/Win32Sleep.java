/*
 * Copyright 2026 QGMoe
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * 版权所有 2026 QGMoe
 * 根据Apache许可证第2.0版（“本许可证”）许可；
 * 除非符合本许可证的规定，否则你不得使用此文件。
 * 你可以在此获取本许可证的副本：
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * 除非所适用法律要求或经书面同意，在本许可证下分发的软件是“按原样”分发的，
 * 没有任何形式的担保或条件，不论明示或默示。
 * 请查阅本许可证了解有关本许可证下许可和限制的具体要求。
 * 中文译文来自开放原子开源基金会，非官方译文，如有疑议请以英文原文为准
 */

package moe.qingu.orbtellus.util.ffm.win;

import javax.annotation.Nonnull;
import java.lang.foreign.*;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

import static java.lang.foreign.ValueLayout.*;

@SuppressWarnings("unused")
record Win32Sleep(@Nonnull Arena arena,
                         @Nonnull MemorySegment due,  //记住到点时间
                         @Nonnull MemorySegment timer)  //记住 CREATE 返回的句柄
        implements AutoCloseable{
    private static final int _创建高精度计时器标志_ = 0x00000002; //需要 Windows 10 1803及以上版本
    private static final int _计时器权限FLAGS_ = 0x1F0003;
    private static final int _计时器到点返回值_ = 0;
    private static final int _无限等待时长标志_ = -1;

    private static final MethodHandle CREATE;
    private static final MethodHandle SET;
    private static final MethodHandle WAIT;
    private static final MethodHandle CLOSE;

    private static final MethodHandle SLEEP;

    static {
        final Linker linker = Linker.nativeLinker();
        final SymbolLookup kernel32 = SymbolLookup.libraryLookup("kernel32", Arena.global());
        CREATE = linker.downcallHandle(kernel32.find("CreateWaitableTimerExW").orElseThrow(),
                FunctionDescriptor.of(ADDRESS, ADDRESS, ADDRESS, JAVA_INT, JAVA_INT));
        SET = linker.downcallHandle(kernel32.find("SetWaitableTimer").orElseThrow(),
                FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS, JAVA_INT, ADDRESS, ADDRESS, JAVA_INT));
        WAIT = linker.downcallHandle(kernel32.find("WaitForSingleObject").orElseThrow(),
                FunctionDescriptor.of(JAVA_INT, ADDRESS, JAVA_INT));
        CLOSE = linker.downcallHandle(kernel32.find("CloseHandle").orElseThrow(), FunctionDescriptor.of(JAVA_INT, ADDRESS));

        try {
            SLEEP = MethodHandles.lookup().findVirtual(Win32Sleep.class, "sleep", MethodType.methodType(boolean.class, long.class));
        } catch (final NoSuchMethodException | IllegalAccessException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    public Win32Sleep() throws Throwable {
        final MemorySegment t = (MemorySegment) CREATE.invokeExact(MemorySegment.NULL, MemorySegment.NULL, _创建高精度计时器标志_, _计时器权限FLAGS_);
        if (t.address() == 0L) { //系统不支持
            throw new UnsupportedOperationException();
        }
        final Arena a = Arena.ofShared();
        this(a, a.allocate(JAVA_LONG), t);
    }

    @Nonnull
    public static Win32SleepAccessor.Constructor getFactory() {
        return Win32Sleep::new;
    }

    @Nonnull
    public static MethodHandle getSleep() {
        return SLEEP;
    }

    public boolean sleep(final long nanos) throws Throwable {
        due.set(JAVA_LONG, 0L, -Math.max(1L, nanos / 100L)); //设置到点参数，使用负数来表示相对时间，不然会变成绝对时间，精度是0.1微妙
        if ((int) SET.invokeExact(timer, due,
                0, //周期
                MemorySegment.NULL, //回调函数地址
                MemorySegment.NULL, //回调函数参数
                0 //是否唤醒电脑
        ) == 0) return false; //非0设置成功
        return (int) WAIT.invokeExact(timer, _无限等待时长标志_) == _计时器到点返回值_; //不等于就是调用失败
    }

    @Override
    public void close(){
        try {
            CLOSE.invokeExact(timer);
        }catch (final Throwable ignored){}
        arena.close();
    }
}
