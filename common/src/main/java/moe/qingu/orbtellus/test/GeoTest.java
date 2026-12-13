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

package moe.qingu.orbtellus.test;

import moe.qingu.orbtellus.test.other.FFMWin32SleepTest;
import net.minecraft.util.ResourceLocation;
import moe.qingu.orbtellus.test.finite.FluidDrainMixinTest;
import moe.qingu.orbtellus.test.snow.SnowMixinText;
import moe.qingu.orbtellus.test.soil.SoilMixinTest;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author QGMoe
 */
public final class GeoTest {

    private static final Map<ResourceLocation,GeoTestItem> tests = new HashMap<>();

    static {
        register(new FluidDrainMixinTest());
        register(new SoilMixinTest());
        register(new SnowMixinText());
        register(new FFMWin32SleepTest());
    }

    public static void register(final @Nonnull GeoTestItem item){
        tests.put(item.getId(),item);
    }

    @Nullable
    public static GeoTestItem query(final @Nonnull ResourceLocation id){
        return tests.get(id);
    }

    @Nonnull
    public static Collection<ResourceLocation> queryAll(){
        return tests.keySet().stream().sorted(Comparator.comparing(ResourceLocation::toString)).collect(Collectors.toList());
    }
}
