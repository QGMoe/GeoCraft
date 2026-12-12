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
import org.apache.commons.io.IOUtils;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.nio.ByteBuffer;
import java.nio.charset.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedList;

public final class TSVParser {

    private TSVParser(){}

    @Nullable
    public static <L> TSVTable<L> parseResourceFile(final @Nonnull String path, final @Nonnull TSVTable.IndexDefinition<L> definition){
        try (final @Nullable InputStream in = AtmosphereTSVConfig.class.getResourceAsStream(path)){
            if(in == null) return null;
            final byte[] bytes = IOUtils.toByteArray(in);
            return TSVParser.parse(bytes, definition);
        } catch (final IOException e) {
            MixinEarlyInit.LOGGER.warn("Error occurred when parsing {}",path);
            return null;
        }
    }

    @Nonnull
    public static <L> TSVTable<L> parse(final @Nonnull Path path, final @Nonnull TSVTable.IndexDefinition<L> definition) throws IOException {
        try {
            return parse(Files.readAllBytes(path), definition);
        } catch (final IOException e) {
            throw e;
        }catch (final Exception e){
            throw new RuntimeException("Error occurred when parsing file "+path,e);
        }
    }

    @Nonnull
    public static <L> TSVTable<L> parse(final @Nonnull byte[] data, final @Nonnull TSVTable.IndexDefinition<L> definition) throws IOException {
        final BufferedReader reader = new BufferedReader(new StringReader(toString(data)));
        String line;
        final @Nonnull LinkedList<String[]> rows = new LinkedList<>();
        while ((line = reader.readLine()) != null){
            if(StringUtils.strip(line).isEmpty()) continue;
            final String[] cells = line.split("\t", -1);
            for(int i=0;i<cells.length;i++) cells[i] = unquote(cells[i]);
            rows.add(cells);
        }
        if(rows.isEmpty() || rows.getFirst().length == 0) throw new IllegalArgumentException("The content is empty!");
        final String[] titles = rows.removeFirst();
        return new TSVTable<>(titles, rows, definition);
    }

    private static int getBegin(final @Nonnull byte[] data){
        int res = 0;
        for(int i=0;i<4;i++){
            if(i >= data.length) break;
            res |= Byte.toUnsignedInt(data[i]) << (24 - (i<<3));
        }
        return res;
    }

    @Nonnull
    private static String toString(final @Nonnull byte[] data){
        final @Nonnull Charset charset = guessCharset(data);
        final @Nonnull String content;
        if(charset == StandardCharsets.UTF_8){ //BOM
            content = new String(data, 3, data.length - 3, charset);
        }
        else if(charset == StandardCharsets.UTF_16LE) content = new String(data, StandardCharsets.UTF_8);
        else content = new String(data, charset);
        return content;
    }

    @Nonnull
    private static Charset guessCharset(final @Nonnull byte[] data){
        final int begin = getBegin(data);
        if((begin >>> 16 )  == 0xFFFE || (begin >>> 16) == 0xFEFF) return StandardCharsets.UTF_16;
        else if((begin >>> 8) == 0xEF_BB_BF) return StandardCharsets.UTF_8;
        else {
            try {
                StandardCharsets.UTF_8.newDecoder()
                        .onMalformedInput(CodingErrorAction.REPORT)
                        .onUnmappableCharacter(CodingErrorAction.REPORT)
                        .decode(ByteBuffer.wrap(data));
                return StandardCharsets.UTF_16LE; //stand for utf8
            } catch (final CharacterCodingException ignored) {}
            if(Charset.isSupported("GBK")) return Charset.forName("GBK");
            else if(Charset.isSupported("windows-1252")) return Charset.forName("windows-1252");
            else return StandardCharsets.ISO_8859_1;
        }
    }

    @Nonnull
    private static String unquote(final @Nonnull String s){ //按csv来，因为excel会这样干
        if(s.length()>=2 && s.charAt(0) == '"' && s.charAt(s.length()-1) == '"'){
            return s.substring(1,s.length()-1).replace("\"\"","\"");
        }
        else return s;
    }
}
