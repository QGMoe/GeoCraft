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

package moe.qingu.orbtellus.configs;

import moe.qingu.orbtellus.api.util.annotation.EarlyLoaded;
import net.minecraft.block.BlockLiquid;
import net.minecraftforge.common.config.Config;
import net.minecraftforge.fluids.Fluid;
import moe.qingu.orbtellus.api.configs.ConfigCategory;
import moe.qingu.orbtellus.api.configs.GeoConfig;
import moe.qingu.orbtellus.api.configs.item.base.ConfigBoolean;
import moe.qingu.orbtellus.api.configs.item.base.ConfigCustom;
import moe.qingu.orbtellus.api.configs.item.map.ConfigMap;
import moe.qingu.orbtellus.api.configs.item.number.ConfigDouble;
import moe.qingu.orbtellus.api.configs.item.number.ConfigInteger;
import moe.qingu.orbtellus.api.configs.item.number.ConfigLong;
import moe.qingu.orbtellus.api.configs.value.collection.ConfigurableList;
import moe.qingu.orbtellus.api.fluidphysics.FluidPhysicsMode;
import moe.qingu.orbtellus.api.configs.value.map.entry.ConfigEntry;
import moe.qingu.orbtellus.api.configs.value.minecraft.ConfigurableFluid;
import moe.qingu.orbtellus.api.configs.item.collection.list.ConfigIntegerWeightDistribution;
import moe.qingu.orbtellus.api.configs.item.collection.list.ConfigList;
import moe.qingu.orbtellus.api.fluidphysics.FluidPhysicsSystem;
import moe.qingu.orbtellus.geography.fluidphysics.FluidPhysicsInfo;
import moe.qingu.orbtellus.geography.fluidphysics.pressure.FluidPressureSearchManager;
import moe.qingu.orbtellus.api.util.math.Int10;
import moe.qingu.orbtellus.api.util.math.Int21;

/**
 * 关于流体物理的配置项目
 * @since 0.1
 */
@EarlyLoaded
public final class FluidPhysicsConfig {
    @Config.Comment("流体物理配置项\nFluid physics configurations")
    @GeoConfig.Support(since = "0.1")
    public static final ConfigCategory CATEGORY_FLUID_PHYSICS = new ConfigCategory("fluid_physics");

    @Config.RangeInt(min = 0)
    @GeoConfig.Support(since = "0.1")
    @Config.Comment("在流体流动过程中，完全摧毁可摧毁方块（即不会留下掉落物）的最低流体温度，单位为开尔文（K）。\n" +
            "The minimum fluid temperature (in Kelvin) required to completely destroy destructible blocks (without leaving drops) during fluid flow.")
    public static final ConfigInteger leastTemperatureForFluidToCompletelyDestroyBlock =
            new ConfigInteger(CATEGORY_FLUID_PHYSICS,"leastTemperatureForFluidToCompletelyDestroyBlock",1237);

    @GeoConfig.Support(since = "0.2.0-beta.4")
    @Config.Comment("允许原版的动态流体被邻居更新，在 VANILLA 模式下无效。当启用时，浮空水或岩浆方块可以通过邻居更新而恢复正常，但这可能会降低大规模流体流动时的性能。\n" +
            "Allow vanilla dynamic fluids accepting neighbour updates, not available for VANILLA mode. " +
            "When true, floating water or lava can be normalised by neighbour updates. However, it may reduce the performance.")
    public static final ConfigBoolean ALLOW_DYNAMIC_LIQUID_NEIGHBOR_UPDATE =
            new ConfigBoolean(CATEGORY_FLUID_PHYSICS,"allowDynamicLiquidNeighborUpdate",false);

    /**
     * @see ConfigInit#verifyConfigValidity()
     */
    @GeoConfig.Support(since = "0.2.0")
    @Config.Comment("每个维度的全局单独流体物理配置，注意某些配置目前不会在所有物理模式生效。\n" +
            "Per-dimension fluid physics configurations. Note that some parameters may not take effect in all physics modes.")
    @GeoConfig.KeyComment("维度ID Dimension ID")
    public static final ConfigMap<Integer, FluidPhysicsInfo.FluidPhysicsInfoJSONWrapper> FLUID_PHYSICS_INFO =
            new ConfigMap<>(CATEGORY_FLUID_PHYSICS,"fluidPhysicsInfoForEachWorld",
                    Integer::parseInt, FluidPhysicsInfo.FluidPhysicsInfoJSONWrapper::new,
                    new ConfigEntry<>(0,new FluidPhysicsInfo.FluidPhysicsInfoJSONWrapper(new FluidPhysicsInfo()
                            .setSkyLight(new FluidPhysicsInfo.SkyLight()
                                    .checkWhenIceSmelting(true)
                                    .checkWhenSnowLayerSmelting(true)
                                    .checkWhenSnowSmelting(true))))
            ).setKeyClass(Integer.class).setValueClass(FluidPhysicsInfo.FluidPhysicsInfoJSONWrapper.class);

    @Config.RequiresMcRestart
    @GeoConfig.Support(since = "0.1")
    @Config.Comment("设置流体物理模式 Set Fluid Physics Mode.\n" +
            "支持的模式 Support Values: VANILLA | CLASSIC | FINITE （原版 | 经典 | 有限）")
    public static final ConfigCustom<FluidPhysicsMode> FLUID_PHYSICS_MODE =
            new ConfigCustom<>(CATEGORY_FLUID_PHYSICS,"fluidPhysicsMode", FluidPhysicsMode.FINITE, FluidPhysicsMode::getInstanceByString);
    //********************************
    // Fluid Updater Config
    //********************************

    @Config.Comment("流体更新任务相关\nFluid update task configurations")
    @GeoConfig.Support(since = "0.1")
    public static final ConfigCategory CATEGORY_FLUID_UPDATER = CATEGORY_FLUID_PHYSICS.getChildCategory("fluid_updater");

    @Config.RangeInt(min = 1)
    @Config.RequiresWorldRestart
    @GeoConfig.Support(since = "0.1")
    @Config.Comment("1游戏刻内更新的流体方块数量上限\n" +
            "The max num of fluid blocks to update within a Game Tick.")
    public static final ConfigInteger FLUID_UPDATER_MAX_TASKS_PER_TICK = new ConfigInteger(CATEGORY_FLUID_UPDATER, "maxTasksPerTick",65536*4);

    @GeoConfig.RangeLong(min = 0)
    @GeoConfig.Support(since = "0.1")
    @Config.Comment("流体更新器(FluidUpdateManager)在一游戏刻内的最大运行时长，单位为纳秒。\n" +
            "The maximum runtime of the FluidUpdateManager within a single game tick, measured in nanoseconds.")
    public static final ConfigLong FLUID_UPDATER_MAX_TIME_USAGE = new ConfigLong(CATEGORY_FLUID_UPDATER, "maxTimeUsage",200L*1000L*1000L);

