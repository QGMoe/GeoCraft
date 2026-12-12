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

import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class TSVTable<L> {
    private final String[] titles;
    private final String[] indexes;
    private final List<String[]> rows = new ArrayList<>();
    private final IndexDefinition<L> indexDef;

    private @Nullable L[] caches;

    public TSVTable(final @Nonnull String[] titles,
                    final @Nonnull List<String[]> rows,
                    final @Nonnull IndexDefinition<L> definition){
        if(!definition.title.equals(titles[0])) throw new IllegalArgumentException("Couldn't find title "+ definition.title);
        this.titles = Arrays.copyOfRange(titles, 1, titles.length);
        indexes = new String[rows.size()];
        for(int i = 0; i< indexes.length; i++){
            final String[] vals = rows.get(i);
            if(vals.length == 0) indexes[i] = StringUtils.EMPTY;
            else indexes[i] = vals[0];
        }
        this.rows.addAll(rows.stream()
                .map(s -> s.length > 0?Arrays.copyOfRange(s, 1, s.length): ArrayUtils.EMPTY_STRING_ARRAY)
                .collect(Collectors.toList()));
        this.indexDef = definition;
    }

    @Nonnull
    public <T> Pair<L,T>[] process(final @Nonnull ColumnDefinition<L,T> definition){
        final int index = getColumnIndexOf(definition);
        if(index <0) throw new IllegalArgumentException();
        @SuppressWarnings("unchecked") final Pair<L,T>[] list = new Pair[indexes.length];
        for(int i = 0; i< indexes.length; i++){
            final String[] row = rows.get(i);
            final @Nonnull L l = getIndexAt(i);
            if(row.length<=index) list[i] = Pair.of(l,definition.transform(l,StringUtils.EMPTY));
            else list[i] = Pair.of(l,definition.transform(l,row[index]));
        }
        return list;
    }

    @Nonnull
    public <T> T[] fetch(final @Nonnull ColumnDefinition<L,T> definition, final @Nonnull Function<Integer,T[]> factory){
        return fetch(definition,factory,null);
    }

    @Nonnull
    public <T> T[] fetch(final @Nonnull ColumnDefinition<L,T> definition,
                         final @Nonnull Function<Integer,T[]> factory,
                         final @Nullable Function<Integer,T[]> defaultFactory){
        final int index = getColumnIndexOf(definition);
        if(index <0) if(defaultFactory == null) throw new IllegalArgumentException();
        else return defaultFactory.apply(indexes.length);
        final T[] list = factory.apply(indexes.length);
        for(int i = 0; i< indexes.length; i++){
            final String[] row = rows.get(i);
            final @Nonnull L l = getIndexAt(i);
            if(row.length<=index) list[i] = definition.transform(l,StringUtils.EMPTY);
            else list[i] = definition.transform(l,row[index]);
        }
        return list;
    }

    @Nonnull
    @SuppressWarnings("unchecked")
    public L getIndexAt(final int i){
        if(caches == null) caches = (L[]) new Object[indexes.length];
        return caches[i] == null? caches[i] = indexDef.transform(indexes[i]) :caches[i];
    }

    private int getColumnIndexOf(final @Nonnull ColumnDefinition<L,?> def){
        int index = -1;
        for (int i=0;i<titles.length;i++){
            if(def.title.equals(titles[i])){
                index = i;
                break;
            }
        }
        return index;
    }

    public static final class IndexDefinition<T>{
        private final String title;
        private final Function<String, T> transformer;

        public IndexDefinition(final @Nonnull String title,
                               final @Nonnull Function<String, T> transformer) {
            this.title = title;
            this.transformer = transformer;
        }

        @Nonnull
        public T transform(final @Nonnull String val){
            return transformer.apply(val);
        }
    }

    public static final class ColumnDefinition<L,T>{
        private final String title;
        private final BiFunction<L, String, T> transformer;

        public ColumnDefinition(final @Nonnull String title,
                                final @Nonnull BiFunction<L, String, T> transformer) {
            this.title = title;
            this.transformer = transformer;
        }

        @Nullable
        public T transform(final @Nonnull L l,final @Nonnull String val){
            return transformer.apply(l,val);
        }
    }
}
