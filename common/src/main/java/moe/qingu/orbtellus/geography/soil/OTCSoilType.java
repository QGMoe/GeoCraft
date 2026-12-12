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

package moe.qingu.orbtellus.geography.soil;

import moe.qingu.orbtellus.api.soil.Soil;
import moe.qingu.orbtellus.api.util.annotation.EarlyLoaded;

import javax.annotation.Nonnull;

/**
 * @author QiguaiAAAA
 */
@EarlyLoaded
public enum OTCSoilType {
    DIRT       ("dirt",       12d,  1.73d, 0.57d, 5d),
    COARSE_DIRT("coarse_dirt",25d,  1.40d, 0.80d, 5d),
    PODZOL     ("podzol",     20d,  1.50d, 0.80d, 5d),
    GRASS      ("grass",      10d,  1.73d, 0.80d, 8d),
    GRASS_PATH ("grass_path", 8d,   1.60d, 0.15d, 8d),
    SAND       ("sand",       166d, 0.73d, 1.00d, 0d),
    GRAVEL     ("gravel",     1000d,0.60d, 1.00d, 0d),
    FARMLAND   ("farmland",   15d,  1.80d, 0.90d, 5d),
    CLAY       ("clay",       1.5d, 2.20d, 0.90d, 15d);

    static final OTCSoilType[] TYPES = values();

    public final String configName;

    /// @see Soil
    double $孔隙大小;
    double $孔隙分布;
    double $孔隙连通度;

    /// @see OTCSoil
    double $基础黏聚力;

    OTCSoilType(final @Nonnull String configName,
                final double $默认孔隙大小,
                final double $默认孔隙分布,
                final double $默认孔隙连通度,
                final double $默认基础黏聚力) {
        this.configName = configName;
        this.$孔隙大小 = $默认孔隙大小;
        this.$孔隙分布 = $默认孔隙分布;
        this.$孔隙连通度 = $默认孔隙连通度;
        this.$基础黏聚力 = $默认基础黏聚力;
    }

    public void 设置参数(final double $孔隙大小,
                         final double $孔隙分布,
                         final double $孔隙连通度,
                         final double $基础黏聚力){
        if(!Double.isNaN($孔隙大小)) this.$孔隙大小 = $孔隙大小;
        if(!Double.isNaN($孔隙分布)) this.$孔隙分布 = $孔隙分布;
        if(!Double.isNaN($孔隙连通度)) this.$孔隙连通度 = $孔隙连通度;
        if(!Double.isNaN($基础黏聚力)) this.$基础黏聚力 = $基础黏聚力;
    }

    @Nonnull
    public static OTCSoilType getInstanceByString(@Nonnull String str){
        str = str.trim();
        for(final @Nonnull OTCSoilType type: TYPES) if(type.configName.equalsIgnoreCase(str)) return type;
        throw new IllegalArgumentException(str);
    }

    @Override
    public String toString() {
        return configName;
    }
}
