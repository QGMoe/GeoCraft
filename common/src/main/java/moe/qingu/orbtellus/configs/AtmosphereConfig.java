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
import net.minecraftforge.common.config.Config;
import net.minecraftforge.common.config.Configuration;
import moe.qingu.orbtellus.api.configs.ConfigCategory;
import moe.qingu.orbtellus.api.configs.GeoConfig;
import moe.qingu.orbtellus.api.configs.item.base.ConfigBoolean;
import moe.qingu.orbtellus.api.configs.item.number.ConfigInteger;
import moe.qingu.orbtellus.api.atmosphere.config.AtmosphereSystemInfo;
import moe.qingu.orbtellus.api.configs.value.map.entry.BlockIntegerEntry;
import moe.qingu.orbtellus.api.configs.value.map.entry.ConfigEntry;
import moe.qingu.orbtellus.api.configs.value.minecraft.ConfigurableBlockState;
import moe.qingu.orbtellus.api.setting.GeoAtmosphereSetting;
import moe.qingu.orbtellus.api.configs.item.map.ConfigMap;
import moe.qingu.orbtellus.geography.atmosphere.info.CloseAtmosphereSystemInfo;
import moe.qingu.orbtellus.geography.atmosphere.info.SurfaceAtmosphereSystemInfo;
import moe.qingu.orbtellus.geography.atmosphere.info.VanillaAtmosphereSystemInfo;
import moe.qingu.orbtellus.geography.atmosphere.system.CloseAtmosphereSystem;

import javax.annotation.Nonnull;

@EarlyLoaded
@SuppressWarnings("unused")
public final class AtmosphereConfig {

    @GeoConfig.Support(since = "0.1")
    public static final ConfigCategory CATEGORY_ATMOSPHERE = new ConfigCategory("atmosphere");

    @GeoConfig.Support(since = "0.1")
    @Config.Comment("开启详细的大气日志记录\nEnable detailed atmosphere logging.")
    @Config.LangKey("geocraft.config.comment.atmosphere.enable_detailed_logging")
    public static final ConfigBoolean ENABLE_DETAIL_LOGGING = new ConfigBoolean(CATEGORY_ATMOSPHERE,"enableDetailLogging", false){
        @Override
        public void load(@Nonnull final Configuration config) {
            super.load(config);
            GeoAtmosphereSetting.setEnableDetailedLogging(value);
        }

        @Override
        public void setValue(@Nonnull final Boolean newValue) {
            super.setValue(newValue);
            GeoAtmosphereSetting.setEnableDetailedLogging(this.value);
        }
    };

    @Config.RangeInt(min = 1)
    @Config.Comment("[自 0.2.0-beta.1 开始弃用]大气加载的最大距离，单位为区块。\n" +
            "The max loaded distance for Atmosphere, measured in chunks.")
    @GeoConfig.Support(since = "0.1")
    @Deprecated
    public static final ConfigInteger ATMOSPHERE_MAX_LOAD_DISTANCE = new ConfigInteger(CATEGORY_ATMOSPHERE,"maxLoadDistance",100);

    @GeoConfig.Support(since = "0.1")
    @Config.Comment("配置每个维度使用的大气系统。注意，切换大气系统后原大气系统的数据可能丢失，建议提前备份。\n" +
            "Configure the atmosphere system for each dimension. ATTENTION: Changing of atmosphere system may cause data loss on old atmosphere system, and a backup is recommended.\n")
    @GeoConfig.KeyComment("维度ID Dimension ID")
    @GeoConfig.ValueComment("大气系统信息，为一个JSON对象。Atmosphere system information, which is a JSON object.\n" +
            "id - 当前维度采用的大气系统ID。The atmosphere system ID used by the current dimension.\n" +
            "   可选值 Available values:\n" +
            "   surface - 主世界大气系统，类似现实的地球大气系统 An Earth-like atmosphere system.\n" +
            "   vanilla - 原版大气系统，基于Minecraft原版的生物群系 An atmosphere system based on biomes.\n" +
            "   close - 地狱大气系统 Atmosphere system designed for Hall.\n" +
            "   第三方大气系统ID - 更改此值为第三方大气系统ID以使用第三方模组提供的大气系统. Change this value to a third-party atmosphere system ID to use atmosphere systems provided by third-party mods.\n" +
            "   none - 无大气系统. No atmosphere system.\n" +
            "不同大气系统有不同的配置项，请参阅相关文档获取详细信息。\n" +
            "Different atmosphere systems have different configuration items. Please refer to the relevant documentation for detailed information.")
    @Config.RequiresMcRestart
    private static final ConfigMap<Integer, AtmosphereSystemInfo> ATMOSPHERE_SYSTEM_TYPES =
            new ConfigMap<Integer, AtmosphereSystemInfo>(CATEGORY_ATMOSPHERE,"customAtmosphereSystem",
                    Integer::parseInt,AtmosphereSystemInfo::new,
                    new ConfigEntry<>(0, SurfaceAtmosphereSystemInfo.create()
                            .waterEvaporate(true)
                            .waterFreeze(true)
                            .setRainSmoothingConstant(256)
                            .setVaporExchangeRate(1e-6)
                            .setMaxLoadDistance(100)),
                    new ConfigEntry<>(-1, CloseAtmosphereSystemInfo.create()
                            .setFinalTemperature(CloseAtmosphereSystem.HELL_TEMP)
                            .setPressure(2e5)
                            .setMaxWindSpeed(4)
                            .waterEvaporate(true)
                            .waterFreeze(false)
                            .setVaporExchangeRate(1e-5)
                            .setRainSmoothingConstant(Integer.MAX_VALUE)
                            .setMaxLoadDistance(100)),
                    new ConfigEntry<>(1, VanillaAtmosphereSystemInfo.create()
                            .setMaxWaterDrainedMultiplier(50000)
                            .setRainingCloudExponent(20)
                            .setThunderingCloudExponent(40)
                            .waterEvaporate(false)
                            .waterFreeze(false)
                            .setVaporExchangeRate(0)
                            .setRainSmoothingConstant(Integer.MAX_VALUE)
                            .setMaxLoadDistance(100))){
                @Override
                public void load(@Nonnull Configuration config) {
                    super.load(config);
                    GeoAtmosphereSetting.setAtmosphereSystemInfoMap(value);
                }
    }.setKeyClass(Integer.class).setValueClass(AtmosphereSystemInfo.class);

