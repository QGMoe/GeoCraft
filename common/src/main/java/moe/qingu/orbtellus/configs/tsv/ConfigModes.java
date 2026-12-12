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

import javax.annotation.Nonnull;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.stream.Collector;
import java.util.stream.IntStream;

public final class ConfigModes {
    static final byte MODE_ALWAYS = 0;
    static final byte MODE_NEVER = 1;
    static final byte MODE_COMBINE = 2;
    static final String[][] MODE_WORDS = new String[][]{
            new String[]{"always","replace","覆盖"},
            new String[]{"never","保留"},
            new String[]{"combine","组合"}
    };

    private ConfigModes(){}

    @Nonnull
    public static Byte[] readModes(final @Nonnull TSVTable<?> table){
        return table.fetch(new TSVTable.ColumnDefinition<>("Mode",(b,s)->{
            final String v = StringUtils.strip(s);
            if(v.isEmpty()) return ConfigModes.MODE_ALWAYS;
            for(byte i=0;i<3;i++) for(final String w: ConfigModes.MODE_WORDS[i]) if(w.equalsIgnoreCase(v)) return i;
            return ConfigModes.MODE_ALWAYS;
        }), Byte[]::new, size -> IntStream.range(0,size).mapToObj(i -> ConfigModes.MODE_ALWAYS).toArray(Byte[]::new));
    }

    @Nonnull
    public static <L,R extends ModeEntry> Collector<Map<L,R>,? extends Map<L,R>,Map<L,R>>
    createFinalCollector(final @Nonnull BiFunction<R,R,R> combiner){
        return Collector.of(
                HashMap::new,
                (collector,cs) ->
                        cs.forEach((key,entry)->{
                            if(!collector.containsKey(key)) collector.put(key,entry);
                            else {
                                final R old = collector.get(key);
                                switch (entry.mode){
                                    case ConfigModes.MODE_NEVER:return;
                                    case ConfigModes.MODE_COMBINE:{
                                        collector.put(key, combiner.apply(old, entry));
                                        break;
                                    }case ConfigModes.MODE_ALWAYS:{
                                        collector.put(key, entry);
                                        break;
                                    } default: throw new IllegalArgumentException("Illegal mode:"+entry.mode);
                                }
                            }
                        }),
                (a,b)->{
                    a.putAll(b);
                    return a;
                } //不会被调用
        );
    }

    public static class ModeEntry {
        final byte mode;

        public ModeEntry(final byte mode) {
            this.mode = mode;
        }
    }
}
