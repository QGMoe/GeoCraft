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
import moe.qingu.orbtellus.geography.soil.OTCSoilType;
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

public final class SoilTSVConfig {
    private static final TSVTable.IndexDefinition<OTCSoilType> INDEX_DEFINITION =
            new TSVTable.IndexDefinition<>("Soil", OTCSoilType::getInstanceByString);

    private SoilTSVConfig(){}

    public static void init(final @Nonnull File soilDir){
        final File configFile = new File(soilDir, "paras.csv"); //csv便于excel打开
        final Path path = configFile.toPath();

        if(!configFile.exists()) {
            try (final @Nullable InputStream in = TSVParser.class.getResourceAsStream("/assets/geocraft/orbtellus/soil/paras.csv")) {
                Objects.requireNonNull(in);
                Files.copy(in, path);
            } catch (final @Nonnull IOException e) {
                throw new RuntimeException(e);
            }
        }

        load(path);
    }

    private static void load(final @Nonnull Path playerConfigPath){
        final @Nonnull List<Map<OTCSoilType, ConfigEntry>> configs = Loader.instance().getActiveModList().parallelStream()
                .map(container ->
                        TSVParser.parseResourceFile(
                                "/assets/" + container.getModId() + "/orbtellus/soil/paras.tsv",
                                INDEX_DEFINITION))
                .filter(Objects::nonNull)
                .map(SoilTSVConfig::readConfigs)
                .collect(Collectors.toList());
        try {
            configs.add(readConfigs(playerConfigPath));
        } catch (final IOException e) {
            throw new RuntimeException("Error occurred when parsing "+playerConfigPath,e);
        }

        configs.stream().collect(ConfigModes.createFinalCollector((old, entry)->
                new ConfigEntry(
                        entry.existence | old.existence,
                        (old.existence & 1) == 0? entry.$孔隙大小: old.$孔隙大小,
                        (old.existence & 0b10) == 0? entry.$孔隙分布: old.$孔隙分布,
                        (old.existence & 0b100) == 0? entry.$孔隙连通度: old.$孔隙连通度,
                        (old.existence & 0b1000) == 0? entry.$基础黏聚力 : old.$基础黏聚力,
                        (byte) -1
                )
        )).forEach((b,e)-> b.设置参数(e.$孔隙大小, e.$孔隙分布, e.$孔隙连通度, e.$基础黏聚力));
    }

    @Nonnull
    private static Map<OTCSoilType, ConfigEntry> readConfigs(final @Nonnull Path path) throws IOException {
        return readConfigs(TSVParser.parse(path, INDEX_DEFINITION));
    }

    @Nonnull
    private static Map<OTCSoilType, ConfigEntry> readConfigs(final @Nonnull TSVTable<OTCSoilType> table){
        final BiFunction<OTCSoilType,String,Double> transformer = (b, s) ->
        {
            final String v = StringUtils.strip(s);
            return v.isEmpty()?null:Double.parseDouble(v);
        };

        final @Nonnull Pair<OTCSoilType,Double>[] $孔隙大小表 = table.process(new TSVTable.ColumnDefinition<>("Diameter", transformer));
        final @Nonnull Double[] $孔隙分布表 = table.fetch(new TSVTable.ColumnDefinition<>("Distribution",transformer), Double[]::new);
        final @Nonnull Double[] $孔隙连通度表 = table.fetch(new TSVTable.ColumnDefinition<>("Connectivity",transformer), Double[]::new);
        final @Nonnull Double[] $基础黏聚力表 = table.fetch(new TSVTable.ColumnDefinition<>("Cohesion",transformer), Double[]::new);

        final @Nonnull Byte[] modes = ConfigModes.readModes(table);

        final Map<OTCSoilType, ConfigEntry> map = new HashMap<>();
        for(int i=0;i<$孔隙大小表.length;i++){
            final OTCSoilType state = $孔隙大小表[i].getKey();
            if(map.containsKey(state)) throw new IllegalArgumentException("Find duplicated key "+state.configName);
            final Double $大小 = $孔隙大小表[i].getValue();
            final Double $分布 = $孔隙分布表[i];
            final Double $连通度 = $孔隙连通度表[i];
            final Double $黏聚力  = $基础黏聚力表[i];
            map.put(state, new ConfigEntry(
                    ($大小 == null? 0 : 1) |
                            ($分布 == null? 0 : 0b10) |
                            ($连通度 == null? 0 : 0b100) |
                            ($黏聚力 == null? 0: 0b1000),
                    $大小 == null? Double.NaN:$大小,
                    $分布 == null? Double.NaN:$分布,
                    $连通度 == null? Double.NaN:$连通度,
                    $黏聚力 == null? Double.NaN:$黏聚力,
                    modes[i]
            ));
        }

        return map;
    }

    private static final class ConfigEntry extends ConfigModes.ModeEntry {
        final int existence;
        final double $孔隙大小;
        final double $孔隙分布;
        final double $孔隙连通度;
        final double $基础黏聚力;

        private ConfigEntry(final int existence,
                            final double $孔隙大小,
                            final double $孔隙分布,
                            final double $孔隙连通度,
                            final double $基础黏聚力,
                            final byte mode) {
            super(mode);
            this.existence = existence;
            this.$孔隙大小 = $孔隙大小;
            this.$孔隙分布 = $孔隙分布;
            this.$孔隙连通度 = $孔隙连通度;
            this.$基础黏聚力 = $基础黏聚力;
        }
    }
}