    @GeoConfig.Support(since = "0.1",until = "0.3.0-alpha.1")
    @Config.Comment("是否在完成任务更新后，丢弃超额的流体更新任务\n" +
            "Whether to discard excess fluid update tasks after completing the current update batch.")
    @Deprecated
    public static final ConfigBoolean FLUID_UPDATER_DROP_EXCESS_TASKS = new ConfigBoolean(CATEGORY_FLUID_UPDATER, "dropExcessTasks",true);

    @Config.RangeInt(min = 1)
    @GeoConfig.Support(since = "0.1",until = "0.3.0-alpha.1")
    @Config.Comment("流体更新器(FluidUpdateManager)清理超额更新任务的时间间隔，必须是2的幂数。\n" +
            "The cleanup interval for excess update tasks in the Fluid Update Manager must be a power of two.")
    @Deprecated
    public static final ConfigInteger FLUID_UPDATER_CLEAN_PERIOD = new ConfigInteger(CATEGORY_FLUID_UPDATER, "cleanPeriod",32);

    //********************************
    // Fluid Pressure System Config
    //********************************

    @GeoConfig.Support(since = "0.1")
    public static final ConfigCategory CATEGORY_FLUID_PRESSURE_SYSTEM = CATEGORY_FLUID_PHYSICS.getChildCategory(FluidPressureSearchManager.CONFIG_CATEGORY_NAME);

    @Config.RequiresWorldRestart
    @GeoConfig.Support(since = "0.1")
    @Config.Comment("压强系统以多线程模式执行，这可以有效提高性能，但可能导致潜在的多线程并发异常。默认启用，若异步执行的压强系统导致了诸如游戏崩溃的异常，请尝试将此选项改为false以使压强系统同步运行。\n" +
            "Allow Pressure System running as async, which can greatly improve performance. This option is enabled by default." +
            "However, if async mode causes issues such as game crashes, you can try disabling it to run the Pressure System synchronously.")
    public static final ConfigBoolean RUN_PRESSURE_SYSTEM_AS_ASYNC = new ConfigBoolean(CATEGORY_FLUID_PRESSURE_SYSTEM, "async",true);

    // ********************
    // Thread Pool

    @GeoConfig.Support(since = "0.1")
    public static final ConfigCategory CATEGORY_FLUID_PRESSURE_SYSTEM_THREAD_POOL = CATEGORY_FLUID_PRESSURE_SYSTEM.getChildCategory("thread_pool");

    @Config.RequiresWorldRestart
    @GeoConfig.Support(since = "0.1")
    public static final ConfigBoolean PRESSURE_USING_THREAD_POOL =
            new ConfigBoolean(CATEGORY_FLUID_PRESSURE_SYSTEM_THREAD_POOL, "useThreadPool",true)
                    .setComment("仅在"+RUN_PRESSURE_SYSTEM_AS_ASYNC.getPath()+"为"+true+"的情况下有效\n" +
                            "使用线程池的方式同时运行多个压强任务，可进一步大幅提高性能。\n" +
                            "Valid only when " + RUN_PRESSURE_SYSTEM_AS_ASYNC.getPath() + " is set to " + true + "\n" +
                            "Runs multiple pressure tasks concurrently using a thread pool, which can further significantly improve performance.");

    @Config.RangeInt(min = 1)
    @Config.RequiresWorldRestart
    @GeoConfig.Support(since = "0.1")
    @Config.Comment("线程池中的线程数量，一般取CPU的核心数。\n" +
            "但是请注意，若压强系统运行得太快会可能导致Minecraft服务器线程追不上，也就是大量流体很快收到更新而导致卡顿。\n" +
            "The number of threads in the thread pool is generally set to the number of CPU cores. \n" +
            "However, please note that if the pressure system runs too fast, it may cause the Minecraft server thread to be unable to keep up, resulting in lag due to a large number of fluids being updated too quickly.")
    public static final ConfigInteger PRESSURE_THREAD_COUNT =
            new ConfigInteger(CATEGORY_FLUID_PRESSURE_SYSTEM_THREAD_POOL, "numberOfThreadsInTheThreadPool",Runtime.getRuntime().availableProcessors());

    @Config.RangeInt(min = 1,max = 1024)
    @GeoConfig.Support(since = "0.2.0-beta.4")
    @Config.Comment("使用线程池压强系统时，压强系统在获取一次锁时可更新的最大任务数。\n" +
            "该值过小可能会因为频繁释放丢弃锁而影响压强系统的性能，但能让服务器线程及时获取锁以保存区块。该值过大可能会导致服务器线程不能及时获取锁以保存区块，导致服务器线程浪费大量的时间在获取锁上。\n" +
            "应随numberOfThreadsInTheThreadPool的大小而变化。\n" +
            "Maximum number of tasks the thread-pool pressure system can process per lock acquisition.\n" +
            "Too small: frequent lock release/acquire hurts pressure system throughput, but allows the server thread to acquire the lock in time for chunk saving.\n" +
            "Too large: the server thread may be unable to acquire the lock in time for chunk saving.\n" +
            "Should scale with numberOfThreadsInTheThreadPool.")
    public static final ConfigInteger MINIMUM_GRANULARITY_OF_TASK_EXECUTION_VOLUME_WHEN_POOLS = new ConfigInteger(CATEGORY_FLUID_PRESSURE_SYSTEM_THREAD_POOL,
            "minimumGranularityOfTaskExecutionVolume",Math.min(1024,Runtime.getRuntime().availableProcessors()*10));

    // Ended
    //**********************

    @Config.RangeInt(min = 10)
    @GeoConfig.Support(since = "0.1")
    @Config.Comment("1压强刻的理想时长，单位为毫秒。仅在多线程模式下有效。\n" +
            "The expected milliseconds duration for 1 pressure tick.")
    public static final ConfigInteger PRESSURE_TICK_DURATION = new ConfigInteger(CATEGORY_FLUID_PRESSURE_SYSTEM, "pressureTickDuration",40);

    @Config.RangeInt(min = 1)
    @Config.RequiresWorldRestart
    @GeoConfig.Support(since = "0.1")
    @Config.Comment("压强系统在一压强刻内最大处理的压强任务数量，若将此值设置过低可能导致任务堆积，过高可能导致在大量流体更新时的卡顿问题。\n" +
            "Max number of tasks to be dealt within a Pressure Tick. Set it much lower may cause tasks to be accumulate or may cause lagging when " +
            "there are many fluid blocks updating.")
    public static final ConfigInteger PRESSURE_MAX_TASKS_PER_TICK =
            new ConfigInteger(CATEGORY_FLUID_PRESSURE_SYSTEM, "maxTasksPerPressureSystemTick",65536*2);

