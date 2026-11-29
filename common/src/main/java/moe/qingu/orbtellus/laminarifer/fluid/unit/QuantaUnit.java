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

package moe.qingu.orbtellus.laminarifer.fluid.unit;

import moe.qingu.orbtellus.laminarifer.util.math.LaminariferMathUtil;

import javax.annotation.Nonnull;
import java.util.Random;

/**
 * @author QGMoe
 */
public final class QuantaUnit {
    public static final long BUCKET_VOLUME = 8L;
    public static final int BUCKET_VOLUME_INT = (int) BUCKET_VOLUME;
    public static final double BUCKET_VOLUME_DOUBLE = (double) BUCKET_VOLUME;

    private QuantaUnit(){}

    public static long toBucket(final long quanta) {
        return quanta >> 3;
    }

    public static int toBucketAsInt(final long quanta) {
        return (int) (quanta >> 3);
    }

    public static long toMillibucket(final long quanta) {
        return quanta * MillibucketUnit.QUANTA_VOLUME;
    }

    public static int toMillibucketAsInt(final long quanta) {
        return (int) (quanta * MillibucketUnit.QUANTA_VOLUME);
    }

    public static long toQB(final long quanta){
        return quanta * QBUnit.QUANTA_VOLUME;
    }

    public static double toFractionalBucket(final long quanta) {
        return quanta / BUCKET_VOLUME_DOUBLE;
    }

    public static long sampleBucket(@Nonnull final Random rand, final long quanta) {
        return LaminariferMathUtil.sample(rand, quanta, BUCKET_VOLUME);
    }

    public static int sampleBucketAsInt(@Nonnull final Random rand, final long quanta) {
        return (int) LaminariferMathUtil.sample(rand, quanta, BUCKET_VOLUME);
    }
}
