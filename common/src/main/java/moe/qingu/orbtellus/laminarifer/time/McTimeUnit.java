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

package moe.qingu.orbtellus.laminarifer.time;

import moe.qingu.orbtellus.laminarifer.util.math.LaminariferMathUtil;

import javax.annotation.Nonnull;
import java.util.Random;

/**
 * @author QGMoe
 */
public enum McTimeUnit {
    DAY {
        @Override
        public final long toDay(final long time) {
            return time;
        }

        @Override
        public final long toHour(final long time) {
            return time * 24L;
        }

        @Override
        public final long toSimulationDay(final long time) {
            return time * 72L;
        }

        @Override
        public final long toMinute(final long time) {
            return time * 1440L;
        }

        @Override
        public final long toSimulationHour(final long time) {
            return time * 1728L;
        }

        @Override
        public final long toSecond(final long time) {
            return time * 86400L;
        }

        @Override
        public final long toSimulationMinute(final long time) {
            return time * 103680L;
        }

        @Override
        public final long toGameTick(final long time) {
            return time * 1728000L;
        }

        @Override
        public final long toSimulationSecond(final long time) {
            return time * 6220800L;
        }

        @Override
        public final long toMillisecond(final long time) {
            return time * 86400000L;
        }

        @Override
        public final double toFractionalDay(final long time) {
            return (double) time;
        }

        @Override
        public final double toFractionalHour(final long time) {
            return time * 24d;
        }

        @Override
        public final double toFractionalSimulationDay(final long time) {
            return time * 72d;
        }

        @Override
        public final double toFractionalMinute(final long time) {
            return time * 1440d;
        }

        @Override
        public final double toFractionalSimulationHour(final long time) {
            return time * 1728d;
        }

        @Override
        public final double toFractionalSecond(final long time) {
            return time * 86400d;
        }

        @Override
        public final double toFractionalSimulationMinute(final long time) {
            return time * 103680d;
        }

        @Override
        public final double toFractionalGameTick(final long time) {
            return time * 1728000d;
        }

        @Override
        public final double toFractionalSimulationSecond(final long time) {
            return time * 6220800d;
        }

        @Override
        public final double toFractionalMillisecond(final long time) {
            return time * 86400000d;
        }

        @Override
        public final long sampleDay(@Nonnull final Random rand,final long time) {
            return time;
        }

        @Override
        public final long sampleHour(@Nonnull final Random rand,final long time) {
            return toHour(time);
        }

        @Override
        public final long sampleSimulationDay(@Nonnull final Random rand,final long time) {
            return toSimulationDay(time);
        }

        @Override
        public final long sampleMinute(@Nonnull final Random rand,final long time) {
            return toMinute(time);
        }

        @Override
        public final long sampleSimulationHour(@Nonnull final Random rand,final long time) {
            return toSimulationHour(time);
        }

        @Override
        public final long sampleSecond(@Nonnull final Random rand,final long time) {
            return toSecond(time);
        }

        @Override
        public final long sampleSimulationMinute(@Nonnull final Random rand,final long time) {
            return toSimulationMinute(time);
        }

        @Override
        public final long sampleGameTick(@Nonnull final Random rand,final long time) {
            return toGameTick(time);
        }

        @Override
        public final long sampleSimulationSecond(@Nonnull final Random rand,final long time) {
            return toSimulationSecond(time);
        }

        @Override
        public final long sampleMillisecond(@Nonnull final Random rand,final long time) {
            return toMillisecond(time);
        }
    },
    HOUR {
        @Override
        public final long toDay(final long time) {
            return Math.floorDiv(time, 24L);
        }

        @Override
        public final long toHour(final long time) {
            return time;
        }

        @Override
        public final long toSimulationDay(final long time) {
            return time * 3L;
        }

        @Override
        public final long toMinute(final long time) {
            return time * 60L;
        }

        @Override
        public final long toSimulationHour(final long time) {
            return time * 72L;
        }

        @Override
        public final long toSecond(final long time) {
            return time * 3600L;
        }

        @Override
        public final long toSimulationMinute(final long time) {
            return time * 4320L;
        }

        @Override
        public final long toGameTick(final long time) {
            return time * 72000L;
        }

        @Override
        public final long toSimulationSecond(final long time) {
            return time * 259200L;
        }

        @Override
        public final long toMillisecond(final long time) {
            return time * 3600000L;
        }

        @Override
        public final double toFractionalDay(final long time) {
            return time / 24d;
        }

        @Override
        public final double toFractionalHour(final long time) {
            return (double) time;
        }

        @Override
        public final double toFractionalSimulationDay(final long time) {
            return time * 3d;
        }

        @Override
        public final double toFractionalMinute(final long time) {
            return time * 60d;
        }

        @Override
        public final double toFractionalSimulationHour(final long time) {
            return time * 72d;
        }

        @Override
        public final double toFractionalSecond(final long time) {
            return time * 3600d;
        }

        @Override
        public final double toFractionalSimulationMinute(final long time) {
            return time * 4320d;
        }

        @Override
        public final double toFractionalGameTick(final long time) {
            return time * 72000d;
        }

        @Override
        public final double toFractionalSimulationSecond(final long time) {
            return time * 259200d;
        }

        @Override
        public final double toFractionalMillisecond(final long time) {
            return time * 3600000d;
        }

        @Override
        public final long sampleDay(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time, 24L);
        }