    @Config.RangeInt(min = 1)
    @Config.RequiresWorldRestart
    @GeoConfig.Support(since = "0.1")
    @Config.Comment("压强系统在一游戏刻内通知已完成压强任务的方块的最大数量，若总需要通知的方块数量超过该值，则多余的方块会被放弃更新。\n" +
            "Max number of blocks to notify within a single game tick. If the total exceeds this value, the remainder will be discarded.")
    public static final ConfigInteger PRESSURE_MAX_UPDATES_PER_TICK =
            new ConfigInteger(CATEGORY_FLUID_PRESSURE_SYSTEM, "maxUpdatesPerGameTick",65536*4);

    @Config.RangeInt(min = 1)
    @GeoConfig.Support(since = "0.1")
    @Config.Comment("压强系统在通知已完成压强任务的方块时，设置的更新任务延迟的散度。越大意味着理想状况下方块更新任务会被均摊到更长时间，这可以一定程度上避免因大量压强任务完成过快导致大量流体更新的问题。\n" +
            "The dispersion of update task delays set by the pressure system when notifying blocks that have completed pressure tasks. A higher value means that, under ideal conditions, block update tasks will be spread out over a longer period, which can help mitigate the issue of excessive fluid updates caused by a large number of pressure tasks completing too quickly.")
    public static final ConfigInteger PRESSURE_SCHEDULE_UPDATES_DISPERSION =
            new ConfigInteger(CATEGORY_FLUID_PRESSURE_SYSTEM, "scheduleUpdatesDispersion",20);

    @Config.RangeInt(min = 2)
    @GeoConfig.Support(since = "0.1")
    @Config.Comment("压强系统清理并丢弃过量的压强任务的周期，单位为压强刻。过高的值可能导致内存泄漏。注意，若此值过低，由于压强系统采用的队列的size()方法的时间复杂度为O(n)，频繁的清理也会导致性能下降。\n" +
            "The period (in pressure ticks) for the Pressure System to clean up excess tasks. " +
            "Too high may cause memory leaks. Too low may hurt performance because the queue's size() is O(n).")
    public static final ConfigInteger PRESSURE_DROP_EXCESS_TASKS_PERIOD =
            new ConfigInteger(CATEGORY_FLUID_PRESSURE_SYSTEM, "dropExcessTasksPeriod",200);

    @Config.RangeInt(min = 2)
    @GeoConfig.Support(since = "0.1")
    @Config.Comment("清理压强计算结果的周期，单位游戏刻。过高的值可能导致内存泄漏，过低可能导致压强计算的结果来不及被获取就被清理。\n" +
            "The period (in game ticks) to clean up calculated pressure results. Too high may cause memory leaks; too low may cause results to be cleaned up before they are consumed.")
    public static final ConfigInteger PRESSURE_EMPTY_RESULTS_PERIOD =
            new ConfigInteger(CATEGORY_FLUID_PRESSURE_SYSTEM, "cleanTaskResultsPeriod",60);

    @Config.RangeInt(min = 0)
    @GeoConfig.Support(since = "0.1")
    @Config.Comment("压强系统在清理任务时，清理触发的阈值任务数量。\n" +
            "The threshold for Pressure System to clean excess tasks.")
    public static final ConfigInteger PRESSURE_CLEAN_UP_THRESHOLD =
            new ConfigInteger(CATEGORY_FLUID_PRESSURE_SYSTEM, "dropExcessTasksThreshold",65536);

    @Config.RequiresMcRestart
    @GeoConfig.Support(since = "0.1")
    @Config.Comment("当压强系统异步加载的时候，在区块保存（严格来说是卸载时）时停止压强系统运行，以防止可能的多线程竞争导致的崩溃问题。\n" +
            "Pause Async Pressure System while chunk is saving to prevent potential crash.")
    public static final ConfigBoolean PAUSE_PRESSURE_SYSTEM_WHILE_CHUNK_SAVING =
            new ConfigBoolean(CATEGORY_FLUID_PRESSURE_SYSTEM, "pausePressureSystemWhileChunkSaving",true);

    @Config.RequiresMcRestart
    @GeoConfig.Support(since = "0.2.0-beta.4")
    @Config.Comment("当启用 pausePressureSystemWhileChunkSaving 时，使用 MixinExtras 提供的 WrapMethod 功能保证区块保存的整个方法执行时都持有锁。\n" +
            "相比于默认的 Mixin 实现，WrapMethod 的实现可能会导致服务器线程获取锁的频率增加，略微降低游戏性能，但好处是侵入性更低，兼容性更好。\n" +
            "请注意该功能需要确保你的游戏环境支持 MixinExtras，即 MixinBooter 版本至少为 10.0。\n" +
            "When pausePressureSystemWhileChunkSaving is enabled, use WrapMethod from MixinExtras to hold the lock for the entire chunk-saving method.\n" +
            "Compared to the default Mixin implementation, WrapMethod may slightly increase lock acquisition frequency on the server thread, but is less intrusive and more compatible.\n" +
            "Requires MixinExtras support in your environment, which means your MixinBooter should be at least v10.0")
    public static final ConfigBoolean WRAP_MODIFIED_CHUNK_SAVING_METHOD = new ConfigBoolean(CATEGORY_FLUID_PRESSURE_SYSTEM,
            "wrapModifiedChunkSavingMethod",false);

    @GeoConfig.Support(since = "0.2.0-beta.4")
    @Config.Comment("当服务器线程无法阻止压强系统停止运行时，取消区块卸载操作，以避免可能的多线程竞争导致的崩溃。\n" +
            "请注意，如果服务器线程无法及时在一游戏刻内保存，那么下一游戏刻也会尝试保存操作，这样子下去直到保存成功。\n" +
            "Stop unloading chunks when Server Thread can't stop Fluid Pressure System Thread in time.")
    public static final ConfigBoolean DO_NOT_DROP_CHUNKS_WHEN_FAILING_PAUSING_PRESSURE_SYSTEM =
            new ConfigBoolean(CATEGORY_FLUID_PRESSURE_SYSTEM, "doNotDropChunksWhenFailingPausingPressureSystem",true);

    @GeoConfig.Support(since = "0.2.0-beta.4")
    @Config.Comment("当压强线程无法及时获取世界的读取锁，也就是等待服务器保存超时时，跳过当前压强任务的执行，以避免可能的多线程竞争导致的崩溃\n" +
            "Stop FluidPressureSystem from running when it can't attain the read lock in time.")
    public static final ConfigBoolean DO_NOT_RUN_TASKS_WHEN_FAILING_GETTING_READ_LOCK =
            new ConfigBoolean(CATEGORY_FLUID_PRESSURE_SYSTEM, "doNotRunTasksWhenFailingGettingReadLock",true);

