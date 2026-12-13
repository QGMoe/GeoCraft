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

package moe.qingu.orbtellus.test.other;

import moe.qingu.orbtellus.OrbTellusCraft;
import moe.qingu.orbtellus.test.GeoTestItem;
import moe.qingu.orbtellus.util.ffm.win.Win32SleepAccessor;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import org.apache.commons.lang3.SystemUtils;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import static moe.qingu.nickel.text.Texts.plain;

/**
 * @author QGMoe
 */
public final class FFMWin32SleepTest extends GeoTestItem {

    public FFMWin32SleepTest(){
        this.id = new ResourceLocation(OrbTellusCraft.MODID, "ffm_win32_sleep");
    }

    @Nonnull
    @Override
    public EnumActionResult test(@Nonnull final World world, @Nonnull final BlockPos pos, @Nullable final ICommandSender sender) {
        if(!SystemUtils.IS_OS_WINDOWS || SystemUtils.IS_JAVA_1_8) return EnumActionResult.PASS;
        try (final @Nullable Win32SleepAccessor.IWin32Sleep sleeper = Win32SleepAccessor.create()){
            if(sleeper == null) return EnumActionResult.FAIL;
            final long begin = System.nanoTime();
            if(sleeper.sleep(114_514L)) {
                final long end = System.nanoTime();
                if(sender != null) sender.sendMessage(plain((end - begin) / 1000_000d + " ms").color(TextFormatting.GREEN).done());
                return EnumActionResult.SUCCESS;
            }else return EnumActionResult.FAIL;
        } catch (final @Nonnull Throwable e) {
            OrbTellusCraft.getLogger().warn("Sleep Test Failed.",e);
            return EnumActionResult.FAIL;
        }
    }
}
