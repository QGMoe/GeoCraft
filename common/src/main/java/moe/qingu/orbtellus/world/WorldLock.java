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

package moe.qingu.orbtellus.world;

import moe.qingu.orbtellus.OrbTellusCraft;
import moe.qingu.orbtellus.api.util.annotation.MultiThread;
import moe.qingu.orbtellus.api.util.annotation.ThreadOnly;
import moe.qingu.orbtellus.api.util.annotation.ThreadType;
import moe.qingu.orbtellus.configs.FluidPhysicsConfig;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * 用于异步线程访问世界的 Lock。当服务器线程需要进行高度敏感操作，需要暂停异步线程时，则需要获取此写锁。
 * 异步线程也会在运行任务时持有读锁。
 */
public final class WorldLock {
    private static final ReentrantReadWriteLock LOCK = new ReentrantReadWriteLock(FluidPhysicsConfig.USE_FAIR_LOCK_FOR_PRESSURE_SYSTEM.getValue());
    @MultiThread({ThreadType.FLUID_PRESSURE_MANAGER,ThreadType.GEO_MISC_DAEMON})
    private static final ReentrantReadWriteLock.ReadLock READ_LOCK = LOCK.readLock();
    @ThreadOnly(ThreadType.MINECRAFT_SERVER)
    private static final ReentrantReadWriteLock.WriteLock WRITE_LOCK = LOCK.writeLock();

    /**
     * 尝试获取世界的写锁，以阻止异步读取在不当的时候读取世界状态
     * @param waitTime 等待时长，单位为毫秒
     * @return 是否成功暂停
     * @throws InterruptedException 若在暂停过程中线程被中断，则抛出此错误
     */
    @ThreadOnly(ThreadType.MINECRAFT_SERVER)
    public static boolean tryLockWrite(final int waitTime) throws InterruptedException {
        return WRITE_LOCK.tryLock(waitTime, TimeUnit.MILLISECONDS);
    }

    @ThreadOnly(ThreadType.MINECRAFT_SERVER)
    public static boolean acquireLockWrite(final int waitTime) throws InterruptedException {
        if(waitTime == 0){
            lockWrite();
            return true;
        }
        return tryLockWrite(waitTime);
    }

    @ThreadOnly(ThreadType.MINECRAFT_SERVER)
    public static void lockWrite() {
        WRITE_LOCK.lock();
    }

    /**
     * 如果持有写锁，则释放
     */
    @ThreadOnly(ThreadType.MINECRAFT_SERVER)
    public static void releaseWrite(){
        if(WRITE_LOCK.isHeldByCurrentThread()){
            WRITE_LOCK.unlock();
        }else OrbTellusCraft.getLogger().warn("{} tried release write lock while not holding the lock!", Thread.currentThread().getName());
    }

    @MultiThread({ThreadType.FLUID_PRESSURE_MANAGER,ThreadType.GEO_MISC_DAEMON})
    public static boolean tryLockRead(final int waitTime) throws InterruptedException {
        return READ_LOCK.tryLock(waitTime, TimeUnit.MILLISECONDS);
    }

    @MultiThread({ThreadType.FLUID_PRESSURE_MANAGER,ThreadType.GEO_MISC_DAEMON})
    public static boolean acquireLockRead(final int waitTime) throws InterruptedException {
        if(waitTime == 0){
            lockRead();
            return true;
        }
        return tryLockRead(waitTime);
    }

    @MultiThread({ThreadType.FLUID_PRESSURE_MANAGER,ThreadType.GEO_MISC_DAEMON})
    public static void lockRead() {
        READ_LOCK.lock();
    }

    @MultiThread({ThreadType.FLUID_PRESSURE_MANAGER,ThreadType.GEO_MISC_DAEMON})
    public static void releaseRead(){
        if(LOCK.getReadHoldCount() > 0){
            READ_LOCK.unlock();
        }else OrbTellusCraft.getLogger().warn("{} tried release read lock while not holding the lock!", Thread.currentThread().getName());
    }
}