    @GeoConfig.Support(since = "0.2.0-beta.4")
    @Config.RequiresMcRestart
    @Config.Comment("控制压强系统暂停机制使用的锁是否公平。默认为 true，因为使用公平锁能够保证服务器线程能够及时阻止压强系统运行。\n" +
            "Whether the lock used by the pressure system pause mechanism is fair. Default is true, as a fair lock ensures the server thread can stop the pressure system in time.")
    public static final ConfigBoolean USE_FAIR_LOCK_FOR_PRESSURE_SYSTEM = new ConfigBoolean(CATEGORY_FLUID_PRESSURE_SYSTEM,
            "useFairLock",true);

    @Config.RangeInt(min = 1)
    @GeoConfig.Support(since = "0.2.0-beta.4")
    @Config.Comment("使用非线程池压强系统时，压强系统在获取一次锁时一次性可更新的最大任务数。\n" +
            "请注意该配置项在单线程压强系统下尽管也有作用，但对于控制锁被持有的时长没有作用，因为单线程没有锁的问题。\n" +
            "该值过小可能会因为频繁释放丢弃锁而影响压强系统的性能，但能让服务器线程及时获取锁以保存区块。该值过大可能会导致服务器线程不能及时获取锁以保存区块，导致服务器线程浪费大量的时间在获取锁上。\n" +
            "Maximum number of tasks the non-thread-pool pressure system can process per lock acquisition.\n" +
            "Note: this setting still takes effect in single-threaded mode, but has no effect on lock hold duration since there is no lock contention.\n" +
            "Too small: frequent lock release/acquire hurts throughput. Too large: the server thread may fail to acquire the lock in time for chunk saving.")
    public static final ConfigInteger MINIMUM_GRANULARITY_OF_TASK_EXECUTION_VOLUME =
            new ConfigInteger(CATEGORY_FLUID_PRESSURE_SYSTEM, "minimumGranularityOfTaskExecutionVolume",25);

    @Config.RangeInt(min = 0)
    @GeoConfig.Support(since = "0.1")
    @Config.Comment("Minecraft服务器线程在区块保存前等待压强系统停止运行的最大等待时长，单位为毫秒。将此值设置为0则允许线程一直等待下去。\n" +
            "Max waiting time for Minecraft Server Thread to wait until Pressure System stops before saving chunks. Set it to 0 to allow permanent waiting.")
    public static final ConfigInteger PAUSE_TIME_FOR_PRESSURE_PRE_CHUNK_SAVING =
            new ConfigInteger(CATEGORY_FLUID_PRESSURE_SYSTEM, "maxWaitTimeForServerThreadBeforeChunkSaving",20);

    @Config.RangeInt(min = 0)
    @GeoConfig.Support(since = "0.1")
    @Config.Comment("压强系统暂停运行的最长时间，单位为毫秒。将此值设置为0则允许压强系统一直等待下去，直到被其他线程唤醒。\n" +
            "Max pause time for the pressure system (ms). A value of 0 means it will wait indefinitely until another thread resumes it.")
    public static final ConfigInteger PAUSE_TIME_FOR_PRESSURE_SYSTEM =
            new ConfigInteger(CATEGORY_FLUID_PRESSURE_SYSTEM, "maxPauseTimeForPressureSystem",500);

    @GeoConfig.Support(since = "0.2.0-beta.1")
    @GeoConfig.Experimental
    @Config.Comment("使用压缩为长整型的 BlockPos 以减少大规模流体更新时的内存开销。\n" +
            "Use compressed BlockPos (as long) to optimise the usage of memory.")
    public static final ConfigBoolean USE_COMPRESSED_COORDINATE =
            new ConfigBoolean(CATEGORY_FLUID_PRESSURE_SYSTEM, "useCompressedCoordinate",false);

    // *******************************
    // Vanilla Config
    // *******************************

    @GeoConfig.Support(since = "0.1.1")
    public static final ConfigCategory CATEGORY_FLUID_PHYSICS_VANILLA = CATEGORY_FLUID_PHYSICS.getChildCategory("vanilla")
            .setComment("设置流体物理模式为"+FluidPhysicsMode.VANILLA+"时的参数\n" +
                    "Parameters when fluid physics mode is set to " + FluidPhysicsMode.VANILLA);

    @GeoConfig.Support(since = "0.1.1")
    @Config.RequiresMcRestart
    @Config.Comment("启用为实现水蒸发而进行的Mixin操作.关闭后水将无法蒸发.\n" +
            "Enable Mixin for Water evaporation feature. False means water won't evaporate.")
    public static final ConfigBoolean ENABLE_MIXIN_FOR_WATER_EVAPORATE =
            new ConfigBoolean(CATEGORY_FLUID_PHYSICS_VANILLA, "enableMixinForWaterEvaporation",true);

    // *******************************
    // Vanilla Like Fluid Physics Config
    // *******************************

    @GeoConfig.Support(since = "0.1")
    public static final ConfigCategory CATEGORY_FLUID_PHYSICS_VANILLA_LIKE = CATEGORY_FLUID_PHYSICS.getChildCategory("vanilla_like")
            .setComment("设置流体物理模式为"+FluidPhysicsMode.CLASSIC +"时的参数\n" +
                    "Parameters when fluid physics mode is set to " + FluidPhysicsMode.CLASSIC);

    @Config.Ignore
    @GeoConfig.Support(since = "0.1")
    @Config.Comment("是否启用压强系统。\n" +
            "Enable Pressure System")
    @Config.RequiresMcRestart
    public static final ConfigBoolean PRESSURE_SYSTEM_FOR_VANILLA_LIKE =
            new ConfigBoolean(CATEGORY_FLUID_PHYSICS_VANILLA_LIKE,"enablePressureSystem",true);

    @GeoConfig.Support(since = "0.1")
    @Config.Comment("是否启用无限水。注意启用之后，由于未经测试，可能会引发一些BUG。\n" +
            "Set it to true to enable infinite water function of vanilla. PS: Enabling it may cause some problems.")
    public static final ConfigBoolean enableInfiniteWater =
            new ConfigBoolean(CATEGORY_FLUID_PHYSICS_VANILLA_LIKE,"enableInfiniteWater",false);

    @GeoConfig.Support(since = "0.1")
    @Config.Comment("是否禁止所有模组中具有无限液体源功能的液体产生液体源的能力。注意因为未经测试，关闭此选项可能会产生一些BUG。\n" +
            "Set it to false to enable infinite fluid function of supported fluids in mods. PS: Disabling it may cause some problem.")
    public static final ConfigBoolean disableInfiniteFluidForAllModFluid =
            new ConfigBoolean(CATEGORY_FLUID_PHYSICS_VANILLA_LIKE,"disableInfiniteFluidForAllModFluid",true);
    /**
     * @see FluidPhysicsSystem#setFluidToBePhysical(String, boolean)
     * @see FluidPhysicsSystem#isFluidToBePhysical(Fluid)
     * @see FluidPhysicsSystem#isFluidToBePhysical(BlockLiquid)
     */
    @GeoConfig.Support(since = "0.1")
    @Config.Comment("不受此模式影响的流体\n" +
            "Fluids not to be affected by this mode")
    public static final ConfigList<ConfigurableFluid,?> fluidsNotToSimulateInVanillaLike =
            ConfigList.create(CATEGORY_FLUID_PHYSICS_VANILLA_LIKE,"fluidBlackList", new ConfigurableList<>(), ConfigurableFluid::new);

