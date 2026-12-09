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

package moe.qingu.orbtellus.handler;

import moe.qingu.orbtellus.api.fluidphysics.task.scheduler.FluidTaskScheduler;
import moe.qingu.orbtellus.api.world.tick.scheduler.BlockTickScheduler;
import moe.qingu.orbtellus.world.lottery.LotteryTick;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import moe.qingu.orbtellus.OrbTellusCraft;
import moe.qingu.orbtellus.geography.fluidphysics.pressure.FluidPressureSearchManager;
import moe.qingu.orbtellus.util.MiscUtil;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.concurrent.locks.ReentrantLock;

/**
 * @author QiguaiAAAA
 */
@Mod.EventBusSubscriber(modid = OrbTellusCraft.MODID)
public final class TickHandler {
    public static final ReentrantLock TICKING_LOCK = new ReentrantLock();

    private TickHandler(){}

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onServerTickStart(@Nonnull final TickEvent.ServerTickEvent event){
        if(event.phase == TickEvent.Phase.END) return;
        FluidPressureSearchManager.onServerTick(event);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onWorldTickEnd(@Nonnull final TickEvent.WorldTickEvent event){
        if(event.phase == TickEvent.Phase.START) return;
        final @Nullable WorldServer world = MiscUtil.getValidWorld(event.world);
        if(world == null) return;
        TICKING_LOCK.lock();
        try {
            CacheHandler.loadCache(world);
            FluidPressureSearchManager.onWorldTick(world);
            BlockTickScheduler.onWorldTick(world);
            FluidTaskScheduler.onWorldTick(world);
            LotteryTick lotteryTick = world.getCapability(CapabilityHandler.LOTTERY_TICK, null);
            if(lotteryTick != null) lotteryTick.tick();
        }finally {
            CacheHandler.resetCache();
            TICKING_LOCK.unlock();
        }
    }

}
