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

package moe.qingu.orbtellus.configs.tsv;

import moe.qingu.nickel.util.StringUtils;
import moe.qingu.orbtellus.MixinEarlyInit;
import moe.qingu.orbtellus.api.configs.value.minecraft.ConfigurableBlockState;
import moe.qingu.orbtellus.api.setting.GeoBlockSetting;
import net.minecraftforge.fml.common.Loader;
import org.apache.commons.lang3.tuple.Pair;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.stream.Collectors;

public final class AtmosphereTSVConfig {
    private static final TSVTable.IndexDefinition<ConfigurableBlockState> INDEX_DEFINITION =
            new TSVTable.IndexDefinition<>("BlockState", s ->{
                final @Nullable ConfigurableBlockState state = ConfigurableBlockState.getInstanceByString(s);
                if(state == null) throw new IllegalArgumentException(s);
                return state;
            });

    private AtmosphereTSVConfig(){}

    public static void init(final @Nonnull File atmosphereDir){
        final File configFile = new File(atmosphereDir, "blocks.csv"); //csv便于excel打开
        final Path path = configFile.toPath();

        if(!configFile.exists()) {
            try (final @Nullable InputStream in = TSVParser.class.getResourceAsStream("/assets/geocraft/orbtellus/atmosphere/blocks.csv")) {
                Objects.requireNonNull(in);
                Files.copy(in, path);
            } catch (final @Nonnull IOException e) {
                throw new RuntimeException(e);
            }
        }

        load(path);
    }

    private static void load(final @Nonnull Path playerConfigPath){
        final @Nonnull List<Map<ConfigurableBlockState, ConfigEntry>> configs = Loader.instance().getActiveModList().parallelStream()
                .map(container ->
                        TSVParser.parseResourceFile("/assets/" + container.getModId() + "/orbtellus/atmosphere/blocks.tsv",
                                INDEX_DEFINITION))
                .filter(Objects::nonNull)
                .map(AtmosphereTSVConfig::readConfigs)
                .collect(Collectors.toList());
        try {
            configs.add(readConfigs(playerConfigPath));
        } catch (final IOException e) {
            throw new RuntimeException("Error occurred when parsing "+playerConfigPath,e);
        }

        configs.stream().collect(ConfigModes.createFinalCollector((old, entry)->
                new ConfigEntry(
                        entry.existence | old.existence,
                        (old.existence & 1) == 0? entry.heatCapacity: old.heatCapacity,
                        (old.existence & 0b10) == 0? entry.reflectivity: old.reflectivity,
                        (byte) -1
                )
        )).forEach((b,e)->{
            if((e.existence & 1) != 0) GeoBlockSetting.setBlockHeatCapacity(b, e.heatCapacity);
            if((e.existence & 0b10) != 0) GeoBlockSetting.setBlockReflectivity(b, e.reflectivity);
        });
    }

    @Nonnull
    private static Map<ConfigurableBlockState,ConfigEntry> readConfigs(final @Nonnull Path path) throws IOException {
        return readConfigs(TSVParser.parse(path, INDEX_DEFINITION));
    }

    @Nonnull
    private static Map<ConfigurableBlockState,ConfigEntry> readConfigs(final @Nonnull TSVTable<ConfigurableBlockState> table){
        final BiFunction<ConfigurableBlockState,String,Integer> transformer = (b,s) ->
        {
            final String v = StringUtils.strip(s);
            return v.isEmpty()?null:Integer.parseInt(v);
        };

        final @Nonnull Pair<ConfigurableBlockState,Integer>[] heatCapacities =
                table.process(new TSVTable.ColumnDefinition<>("HeatCapacity", transformer));

        final @Nonnull Integer[] reflectivity = table.fetch(new TSVTable.ColumnDefinition<>("Reflectivity",transformer), Integer[]::new);

        final @Nonnull Byte[] modes = ConfigModes.readModes(table);

        final Map<ConfigurableBlockState,ConfigEntry> map = new HashMap<>();
        for(int i=0;i<heatCapacities.length;i++){
            final ConfigurableBlockState state = heatCapacities[i].getKey();
            if(map.containsKey(state)) MixinEarlyInit.LOGGER.warn("Find duplicated key {} at row {}", state ,i);
            final Integer heat = heatCapacities[i].getValue();
            final Integer ref = reflectivity[i];
            map.put(state,new ConfigEntry(
                    (heat == null? 0 : 1) |
                            (ref == null? 0 : 0b10),
                    heat == null? -1:heat,
                    ref == null? -1:ref,
                    modes[i]
            ));
        }

        return map;
    }

    private static final class ConfigEntry extends ConfigModes.ModeEntry {
        final int existence;
        final int heatCapacity;
        final int reflectivity;

        private ConfigEntry(final int existence,
                            final int heatCapacity,
                            final int reflectivity,
                            final byte mode) {
            super(mode);
            this.existence = existence;
            this.heatCapacity = heatCapacity;
            this.reflectivity = reflectivity;
        }
    }
}