    @Config.Comment("设置流体垂直流动时的参数\nParameters for vertical fluid flow")
    @GeoConfig.Support(since = "0.1")
    public static final ConfigCategory CATEGORY_SIMULATION_VANILLA_LIKE_VERTICAL_FLOWING =
            CATEGORY_FLUID_PHYSICS_VANILLA_LIKE.getChildCategory("vertical_flowing");

    @Config.RangeInt(min = 1)
    @GeoConfig.Support(since = "0.1")
    @Config.Comment("流体垂直流动时，寻找可被移动的流体源的最大迭代次数。\n" +
            "Maximum iterations to find a fluid source block when vertically flowing.")
    public static final ConfigInteger findSourceMaxIterationsWhenVerticalFlowing =
            new ConfigInteger(CATEGORY_SIMULATION_VANILLA_LIKE_VERTICAL_FLOWING,"maxIterations",255);

    @Config.RangeInt(min = 0)
    @GeoConfig.Support(since = "0.1")
    @Config.Comment("流体垂直流动时，在寻找可被移动的流体源时，在同一流体等级上遍历的最大迭代次数。\n" +
            "Maximum iterations to find a fluid source block via same level fluid block when vertical flowing.")
    public static final ConfigInteger findSourceMaxSameLevelIterationsWhenVerticalFlowing =
            new ConfigInteger(CATEGORY_SIMULATION_VANILLA_LIKE_VERTICAL_FLOWING,"maxSameLevelIterations",0);

    @Config.Comment("设置流体水平流动时的参数\nParameters for horizontal fluid flow")
    @GeoConfig.Support(since = "0.1")
    public static final ConfigCategory CATEGORY_SIMULATION_VANILLA_LIKE_HORIZONTAL_FLOWING =
            CATEGORY_FLUID_PHYSICS_VANILLA_LIKE.getChildCategory("horizontal_flowing");

    @Config.RangeInt(min = 1)
    @GeoConfig.Support(since = "0.1")
    @Config.Comment("流体水平流动时，寻找可被移动的流体源的最大迭代次数。\n" +
            "Maximum iterations to find a fluid source block when horizontally flowing.")
    public static final ConfigInteger findSourceMaxIterationsWhenHorizontalFlowing =
            new ConfigInteger(CATEGORY_SIMULATION_VANILLA_LIKE_HORIZONTAL_FLOWING,"maxIterations",17);

    @Config.RangeInt(min = 0)
    @GeoConfig.Support(since = "0.1")
    @Config.Comment("流体水平流动时，在寻找可被移动流体源时，在同一流体等级上遍历的最大迭代次数。\n" +
            "Maximum iterations to find a fluid source block via same level fluid block when horizontally flowing.")
    public static final ConfigInteger findSourceMaxSameLevelIterationsWhenHorizontalFlowing =
            new ConfigInteger(CATEGORY_SIMULATION_VANILLA_LIKE_HORIZONTAL_FLOWING,"maxSameLevelIterations",16);

    //******************************
    //More Reality Fluid Physics Config
    //******************************
    @GeoConfig.Support(since = "0.1")
    public static final ConfigCategory CATEGORY_FLUIDPHYSICS_FINITE = CATEGORY_FLUID_PHYSICS.getChildCategory("more_reality")
            .setComment("设置流体物理模式为"+FluidPhysicsMode.FINITE +"时的参数\n" +
                    "Set the parameters when Fluid Physics Mode is "+FluidPhysicsMode.FINITE);

    // ********************
    // Pressure System
    @Config.Comment("压强系统参数\nPressure system parameters")
    @GeoConfig.Support(since = "0.1")
    public static final ConfigCategory CATEGORY_FLUIDPHYSICS_FINITE_PRESSURE = CATEGORY_FLUIDPHYSICS_FINITE.getChildCategory("pressure_system");

    @GeoConfig.Support(since = "0.1")
    @Config.Comment("是否启用压强系统\n" + "Enable Pressure System.")
    public static final ConfigBoolean PRESSURE_SYSTEM_FOR_REALITY =
            new ConfigBoolean(CATEGORY_FLUIDPHYSICS_FINITE_PRESSURE, "enablePressureSystem",true);

    @Config.RangeDouble(min = 0,max = 0.9999)
    @GeoConfig.Support(since = "0.1")
    @Config.Comment("原版流体处于静止状态时，创建压强任务的可能性。过高的值可能导致压强任务的频繁创建，从而导致卡顿。\n" +
            "Possibility for Vanilla static liquids to create a pressure task. Higher value may cause the pressure tasks to be created frequently and then cause lagging.")
    public static final ConfigDouble POSSIBILITY_FOR_STATIC_VANILLA_LIQUID_TO_CREATE_PRESSURE_TASK =
            new ConfigDouble(CATEGORY_FLUIDPHYSICS_FINITE_PRESSURE, "possibilityForVanillaStaticLiquidToCreatePressureTask",0.4);

    @Config.RangeDouble(min = 0,max = 0.9999)
    @GeoConfig.Support(since = "0.1")
    @Config.Comment("继承自BlockFluidClassic的模组流体处于静止状态时，创建压强任务的可能性。过高的值可能导致压强任务的频繁创建，从而导致卡顿。\n" +
            "Possibility for BlockFluidClassic mod fluids in a static state to create a pressure task. Higher value may cause pressure tasks to be created frequently, resulting in lag.")
    public static final ConfigDouble POSSIBILITY_FOR_CLASSIC_FLUIDS_TO_CREATE_PRESSURE_TASK =
            new ConfigDouble(CATEGORY_FLUIDPHYSICS_FINITE_PRESSURE, "possibilityForModClassicFluidsToCreatePressureTask",0.4);