    @GeoConfig.Support(since = "0.1")
    @Deprecated
    @Config.Comment("方块每1立方分米的热容，默认为2000，单位为FE/(dm^3·K),可以用 比热容*密度/1000 计算(国际标准单位)\n" +
            "Volumetric heat capacity per cubic decimeter of a block, default 2000, in FE/(dm^3·K). Can be calculated as specificHeatCapacity * density / 1000 (SI units).")
    @Config.RequiresMcRestart
    private static final ConfigMap<ConfigurableBlockState,Integer> SPECIFIC_HEAT_CAPACITIES =
            new ConfigMap<ConfigurableBlockState,Integer>(CATEGORY_ATMOSPHERE,"specificHeatCapacities",
                    ConfigurableBlockState::getInstanceByString, Integer::parseInt,
                    new BlockIntegerEntry("example_mod:block",6767)){
                @Override
                public void load(@Nonnull final Configuration config) {
                    super.load(config);
                }
            };

    @GeoConfig.Support(since = "0.1")
    @Config.Comment("下垫面方块的反射率，默认为12%，单位为%\nUnderlying surface block reflectivity (albedo), default 12%, in percent.")
    @Config.RequiresMcRestart
    @Deprecated
    public static final ConfigMap<ConfigurableBlockState,Integer> UNDERLYING_REFLECTIVITY =
            new ConfigMap<ConfigurableBlockState,Integer>(CATEGORY_ATMOSPHERE,"underlyingReflectivity",
                    ConfigurableBlockState::getInstanceByString,Integer::parseInt,
                    //水
                    new BlockIntegerEntry("example_mod:block",5)){
                @Override
                public void load(@Nonnull Configuration config) {
                    super.load(config);
                }
            };

    @GeoConfig.Support(since = "0.1")
    @Config.Comment("是否允许炼药锅接无限量的水，即在接水时不会消耗大气水\n" +
            "Whether to allow cauldrons to receive unlimited water, i.e. collecting water does not consume atmospheric moisture.")
    public static final ConfigBoolean ALLOW_CAULDRON_GET_INFINITE_WATER = new ConfigBoolean(CATEGORY_ATMOSPHERE,"allowCauldronGetInfiniteWater", false);

    @Config.RangeInt(min = 2)
    @GeoConfig.Support(since = "0.1")
    @Config.Comment("大气重新计算下垫面性质的间隔时间，单位为大气刻\n" +
            "Interval for the atmosphere to recalculate underlying surface properties, in atmosphere ticks.")
    public static final ConfigInteger ATMOSPHERE_UNDERLYING_RECALCULATE_GAP = new ConfigInteger(CATEGORY_ATMOSPHERE, "atmosphereUnderlyingRecalculateGap",400){
        @Override
        public void load(@Nonnull final Configuration config) {
            super.load(config);
            GeoAtmosphereSetting.setUnderlyingReloadGap(value);
        }

        @Override
        public void setValue(@Nonnull final Integer newValue) {
            super.setValue(newValue);
            GeoAtmosphereSetting.setUnderlyingReloadGap(value);
        }
    };
}
