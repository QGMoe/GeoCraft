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
import net.minecraftforge.fluids.Fluid;

import javax.annotation.Nonnull;
import java.util.Random;

/**
 * @author QGMoe
 */
public final class MillibucketUnit {
    public static final long BUCKET_VOLUME = Fluid.BUCKET_VOLUME;
    public static final long QUANTA_VOLUME = BUCKET_VOLUME >> 3;
    public static final int BUCKET_VOLUME_INT = Fluid.BUCKET_VOLUME;
    public static final int QUANTA_VOLUME_INT = (int) QUANTA_VOLUME;
    public static final double BUCKET_VOLUME_DOUBLE = Fluid.BUCKET_VOLUME;
    public static final double QUANTA_VOLUME_DOUBLE = (double) QUANTA_VOLUME;

    private MillibucketUnit(){}

    public static long toBucket(final long millibucket) {
        return Math.floorDiv(millibucket, MillibucketUnit.BUCKET_VOLUME);
    }

    public static long toBucketAsInt(final long millibucket) {
        return (int) Math.floorDiv(millibucket, MillibucketUnit.BUCKET_VOLUME);
    }

    public static long toQuanta(final long millibucket) {
        return Math.floorDiv(millibucket, MillibucketUnit.QUANTA_VOLUME);
    }

    public static int toQuantaAsInt(final long millibucket) {
        return (int) Math.floorDiv(millibucket, MillibucketUnit.QUANTA_VOLUME);
    }

    public static long toQB(final long millibucket){
        return millibucket * QBUnit.MILLIBUCKET_VOLUME;
    }

    public static double toFractionalBucket(final long millibucket) {
        return millibucket / MillibucketUnit.BUCKET_VOLUME_DOUBLE;
    }

    public static double toFractionalQuanta(final long millibucket) {
        return millibucket / MillibucketUnit.QUANTA_VOLUME_DOUBLE;
    }

    public static double toFractionalQB(final long millibucket) {
        return millibucket * QBUnit.MILLIBUCKET_VOLUME_DOUBLE;
    }

    public static long sampleBucket(@Nonnull final Random rand, final long millibucket) {
        return LaminariferMathUtil.sample(rand, millibucket, MillibucketUnit.BUCKET_VOLUME);
    }

    public static long sampleQuanta(@Nonnull final Random rand,final long millibucket) {
        return LaminariferMathUtil.sample(rand, millibucket, MillibucketUnit.QUANTA_VOLUME);
    }

    public static int sampleBucketAsInt(@Nonnull final Random rand, final long millibucket) {
        return (int) LaminariferMathUtil.sample(rand, millibucket, MillibucketUnit.BUCKET_VOLUME);
    }

    public static int sampleQuantaAsInt(@Nonnull final Random rand,final long millibucket) {
        return (int) LaminariferMathUtil.sample(rand, millibucket, MillibucketUnit.QUANTA_VOLUME);
    }
}
