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

package moe.qingu.orbtellus.world.lottery;

import java.util.Random;

final class LotteryData {
    static final long GOLD = 0x9E3779B97F4A7C15L;
    static final char[] _随机打乱表_ = new char[4096];
    static final long MASK_CURRENT_KEY = (1L << 52) - 1;

    static {
        final Random rand = new Random(114514);
        for(char i=0;i<4096;i++) _随机打乱表_[i] = i;
        for(int i=4095;i>=0;i--){
            final char A = _随机打乱表_[i];
            final int j = rand.nextInt(i+1);
            _随机打乱表_[i] = _随机打乱表_[j];
            _随机打乱表_[j] = A;
        }
    }

    /**
     * @see java.util.SplittableRandom#mix64(long)
     */
    @SuppressWarnings("JavadocReference")
    static long mix64(long x) {
        x = (x ^ (x >>> 30)) * 0xbf58476d1ce4e5b9L;
        x = (x ^ (x >>> 27)) * 0x94d049bb133111ebL;
        return x ^ (x >>> 31);
    }

    static long mix52(long x) { //mix64的52位版本
        x = ((x ^ (x >>> 26)) * 0xBF58476D1CE4DL) & MASK_CURRENT_KEY; //ai临时弄出来的参数，也许需要进一步搜索看看更优的参数
        x = ((x ^ (x >>> 23)) * 0x94D049BB13311L) & MASK_CURRENT_KEY;
        return x ^ (x >>> 27);
    }
}