        @Override
        public final long sampleHour(@Nonnull final Random rand,final long time) {
            return time;
        }

        @Override
        public final long sampleSimulationDay(@Nonnull final Random rand,final long time) {
            return toSimulationDay(time);
        }

        @Override
        public final long sampleMinute(@Nonnull final Random rand,final long time) {
            return toMinute(time);
        }

        @Override
        public final long sampleSimulationHour(@Nonnull final Random rand,final long time) {
            return toSimulationHour(time);
        }

        @Override
        public final long sampleSecond(@Nonnull final Random rand,final long time) {
            return toSecond(time);
        }

        @Override
        public final long sampleSimulationMinute(@Nonnull final Random rand,final long time) {
            return toSimulationMinute(time);
        }

        @Override
        public final long sampleGameTick(@Nonnull final Random rand,final long time) {
            return toGameTick(time);
        }

        @Override
        public final long sampleSimulationSecond(@Nonnull final Random rand,final long time) {
            return toSimulationSecond(time);
        }

        @Override
        public final long sampleMillisecond(@Nonnull final Random rand,final long time) {
            return toMillisecond(time);
        }
    },
    SIMULATION_DAY {
        @Override
        public final long toDay(final long time) {
            return Math.floorDiv(time, 72L);
        }

        @Override
        public final long toHour(final long time) {
            return Math.floorDiv(time, 3L);
        }

        @Override
        public final long toSimulationDay(final long time) {
            return time;
        }

        @Override
        public final long toMinute(final long time) {
            return time * 20L;
        }

        @Override
        public final long toSimulationHour(final long time) {
            return time * 24L;
        }

        @Override
        public final long toSecond(final long time) {
            return time * 1200L;
        }

        @Override
        public final long toSimulationMinute(final long time) {
            return time * 1440L;
        }

        @Override
        public final long toGameTick(final long time) {
            return time * 24000L;
        }

        @Override
        public final long toSimulationSecond(final long time) {
            return time * 86400L;
        }

        @Override
        public final long toMillisecond(final long time) {
            return time * 1200000L;
        }

        @Override
        public final double toFractionalDay(final long time) {
            return time / 72d;
        }

        @Override
        public final double toFractionalHour(final long time) {
            return time / 3d;
        }

        @Override
        public final double toFractionalSimulationDay(final long time) {
            return (double) time;
        }

        @Override
        public final double toFractionalMinute(final long time) {
            return time * 20d;
        }

        @Override
        public final double toFractionalSimulationHour(final long time) {
            return time * 24d;
        }

        @Override
        public final double toFractionalSecond(final long time) {
            return time * 1200d;
        }

        @Override
        public final double toFractionalSimulationMinute(final long time) {
            return time * 1440d;
        }

        @Override
        public final double toFractionalGameTick(final long time) {
            return time * 24000d;
        }

        @Override
        public final double toFractionalSimulationSecond(final long time) {
            return time * 86400d;
        }

        @Override
        public final double toFractionalMillisecond(final long time) {
            return time * 1200000d;
        }

        @Override
        public final long sampleDay(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time, 72L);
        }

        @Override
        public final long sampleHour(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time, 3L);
        }

        @Override
        public final long sampleSimulationDay(@Nonnull final Random rand,final long time) {
            return time;
        }

        @Override
        public final long sampleMinute(@Nonnull final Random rand,final long time) {
            return toMinute(time);
        }

        @Override
        public final long sampleSimulationHour(@Nonnull final Random rand,final long time) {
            return toSimulationHour(time);
        }

        @Override
        public final long sampleSecond(@Nonnull final Random rand,final long time) {
            return toSecond(time);
        }

        @Override
        public final long sampleSimulationMinute(@Nonnull final Random rand,final long time) {
            return toSimulationMinute(time);
        }

        @Override
        public final long sampleGameTick(@Nonnull final Random rand,final long time) {
            return toGameTick(time);
        }

        @Override
        public final long sampleSimulationSecond(@Nonnull final Random rand,final long time) {
            return toSimulationSecond(time);
        }

        @Override
        public final long sampleMillisecond(@Nonnull final Random rand,final long time) {
            return toMillisecond(time);
        }
    },
    MINUTE {
        @Override
        public final long toDay(final long time) {
            return Math.floorDiv(time, 1440L);
        }

        @Override
        public final long toHour(final long time) {
            return Math.floorDiv(time, 60L);
        }

        @Override
        public final long toSimulationDay(final long time) {
            return Math.floorDiv(time, 20L);
        }

        @Override
        public final long toMinute(final long time) {
            return time;
        }

        @Override
        public final long toSimulationHour(final long time) {
            return Math.floorDiv(time * 6L, 5L);
        }

        @Override
        public final long toSecond(final long time) {
            return time * 60L;
        }

        @Override
        public final long toSimulationMinute(final long time) {
            return time * 72L;
        }

        @Override
        public final long toGameTick(final long time) {
            return time * 1200L;
        }

        @Override
        public final long toSimulationSecond(final long time) {
            return time * 4320L;
        }

        @Override
        public final long toMillisecond(final long time) {
            return time * 60000L;
        }

        @Override
        public final double toFractionalDay(final long time) {
            return time / 1440d;
        }

        @Override
        public final double toFractionalHour(final long time) {
            return time / 60d;
        }

        @Override
        public final double toFractionalSimulationDay(final long time) {
            return time / 20d;
        }

        @Override
        public final double toFractionalMinute(final long time) {
            return (double) time;
        }

        @Override
        public final double toFractionalSimulationHour(final long time) {
            return time * 6d / 5d;
        }

        @Override
        public final double toFractionalSecond(final long time) {
            return time * 60d;
        }

        @Override
        public final double toFractionalSimulationMinute(final long time) {
            return time * 72d;
        }

        @Override
        public final double toFractionalGameTick(final long time) {
            return time * 1200d;
        }

        @Override
        public final double toFractionalSimulationSecond(final long time) {
            return time * 4320d;
        }

        @Override
        public final double toFractionalMillisecond(final long time) {
            return time * 60000d;
        }

        @Override
        public final long sampleDay(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time, 1440L);
        }

        @Override
        public final long sampleHour(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time, 60L);
        }

        @Override
        public final long sampleSimulationDay(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time, 20L);
        }

        @Override
        public final long sampleMinute(@Nonnull final Random rand,final long time) {
            return time;
        }

        @Override
        public final long sampleSimulationHour(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time * 6L, 5L);
        }

        @Override
        public final long sampleSecond(@Nonnull final Random rand,final long time) {
            return toSecond(time);
        }

        @Override
        public final long sampleSimulationMinute(@Nonnull final Random rand,final long time) {
            return toSimulationMinute(time);
        }

        @Override
        public final long sampleGameTick(@Nonnull final Random rand,final long time) {
            return toGameTick(time);
        }

        @Override
        public final long sampleSimulationSecond(@Nonnull final Random rand,final long time) {
            return toSimulationSecond(time);
        }

        @Override
        public final long sampleMillisecond(@Nonnull final Random rand,final long time) {
            return toMillisecond(time);
        }
    },
    SIMULATION_HOUR {
        @Override
        public final long toDay(final long time) {
            return Math.floorDiv(time, 1728L);
        }

        @Override
        public final long toHour(final long time) {
            return Math.floorDiv(time, 72L);
        }

        @Override
        public final long toSimulationDay(final long time) {
            return Math.floorDiv(time, 24L);
        }

        @Override
        public final long toMinute(final long time) {
            return Math.floorDiv(time * 5L, 6L);
        }

        @Override
        public final long toSimulationHour(final long time) {
            return time;
        }

        @Override
        public final long toSecond(final long time) {
            return time * 50L;
        }

        @Override
        public final long toSimulationMinute(final long time) {
            return time * 60L;
        }

        @Override
        public final long toGameTick(final long time) {
            return time * 1000L;
        }

        @Override
        public final long toSimulationSecond(final long time) {
            return time * 3600L;
        }

        @Override
        public final long toMillisecond(final long time) {
            return time * 50000L;
        }

        @Override
        public final double toFractionalDay(final long time) {
            return time / 1728d;
        }

        @Override
        public final double toFractionalHour(final long time) {
            return time / 72d;
        }

        @Override
        public final double toFractionalSimulationDay(final long time) {
            return time / 24d;
        }

        @Override
        public final double toFractionalMinute(final long time) {
            return time * 5d / 6d;
        }

        @Override
        public final double toFractionalSimulationHour(final long time) {
            return (double) time;
        }

        @Override
        public final double toFractionalSecond(final long time) {
            return time * 50d;
        }

        @Override
        public final double toFractionalSimulationMinute(final long time) {
            return time * 60d;
        }

        @Override
        public final double toFractionalGameTick(final long time) {
            return time * 1000d;
        }

        @Override
        public final double toFractionalSimulationSecond(final long time) {
            return time * 3600d;
        }

        @Override
        public final double toFractionalMillisecond(final long time) {
            return time * 50000d;
        }

        @Override
        public final long sampleDay(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time, 1728L);
        }

        @Override
        public final long sampleHour(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time, 72L);
        }

        @Override
        public final long sampleSimulationDay(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time, 24L);
        }

        @Override
        public final long sampleMinute(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time * 5L, 6L);
        }

        @Override
        public final long sampleSimulationHour(@Nonnull final Random rand,final long time) {
            return time;
        }

        @Override
        public final long sampleSecond(@Nonnull final Random rand,final long time) {
            return toSecond(time);
        }

        @Override
        public final long sampleSimulationMinute(@Nonnull final Random rand,final long time) {
            return toSimulationMinute(time);
        }

        @Override
        public final long sampleGameTick(@Nonnull final Random rand,final long time) {
            return toGameTick(time);
        }

        @Override
        public final long sampleSimulationSecond(@Nonnull final Random rand,final long time) {
            return toSimulationSecond(time);
        }

        @Override
        public final long sampleMillisecond(@Nonnull final Random rand,final long time) {
            return toMillisecond(time);
        }
    },
    SECOND {
        @Override
        public final long toDay(final long time) {
            return Math.floorDiv(time, 86400L);
        }

        @Override
        public final long toHour(final long time) {
            return Math.floorDiv(time, 3600L);
        }

        @Override
        public final long toSimulationDay(final long time) {
            return Math.floorDiv(time, 1200L);
        }

        @Override
        public final long toMinute(final long time) {
            return Math.floorDiv(time, 60L);
        }

        @Override
        public final long toSimulationHour(final long time) {
            return Math.floorDiv(time, 50L);
        }

        @Override
        public final long toSecond(final long time) {
            return time;
        }

        @Override
        public final long toSimulationMinute(final long time) {
            return Math.floorDiv(time * 6L, 5L);
        }

        @Override
        public final long toGameTick(final long time) {
            return time * 20L;
        }

        @Override
        public final long toSimulationSecond(final long time) {
            return time * 72L;
        }

        @Override
        public final long toMillisecond(final long time) {
            return time * 1000L;
        }

        @Override
        public final double toFractionalDay(final long time) {
            return time / 86400d;
        }

        @Override
        public final double toFractionalHour(final long time) {
            return time / 3600d;
        }

        @Override
        public final double toFractionalSimulationDay(final long time) {
            return time / 1200d;
        }

        @Override
        public final double toFractionalMinute(final long time) {
            return time / 60d;
        }

        @Override
        public final double toFractionalSimulationHour(final long time) {
            return time / 50d;
        }

        @Override
        public final double toFractionalSecond(final long time) {
            return (double) time;
        }

        @Override
        public final double toFractionalSimulationMinute(final long time) {
            return time * 6d / 5d;
        }

        @Override
        public final double toFractionalGameTick(final long time) {
            return time * 20d;
        }

        @Override
        public final double toFractionalSimulationSecond(final long time) {
            return time * 72d;
        }

        @Override
        public final double toFractionalMillisecond(final long time) {
            return time * 1000d;
        }

        @Override
        public final long sampleDay(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time, 86400L);
        }

        @Override
        public final long sampleHour(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time, 3600L);
        }

        @Override
        public final long sampleSimulationDay(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time, 1200L);
        }

        @Override
        public final long sampleMinute(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time, 60L);
        }

        @Override
        public final long sampleSimulationHour(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time, 50L);
        }

        @Override
        public final long sampleSecond(@Nonnull final Random rand,final long time) {
            return time;
        }

        @Override
        public final long sampleSimulationMinute(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time * 6L, 5L);
        }

        @Override
        public final long sampleGameTick(@Nonnull final Random rand,final long time) {
            return toGameTick(time);
        }

        @Override
        public final long sampleSimulationSecond(@Nonnull final Random rand,final long time) {
            return toSimulationSecond(time);
        }

        @Override
        public final long sampleMillisecond(@Nonnull final Random rand,final long time) {
            return toMillisecond(time);
        }
    },
    SIMULATION_MINUTE {
        @Override
        public final long toDay(final long time) {
            return Math.floorDiv(time, 103680L);
        }

        @Override
        public final long toHour(final long time) {
            return Math.floorDiv(time, 4320L);
        }

        @Override
        public final long toSimulationDay(final long time) {
            return Math.floorDiv(time, 1440L);
        }

        @Override
        public final long toMinute(final long time) {
            return Math.floorDiv(time, 72L);
        }

        @Override
        public final long toSimulationHour(final long time) {
            return Math.floorDiv(time, 60L);
        }

        @Override
        public final long toSecond(final long time) {
            return Math.floorDiv(time * 5L, 6L);
        }

        @Override
        public final long toSimulationMinute(final long time) {
            return time;
        }

        @Override
        public final long toGameTick(final long time) {
            return Math.floorDiv(time * 50L, 3L);
        }

        @Override
        public final long toSimulationSecond(final long time) {
            return time * 60L;
        }

        @Override
        public final long toMillisecond(final long time) {
            return Math.floorDiv(time * 2500L, 3L);
        }

        @Override
        public final double toFractionalDay(final long time) {
            return time / 103680d;
        }

        @Override
        public final double toFractionalHour(final long time) {
            return time / 4320d;
        }

        @Override
        public final double toFractionalSimulationDay(final long time) {
            return time / 1440d;
        }

        @Override
        public final double toFractionalMinute(final long time) {
            return time / 72d;
        }

        @Override
        public final double toFractionalSimulationHour(final long time) {
            return time / 60d;
        }

        @Override
        public final double toFractionalSecond(final long time) {
            return time * 5d / 6d;
        }

        @Override
        public final double toFractionalSimulationMinute(final long time) {
            return (double) time;
        }

        @Override
        public final double toFractionalGameTick(final long time) {
            return time * 50d / 3d;
        }

        @Override
        public final double toFractionalSimulationSecond(final long time) {
            return time * 60d;
        }

        @Override
        public final double toFractionalMillisecond(final long time) {
            return time * 2500d / 3d;
        }

        @Override
        public final long sampleDay(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time, 103680L);
        }

        @Override
        public final long sampleHour(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time, 4320L);
        }

        @Override
        public final long sampleSimulationDay(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time, 1440L);
        }

        @Override
        public final long sampleMinute(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time, 72L);
        }

        @Override
        public final long sampleSimulationHour(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time, 60L);
        }

        @Override
        public final long sampleSecond(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time * 5L, 6L);
        }

        @Override
        public final long sampleSimulationMinute(@Nonnull final Random rand,final long time) {
            return time;
        }

        @Override
        public final long sampleGameTick(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time * 50L, 3L);
        }

        @Override
        public final long sampleSimulationSecond(@Nonnull final Random rand,final long time) {
            return toSimulationSecond(time);
        }

        @Override
        public final long sampleMillisecond(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time * 2500L, 3L);
        }
    },
    GAME_TICK {
        @Override
        public final long toDay(final long time) {
            return Math.floorDiv(time, 1728000L);
        }

        @Override
        public final long toHour(final long time) {
            return Math.floorDiv(time, 72000L);
        }

        @Override
        public final long toSimulationDay(final long time) {
            return Math.floorDiv(time, 24000L);
        }

        @Override
        public final long toMinute(final long time) {
            return Math.floorDiv(time, 1200L);
        }

        @Override
        public final long toSimulationHour(final long time) {
            return Math.floorDiv(time, 1000L);
        }

        @Override
        public final long toSecond(final long time) {
            return Math.floorDiv(time, 20L);
        }

        @Override
        public final long toSimulationMinute(final long time) {
            return Math.floorDiv(time * 3L, 50L);
        }

        @Override
        public final long toGameTick(final long time) {
            return time;
        }

        @Override
        public final long toSimulationSecond(final long time) {
            return Math.floorDiv(time * 18L, 5L);
        }

        @Override
        public final long toMillisecond(final long time) {
            return time * 50L;
        }

        @Override
        public final double toFractionalDay(final long time) {
            return time / 1728000d;
        }

        @Override
        public final double toFractionalHour(final long time) {
            return time / 72000d;
        }

        @Override
        public final double toFractionalSimulationDay(final long time) {
            return time / 24000d;
        }

        @Override
        public final double toFractionalMinute(final long time) {
            return time / 1200d;
        }

        @Override
        public final double toFractionalSimulationHour(final long time) {
            return time / 1000d;
        }

        @Override
        public final double toFractionalSecond(final long time) {
            return time / 20d;
        }

        @Override
        public final double toFractionalSimulationMinute(final long time) {
            return time * 3d / 50d;
        }

        @Override
        public final double toFractionalGameTick(final long time) {
            return (double) time;
        }

        @Override
        public final double toFractionalSimulationSecond(final long time) {
            return time * 18d / 5d;
        }

        @Override
        public final double toFractionalMillisecond(final long time) {
            return time * 50d;
        }

        @Override
        public final long sampleDay(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time, 1728000L);
        }

        @Override
        public final long sampleHour(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time, 72000L);
        }

        @Override
        public final long sampleSimulationDay(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time, 24000L);
        }

        @Override
        public final long sampleMinute(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time, 1200L);
        }

        @Override
        public final long sampleSimulationHour(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time, 1000L);
        }

        @Override
        public final long sampleSecond(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time, 20L);
        }

        @Override
        public final long sampleSimulationMinute(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time * 3L, 50L);
        }

        @Override
        public final long sampleGameTick(@Nonnull final Random rand,final long time) {
            return time;
        }

        @Override
        public final long sampleSimulationSecond(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time * 18L, 5L);
        }

        @Override
        public final long sampleMillisecond(@Nonnull final Random rand,final long time) {
            return toMillisecond(time);
        }
    },
    SIMULATION_SECOND {
        @Override
        public final long toDay(final long time) {
            return Math.floorDiv(time, 6220800L);
        }

        @Override
        public final long toHour(final long time) {
            return Math.floorDiv(time, 259200L);
        }

        @Override
        public final long toSimulationDay(final long time) {
            return Math.floorDiv(time, 86400L);
        }

        @Override
        public final long toMinute(final long time) {
            return Math.floorDiv(time, 4320L);
        }

        @Override
        public final long toSimulationHour(final long time) {
            return Math.floorDiv(time, 3600L);
        }

        @Override
        public final long toSecond(final long time) {
            return Math.floorDiv(time, 72L);
        }

        @Override
        public final long toSimulationMinute(final long time) {
            return Math.floorDiv(time, 60L);
        }

        @Override
        public final long toGameTick(final long time) {
            return Math.floorDiv(time * 5L, 18L);
        }

        @Override
        public final long toSimulationSecond(final long time) {
            return time;
        }

        @Override
        public final long toMillisecond(final long time) {
            return Math.floorDiv(time * 125L, 9L);
        }

        @Override
        public final double toFractionalDay(final long time) {
            return time / 6220800d;
        }

        @Override
        public final double toFractionalHour(final long time) {
            return time / 259200d;
        }

        @Override
        public final double toFractionalSimulationDay(final long time) {
            return time / 86400d;
        }

        @Override
        public final double toFractionalMinute(final long time) {
            return time / 4320d;
        }

        @Override
        public final double toFractionalSimulationHour(final long time) {
            return time / 3600d;
        }

        @Override
        public final double toFractionalSecond(final long time) {
            return time / 72d;
        }

        @Override
        public final double toFractionalSimulationMinute(final long time) {
            return time / 60d;
        }

        @Override
        public final double toFractionalGameTick(final long time) {
            return time * 5d / 18d;
        }

        @Override
        public final double toFractionalSimulationSecond(final long time) {
            return (double) time;
        }

        @Override
        public final double toFractionalMillisecond(final long time) {
            return time * 125d / 9d;
        }

        @Override
        public final long sampleDay(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time, 6220800L);
        }

        @Override
        public final long sampleHour(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time, 259200L);
        }

        @Override
        public final long sampleSimulationDay(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time, 86400L);
        }

        @Override
        public final long sampleMinute(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time, 4320L);
        }

        @Override
        public final long sampleSimulationHour(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time, 3600L);
        }

        @Override
        public final long sampleSecond(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time, 72L);
        }

        @Override
        public final long sampleSimulationMinute(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time, 60L);
        }

        @Override
        public final long sampleGameTick(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time * 5L, 18L);
        }

        @Override
        public final long sampleSimulationSecond(@Nonnull final Random rand,final long time) {
            return time;
        }

        @Override
        public final long sampleMillisecond(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time * 125L, 9L);
        }
    },
    MILLISECOND {
        @Override
        public final long toDay(final long time) {
            return Math.floorDiv(time, 86400000L);
        }

        @Override
        public final long toHour(final long time) {
            return Math.floorDiv(time, 3600000L);
        }

        @Override
        public final long toSimulationDay(final long time) {
            return Math.floorDiv(time, 1200000L);
        }

        @Override
        public final long toMinute(final long time) {
            return Math.floorDiv(time, 60000L);
        }

        @Override
        public final long toSimulationHour(final long time) {
            return Math.floorDiv(time, 50000L);
        }

        @Override
        public final long toSecond(final long time) {
            return Math.floorDiv(time, 1000L);
        }

        @Override
        public final long toSimulationMinute(final long time) {
            return Math.floorDiv(time * 3L, 2500L);
        }

        @Override
        public final long toGameTick(final long time) {
            return Math.floorDiv(time, 50L);
        }

        @Override
        public final long toSimulationSecond(final long time) {
            return Math.floorDiv(time * 9L, 125L);
        }

        @Override
        public final long toMillisecond(final long time) {
            return time;
        }

        @Override
        public final double toFractionalDay(final long time) {
            return time / 86400000d;
        }

        @Override
        public final double toFractionalHour(final long time) {
            return time / 3600000d;
        }

        @Override
        public final double toFractionalSimulationDay(final long time) {
            return time / 1200000d;
        }

        @Override
        public final double toFractionalMinute(final long time) {
            return time / 60000d;
        }

        @Override
        public final double toFractionalSimulationHour(final long time) {
            return time / 50000d;
        }

        @Override
        public final double toFractionalSecond(final long time) {
            return time / 1000d;
        }

        @Override
        public final double toFractionalSimulationMinute(final long time) {
            return time * 3d / 2500d;
        }

        @Override
        public final double toFractionalGameTick(final long time) {
            return time / 50d;
        }

        @Override
        public final double toFractionalSimulationSecond(final long time) {
            return time * 9d / 125d;
        }

        @Override
        public final double toFractionalMillisecond(final long time) {
            return (double) time;
        }

        @Override
        public final long sampleDay(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time, 86400000L);
        }

        @Override
        public final long sampleHour(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time, 3600000L);
        }

        @Override
        public final long sampleSimulationDay(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time, 1200000L);
        }

        @Override
        public final long sampleMinute(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time, 60000L);
        }

        @Override
        public final long sampleSimulationHour(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time, 50000L);
        }

        @Override
        public final long sampleSecond(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time, 1000L);
        }

        @Override
        public final long sampleSimulationMinute(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time * 3L, 2500L);
        }

        @Override
        public final long sampleGameTick(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time, 50L);
        }

        @Override
        public final long sampleSimulationSecond(@Nonnull final Random rand,final long time) {
            return LaminariferMathUtil.sample(rand, time * 9L, 125L);
        }

        @Override
        public final long sampleMillisecond(@Nonnull final Random rand,final long time) {
            return time;
        }
    };

    public abstract long toDay(final long time);

    public abstract long toHour(final long time);

    public abstract long toSimulationDay(final long time);

    public abstract long toMinute(final long time);

    public abstract long toSimulationHour(final long time);

    public abstract long toSecond(final long time);

    public abstract long toSimulationMinute(final long time);

    public abstract long toGameTick(final long time);

    public abstract long toSimulationSecond(final long time);

    public abstract long toMillisecond(final long time);

    public abstract double toFractionalDay(final long time);

    public abstract double toFractionalHour(final long time);

    public abstract double toFractionalSimulationDay(final long time);

    public abstract double toFractionalMinute(final long time);

    public abstract double toFractionalSimulationHour(final long time);

    public abstract double toFractionalSecond(final long time);

    public abstract double toFractionalSimulationMinute(final long time);

    public abstract double toFractionalGameTick(final long time);

    public abstract double toFractionalSimulationSecond(final long time);

    public abstract double toFractionalMillisecond(final long time);

    public abstract long sampleDay(final @Nonnull Random rand, final long time);

    public abstract long sampleHour(final @Nonnull Random rand, final long time);

    public abstract long sampleSimulationDay(final @Nonnull Random rand, final long time);

    public abstract long sampleMinute(final @Nonnull Random rand, final long time);

    public abstract long sampleSimulationHour(final @Nonnull Random rand, final long time);

    public abstract long sampleSecond(final @Nonnull Random rand, final long time);

    public abstract long sampleSimulationMinute(final @Nonnull Random rand, final long time);

    public abstract long sampleGameTick(final @Nonnull Random rand, final long time);

    public abstract long sampleSimulationSecond(final @Nonnull Random rand, final long time);

    public abstract long sampleMillisecond(final @Nonnull Random rand, final long time);

    public final int toDayAsInt(final long time){
        return (int) toDay(time);
    }

    public final int toHourAsInt(final long time){
        return (int) toHour(time);
    }

    public final int toSimulationDayAsInt(final long time){
        return (int) toSimulationDay(time);
    }

    public final int toMinuteAsInt(final long time){
        return (int) toMinute(time);
    }

    public final int toSimulationHourAsInt(final long time){
        return (int) toSimulationHour(time);
    }

    public final int toSecondAsInt(final long time){
        return (int) toSecond(time);
    }

    public final int toSimulationMinuteAsInt(final long time){
        return (int) toSimulationMinute(time);
    }

    public final int toGameTickAsInt(final long time){
        return (int) toGameTick(time);
    }

    public final int toSimulationSecondAsInt(final long time){
        return (int) toSimulationSecond(time);
    }

    public final int toMillisecondAsInt(final long time){
        return (int) toMillisecond(time);
    }

    public final float toFractionalDayAsFloat(final long time){
        return (float) toFractionalDay(time);
    }

    public final float toFractionalHourAsFloat(final long time){
        return (float) toFractionalHour(time);
    }

    public final float toFractionalSimulationDayAsFloat(final long time){
        return (float) toFractionalSimulationDay(time);
    }

    public final float toFractionalMinuteAsFloat(final long time){
        return (float) toFractionalMinute(time);
    }

    public final float toFractionalSimulationHourAsFloat(final long time){
        return (float) toFractionalSimulationHour(time);
    }

    public final float toFractionalSecondAsFloat(final long time){
        return (float) toFractionalSecond(time);
    }

    public final float toFractionalSimulationMinuteAsFloat(final long time){
        return (float) toFractionalSimulationMinute(time);
    }

    public final float toFractionalGameTickAsFloat(final long time){
        return (float) toFractionalGameTick(time);
    }

    public final float toFractionalSimulationSecondAsFloat(final long time){
        return (float) toFractionalSimulationSecond(time);
    }

    public final float toFractionalMillisecondAsFloat(final long time){
        return (float) toFractionalMillisecond(time);
    }

    public final int sampleDayAsInt(final @Nonnull Random rand, final long time){
        return (int) sampleDay(rand, time);
    }

    public final int sampleHourAsInt(final @Nonnull Random rand, final long time){
        return (int) sampleHour(rand, time);
    }

    public final int sampleSimulationDayAsInt(final @Nonnull Random rand, final long time){
        return (int) sampleSimulationDay(rand, time);
    }

    public final int sampleMinuteAsInt(final @Nonnull Random rand, final long time){
        return (int) sampleMinute(rand, time);
    }

    public final int sampleSimulationHourAsInt(final @Nonnull Random rand, final long time){
        return (int) sampleSimulationHour(rand, time);
    }

    public final int sampleSecondAsInt(final @Nonnull Random rand, final long time){
        return (int) sampleSecond(rand, time);
    }

    public final int sampleSimulationMinuteAsInt(final @Nonnull Random rand, final long time){
        return (int) sampleSimulationMinute(rand, time);
    }

    public final int sampleGameTickAsInt(final @Nonnull Random rand, final long time){
        return (int) sampleGameTick(rand, time);
    }

    public final int sampleSimulationSecondAsInt(final @Nonnull Random rand, final long time){
        return (int) sampleSimulationSecond(rand, time);
    }

    public final int sampleMillisecondAsInt(final @Nonnull Random rand, final long time){
        return (int) sampleMillisecond(rand, time);
    }

}