    @Config.RangeInt(min = 0)
    @GeoConfig.SizeRange(max = 17)
    @GeoConfig.Support(since = "0.1")
    @Config.Comment("压强搜寻的范围等级概率分布。第一个表示范围等级为-1的权重，第二个表示为范围等级为0的权重，以此类推。\n" +
            "例如，[0,0,0,10,10,75,4,1]表示下面的概率分布\n" +
            "范围等级 -> 概率\n" +
            "-1 -> 0%\n" +
            "0 -> 0%\n" +
            "1 -> 0%\n" +
            "2 -> 10%\n" +
            "3 -> 10%\n" +
            "4 -> 75%\n" +
            "5 -> 4%\n" +
            "6 -> 1%\n" +
            "压强搜寻具体范围，即广度优先搜索的迭代最大次数，等于2^(范围等级+5)。例如，范围等级为2表示迭代最大次数为128。本列表支持的最小范围等级为-1，表示迭代最大次数为16。\n" +
            "Probability distribution of pressure search range levels. The first element is the weight for range level -1, the second for level 0, and so on.\n" +
            "For example, [0,0,0,10,10,75,4,1] represents:\n" +
            "Range Level -> Probability: -1->0%, 0->0%, 1->0%, 2->10%, 3->10%, 4->75%, 5->4%, 6->1%\n" +
            "The actual search range (max BFS iterations) equals 2^(range level + 5). E.g. range level 2 means max 128 iterations. The minimum supported range level is -1, meaning max 16 iterations.")
    public static final ConfigIntegerWeightDistribution WEIGHT_DISTRIBUTION_FOR_PRESSURE_SEARCH_RANGE =
            new ConfigIntegerWeightDistribution(CATEGORY_FLUIDPHYSICS_FINITE_PRESSURE, "pressureSearchRangeWeights",
                    new ConfigurableList<>(0,0,0,10,10,75,4,1))
            .setBegin(-1);

    @Config.RangeInt(min = -5)
    @GeoConfig.Support(since = "0.1")
    @Config.Comment("原版流体在非平均流动模式流动过程中，发布压强任务的范围等级。\n" +
            "The range level at which vanilla fluids issue pressure tasks during non-average flow mode movement.")
    public static final ConfigInteger PRESSURE_TASK_RANGE_DYNAMIC_FLUID_NO_AVERAGE =
            new ConfigInteger(CATEGORY_FLUIDPHYSICS_FINITE_PRESSURE, "pressureSearchRangeWhenNotAverageModeForVanillaDynamicLiquids",4);

    @Config.RangeInt(min = 1,max = Int10.CONTENT_MASK)
    @Config.RequiresMcRestart
    @GeoConfig.Support(since = "0.1")
    @Config.Comment("小范围流体压强任务在单次更新中，最大的迭代次数。若任务的搜索范围小于该值，则该任务会被转换为单次搜寻任务，从而大幅度减少内存开销。但值越大也意味着对CPU性能要求更高。\n" +
            "Max iterated times in a single search for Small Range Pressure Search Task.If the search range of task is smaller than or equal to this, " +
            "the Task will be transformed to single search task to reduce memory usage. However, higher value means more cpu load needed.")
    public static final ConfigInteger REALITY_MAX_SEARCH_TIMES_PER_SEARCH_FOR_SMALL_RANGE_TASK =
            new ConfigInteger(CATEGORY_FLUIDPHYSICS_FINITE_PRESSURE, "maxSearchTimesPerSearchForSmallRangeTask",511);

    @Config.RangeInt(min = 1,max = Int21.CONTENT_MASK)
    @Config.RequiresMcRestart
    @GeoConfig.Support(since = "0.1")
    @Config.Comment("大范围流体压强任务在单次更新中，最大的迭代次数。若任务的搜索范围小于该值，则该任务会被转换为单次搜寻任务，从而大幅度减少内存开销。值越大意味着对CPU性能要求更高。\n" +
            "Max iterated times in a single search for Large Range Pressure Search Task. Higher value means more cpu load needed.")
    public static final ConfigInteger REALITY_MAX_SEARCH_TIMES_PER_SEARCH_FOR_LARGE_RANGE_TASK =
            new ConfigInteger(CATEGORY_FLUIDPHYSICS_FINITE_PRESSURE, "maxSearchTimesPerSearchForLargeRangeTask",512);

    // Ended
    //**********************

    //**********************
    // Slope Algorithm

    @GeoConfig.Support(since = "0.1")
    public static final ConfigCategory CATEGORY_MORE_REALITY_SLOPE = CATEGORY_FLUIDPHYSICS_FINITE.getChildCategory("slope_algorithm");

    @GeoConfig.Support(since = "0.1")
    @Config.Comment("当单层液体下方也为该液体的时候，为原版液体使用坡度流动算法。\nUse slope flow algorithm for vanilla liquids when a single-layer liquid sits on top of the same liquid.")
    public static final ConfigBoolean slopeModeForVanillaWhenOnLiquidsAndQuantaIs1 =
            new ConfigBoolean(CATEGORY_MORE_REALITY_SLOPE,"enableSlopeModeForVanillaLiquidsWhenOnLiquidAndQuantaIs1",false);

    @GeoConfig.Support(since = "0.1")
    @Config.Comment("当多层液体下方也为该液体的时候，为原版液体使用坡度流动算法。\nUse slope flow algorithm for vanilla liquids when a multi-layer liquid sits on top of the same liquid.")
    public static final ConfigBoolean slopeModeForVanillaWhenOnLiquidsAndQuantaAbove1 =
            new ConfigBoolean(CATEGORY_MORE_REALITY_SLOPE,"enableSlopeModeForVanillaLiquidsWhenOnLiquidAndQuantaAbove1",false);

    @Config.RangeInt(min = 1)
    @GeoConfig.Support(since = "0.1")
    @Config.Comment("在原版水液体量大于1，且周围无液体量低于其超过1的方块时，寻找可流动方位的最大曼哈顿距离。该值越大，液体越稀，对性能的要求越高。\n" +
            "Max Manhattan distance to search for a flow direction when vanilla water quanta > 1 and no adjacent block has quanta lower by more than 1. Higher values spread liquid thinner and cost more performance.")
    public static final ConfigInteger slopeFindDistanceForWaterWhenQuantaAbove1 =
            new ConfigInteger(CATEGORY_MORE_REALITY_SLOPE,"slopeFindDistanceForWaterWhenQuantaAbove1",6);

    @Config.RangeInt(min = 1)
    @GeoConfig.Support(since = "0.1")
    @Config.Comment("在原版岩浆液体量大于1，且周围无液体量低于其超过1的方块时，寻找可流动方位的最大曼哈顿距离。该值越大，液体越稀，对性能的要求越高。\n" +
            "Max Manhattan distance to search for a flow direction when vanilla lava quanta > 1 and no adjacent block has quanta lower by more than 1. Higher values spread liquid thinner and cost more performance.")
    public static final ConfigInteger slopeFindDistanceForLavaWhenQuantaAbove1 =
            new ConfigInteger(CATEGORY_MORE_REALITY_SLOPE,"slopeFindDistanceForLavaWhenQuantaAbove1",4);

    @GeoConfig.Support(since = "0.1")
    @Config.Comment("当单层流体下方也为该流体的时候，为模组流体使用坡度流动算法。\nUse slope flow algorithm for mod fluids when a single-layer fluid sits on top of the same fluid.")
    public static final ConfigBoolean slopeModeForModsWhenOnFluidsAndQuantaIs1 =
            new ConfigBoolean(CATEGORY_MORE_REALITY_SLOPE,"enableSlopeModeForModFluidsWhenOnFluidAndQuantaIs1",false);

