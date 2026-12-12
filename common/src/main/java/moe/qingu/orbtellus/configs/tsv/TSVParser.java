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
import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedList;

public final class TSVParser {

    @Nonnull
    public static <L> TSVTable<L> parse(final @Nonnull Path path, final @Nonnull TSVTable.LeftDefinition<L> definition) throws IOException {
        final byte[] data = Files.readAllBytes(path);
        final int begin = (Byte.toUnsignedInt(data[0]) << 8) | Byte.toUnsignedInt(data[1]);
        final Charset charset = begin == 0xFFFE || begin == 0xFEFF? StandardCharsets.UTF_16 :StandardCharsets.UTF_16BE;
        final String content = new String(data, charset);
        final BufferedReader reader = new BufferedReader(new StringReader(content));
        String line;
        final @Nonnull LinkedList<String[]> rows = new LinkedList<>();
        while ((line = reader.readLine()) != null){
            if(StringUtils.strip(line).isEmpty()) continue;
            final String[] cells = line.split("\t", -1);
            for(int i=0;i<cells.length;i++) cells[i] = unquote(cells[i]);
            rows.add(cells);
        }
        final String[] titles = rows.removeFirst();
        return new TSVTable<>(titles, rows, definition);
    }

    @Nonnull
    private static String unquote(final @Nonnull String s){ //按csv来，因为excel会这样干
        if(s.length()>=2 && s.charAt(0) == '"' && s.charAt(s.length()-1) == '"'){
            return s.substring(1,s.length()-1).replace("\"\"","\"");
        }
        else return s;
    }
}