    @GeoConfig.Support(since = "0.1")
    @Config.Comment("当多层流体下方也为该流体的时候，为模组流体使用坡度流动算法。\nUse slope flow algorithm for mod fluids when a multi-layer fluid sits on top of the same fluid.")
    public static final ConfigBoolean slopeModeForModsWhenOnFluidsAndQuantaAbove1 =
            new ConfigBoolean(CATEGORY_MORE_REALITY_SLOPE,"enableSlopeModeForModFluidsWhenOnFluidAndQuantaAbove1",false);

    @Config.RangeDouble(min = 0.1)
    @GeoConfig.Support(since = "0.1")
    @Config.Comment("当流体量大于1，且周围无流体量低于其超过1的方块时，其他模组所添加的流体寻找可流动方位的最大曼哈顿距离乘数。该值越大，液体越稀，对性能的要求越高。\n" +
            "实际流体寻找可流动方位的最大曼哈顿距离 = ( (满液体方块液体量 * 该乘数) / 2 ) 向下取整\n" +
            "Manhattan distance multiplier for mod fluids to search for a flow direction when quanta > 1 and no adjacent block has quanta lower by more than 1. Higher values spread liquid thinner and cost more performance.\n" +
            "Actual max Manhattan distance = floor((full block quanta * this multiplier) / 2)")
    public static final ConfigDouble slopeFindDistanceMultiplierForModFluidWhenQuantaAbove1 =
            new ConfigDouble(CATEGORY_MORE_REALITY_SLOPE,"slopeFindDistanceMultiplierForModFluidWhenQuantaAbove1",1.5d);

    // Ended
    //**********************

    @Config.RangeInt(min = 1)
    @GeoConfig.Support(since = "0.1")
    @Config.Comment("空桶装流体时的寻找流体的最大范围（即从起点到范围边界的曼哈顿距离）。\n" +
            "Max search range (Manhattan distance from the origin to the boundary) when picking up fluid with an empty bucket.")
    public static final ConfigInteger bucketFindFluidMaxDistance =
            new ConfigInteger(CATEGORY_FLUIDPHYSICS_FINITE,"bucketFindFluidMaxDistance",5);

    @GeoConfig.Support(since = "0.1")
    @Config.Comment("允许空桶在地上流体少于1000mB时装入流体，注意这时候你不会获得一个装满流体的桶，地上的流体会直接消失。\n" +
            "Allow an empty bucket to pick up fluid when the amount on the ground is less than 1000 mB. Note that you will not get a full bucket; the fluid on the ground will simply vanish.")
    public static final ConfigBoolean allowBucketToDrainFluidWhenAmountIsSmallerThan1000mB =
            new ConfigBoolean(CATEGORY_FLUIDPHYSICS_FINITE,"allowBucketToDrainFluidWhenAmountIsSmallerThan1000mB",false);

    @Config.RangeInt(min = 1)
    @GeoConfig.Support(since = "0.1")
    @Config.Comment("空瓶装流体（一般是水）时寻找流体的最大范围（即从起点到范围边界的曼哈顿距离）\n" +
            "The max distance to find water when filling an empty bottle.")
    public static final ConfigInteger bottleFindFluidMaxDistance =
            new ConfigInteger(CATEGORY_FLUIDPHYSICS_FINITE,"bottleFindFluidMaxDistance",3);
    /**
     * @see FluidPhysicsSystem#isFluidToUseVanillaBucketMode(Fluid)
     * @see FluidPhysicsSystem#setFluidToUseVanillaBucketMode(String, boolean)
     */
    @GeoConfig.Support(since = "0.1")
    @Config.Comment("流体对应的桶其行为表现不受本模组影响的流体。\n" +
            "Fluids whose buckets' behaviour will not be affected by OrbTellusCraft")
    public static final ConfigList<ConfigurableFluid,?> fluidsWhoseBucketsBehavesAsVanillaBuckets =
            ConfigList.create(CATEGORY_FLUIDPHYSICS_FINITE,"fluidsWhoseBucketsBehavesAsVanillaBuckets", new ConfigurableList<>(), ConfigurableFluid::new);

    /**
     * @see FluidPhysicsSystem#isFluidToBePhysical(Fluid)
     * @see FluidPhysicsSystem#isFluidToBePhysical(BlockLiquid)
     * @see FluidPhysicsSystem#setFluidToBePhysical(String, boolean)
     */
    @GeoConfig.Support(since = "0.1")
    public static final ConfigList<ConfigurableFluid,?> fluidsNotToSimulate =
            ConfigList.create(CATEGORY_FLUIDPHYSICS_FINITE,"fluidBlackList", new ConfigurableList<>(), ConfigurableFluid::new)
                    .setComment("不受此模式影响的流体。在下方填入的流体也相当于在"+fluidsWhoseBucketsBehavesAsVanillaBuckets.getPath()+"内填入对应流体，即流体对应的桶行为同样也会变为原版的情况。\n" +
                            "Fluids not affected by this mode. Fluids listed here are also implicitly added to " + fluidsWhoseBucketsBehavesAsVanillaBuckets.getPath() + ", meaning their bucket behavior will also revert to vanilla.");

    @Config.RequiresMcRestart
    @GeoConfig.Support(since = "0.1")
    @Config.Comment("当在世界中检测到不应该出现的原版液体状态时，打印WARN日志。这有助于在出现bug时调试。\n" +
            "Log a WARN when invalid vanilla liquid states are detected in the world. Useful for debugging.")
    public static final ConfigBoolean ENABLE_INVALID_LIQUID_STATE_REPORT =
            new ConfigBoolean(CATEGORY_FLUIDPHYSICS_FINITE, "enableInvalidLiquidStateReport",false);

    /*
     * Fluid Place Behaviour
     */

    @Config.Comment({"调整流体的放置行为","Configure behaviour of fluid placement."})
    @GeoConfig.Support(since = "0.2.4")
    public static final ConfigCategory CATEGORY_FLUIDPHYSICS_FINITE_PLACE = CATEGORY_FLUIDPHYSICS_FINITE.getChildCategory("place");

    @GeoConfig.Support(since = "0.2.4")
    @Config.RangeDouble(min = 0d,max = 16000d)
    @Config.Comment("计算放置流体代价的算法的最大代价因子，对应 a*tanh((g-d)/m)+a+1 中的 a 常数\n" +
            "The a value in the expression a*tanh((g-d)/m)+a+1")
    public static final ConfigDouble PLACE_ALGORITHM_MAX_COST_FACTOR =
            new ConfigDouble(CATEGORY_FLUIDPHYSICS_FINITE_PLACE, "placeAlgorithmMaxCostFactor",2000d);

    @GeoConfig.Support(since = "0.2.4")
    @Config.RangeDouble(min = 0.01d)
    @Config.Comment("计算放置流体代价的算法随重力代价增长的平缓度，对应 a*tanh((g-d)/m)+a+1 中的 m 常数\n" +
            "The m value in the expression a*tanh((g-d)/m)+a+1")
    public static final ConfigDouble PLACE_ALGORITHM_COST_SMOOTHNESS =
            new ConfigDouble(CATEGORY_FLUIDPHYSICS_FINITE_PLACE, "placeAlgorithmCostSmoothness",0.9d);

    @GeoConfig.Support(since = "0.2.4")
    @Config.Comment("计算放置流体代价的算法的中点，对应 a*tanh((g-d)/m)+a+1 中的 d 常数\n" +
            "The d value in the expression a*tanh((g-d)/m)+a+1")
    public static final ConfigDouble PLACE_ALGORITHM_COST_MIDPOINT =
            new ConfigDouble(CATEGORY_FLUIDPHYSICS_FINITE_PLACE, "placeAlgorithmCostMidpoint",1.5d);

    /*
     * Adjustment 调整
     */

    @GeoConfig.Support(since = "0.2.5")
    @Config.Comment({"玩法相关调整配置","Adjustments for Game Play"})
    public static final ConfigCategory CATEGORY_FLUIDPHYSICS_FINITE_ADJUSTMENT = CATEGORY_FLUIDPHYSICS_FINITE.getChildCategory("adjustment");

    @Config.Comment({"是否启用针对船的调整","Whether to enable adjustments for boat."})
    @Config.LangKey("geocraft.config.comment.fluidphysics.finite.adjustment.boat")
    @Config.RequiresMcRestart
    @GeoConfig.Support(since = "0.2.5")
    public static final ConfigBoolean BOAT_ADJUSTMENT =
            new ConfigBoolean(CATEGORY_FLUIDPHYSICS_FINITE_ADJUSTMENT,"boatAdjustment",true);

    @Config.RangeDouble(min = 0.001,max = 10)
    @GeoConfig.Support(since = "0.2.5")
    @Config.Comment({"船只被判定为处于水底被动下沉的阈值，单位为格（方块）","The threshold to determine whether the boat should sink or not, measured in blocks."})
    @Config.LangKey("geocraft.config.comment.fluidphysics.finite.adjustment.boat_sinking_threshold")
    public static final ConfigDouble BOAT_SINKING_THRESHOLD =
            new ConfigDouble(CATEGORY_FLUIDPHYSICS_FINITE_ADJUSTMENT,"boatSinkingThreshold",0.4d);

    /*
     * 兼容
     */

    @Config.Comment({"设置第三方模组联动参数",
    "Configure compat parameters"})
    @GeoConfig.Support(since = "0.1")
    public static final ConfigCategory CATEGORY_SIMULATION_MORE_REALITY_MOD_SUPPORT = CATEGORY_FLUIDPHYSICS_FINITE.getChildCategory("mod_support");
    // ** IC2 Config
    @Config.Comment({"设置关于[IC2]工业时代II的参数",
    "Configure compat parameters with Industrial Craft II"})
    @GeoConfig.Support(since = "0.1")
    public static final ConfigCategory CATEGORY_SIMULATION_MORE_REALITY_MOD_SUPPORT_IC2 = CATEGORY_SIMULATION_MORE_REALITY_MOD_SUPPORT.getChildCategory("ic2");

    @Config.RequiresMcRestart
    @GeoConfig.Support(since = "0.1")
    @Config.Comment("如果你已经安装了工业时代2，那么这将控制模组是否启用IC2的相关支持，例如泵的专门优化。\n" +
            "If you have installed Industrial Craft II, this option will control whether the mod enable supports for IC2 or not.")
    public static final ConfigBoolean enableSupportForIC2 =
            new ConfigBoolean(CATEGORY_SIMULATION_MORE_REALITY_MOD_SUPPORT_IC2,"IC2Support",true);

    @Config.RangeInt(min = 1)
    @GeoConfig.Support(since = "0.1")
    @Config.Comment("控制泵搜寻流体的迭代次数。\nMax iterations for the IC2 pump to search for fluid.")
    public static final ConfigInteger IC2PumpFluidSearchMaxIterations =
            new ConfigInteger(CATEGORY_SIMULATION_MORE_REALITY_MOD_SUPPORT_IC2,"pumpSearchFluidMaxIterations",8);
    // ** IE Config
    @Config.Comment({"设置关于[IE]沉浸工程的参数",
    "Configure compat parameters with Immersive Engineering"})
    @GeoConfig.Support(since = "0.1")
    public static final ConfigCategory CATEGORY_SIMULATION_MORE_REALITY_MOD_SUPPORT_IE =
            CATEGORY_SIMULATION_MORE_REALITY_MOD_SUPPORT.getChildCategory("immersiveengineering");

    @Config.RequiresMcRestart
    @GeoConfig.Support(since = "0.1")
    @Config.Comment("如果你已经安装了沉浸工程，那么这将控制模组是否启用沉浸工程的相关支持，例如具有物理性质的混凝土液体。\n" +
            "If you have installed Immersive Engineering, this option will control whether the mod enable supports for Immersive Engineering or not.")
    public static final ConfigBoolean enableSupportForIE =
            new ConfigBoolean(CATEGORY_SIMULATION_MORE_REALITY_MOD_SUPPORT_IE,"ImmersiveEngineeringSupport",true);
    // **

    @Config.Comment({"设置关于[TAN]意志坚定的兼容参数",
    "Configure compat arguments for Tough As Nails"})
    @GeoConfig.Support(since = "0.2.3")
    public static final ConfigCategory CATEGORY_FLUID_PHYSICS_COMPAT_TOUGH_AS_NAILS = CATEGORY_SIMULATION_MORE_REALITY_MOD_SUPPORT.getChildCategory("toughasnails");

    @Config.RequiresMcRestart
    @GeoConfig.Support(since = "0.2.3")
    public static final ConfigBoolean enableSupportForTAN =
            new ConfigBoolean(CATEGORY_FLUID_PHYSICS_COMPAT_TOUGH_AS_NAILS,"ToughAsNailsCompat",true)
                    .setComment("如果您已安装意志坚定，并启用了该配置项，则天圆地方在使用 "+FluidPhysicsMode.FINITE +" 流体物理模式时会启用意志坚定的相关兼容。\n" +
                            "If you have installed Tough As Nails, set this option to true will allow OrbTellusCraft enabling compatibility for Tough As Nails when using fluid physics mode "+FluidPhysicsMode.FINITE +".");

    @GeoConfig.Support(since = "0.2.3")
    @Config.Comment("在右键饮用纯净水液体时，允许一层一层的饮用而非直接全部饮用。此时一层纯净水将提供 3 点水分\n" +
            "When right clicking purified water, drink a quanta of fluid instead of drinking the whole block directly.")
    public static final ConfigBoolean drinkPurifiedWaterByQuanta =
            new ConfigBoolean(CATEGORY_FLUID_PHYSICS_COMPAT_TOUGH_AS_NAILS,"drinkPurifiedWaterByQuanta",false);
}
