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

import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import moe.qingu.orbtellus.api.OrbTellusAPI;
import moe.qingu.orbtellus.handler.CapabilityHandler;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.SplittableRandom;

public final class LotteryTick implements ICapabilityProvider {
    public static final ResourceLocation ID = new ResourceLocation(OrbTellusAPI.REQUIRE, "lottery_tick");
    static final long MASK_CURRENT_KEY = (1L << 52) - 1;
    final @Nonnull LongArrayList data = new LongArrayList();
    final @Nonnull Reference2IntOpenHashMap<Chunk> chunk2data = new Reference2IntOpenHashMap<>();
    final @Nonnull ReferenceArrayList<Chunk> data2chunk = new ReferenceArrayList<>();
    final @Nonnull World world;
    final @Nonnull SplittableRandom rand = new SplittableRandom();

    int maxID = 0;

    public LotteryTick(final @Nonnull World world) {
        this.world = world;
        this.chunk2data.defaultReturnValue(-1);
    }

    @Nonnull
    public World getWorld() {
        return world;
    }

    public void tick(){

    }

    //
    // Allocation
    //

    public int allocate(final @Nonnull Chunk chunk){
        final int base = maxID*160;
        data.size(base+160);
        chunk2data.put(chunk,maxID);
        data2chunk.size(maxID+1);
        data2chunk.set(maxID, chunk);
        final long[] d = data.elements();
        for(int i=0;i<16;i++){
            final int baseI = base+i;
            for (int j = 0; j < 9; j++) d[baseI + j] = rand.nextLong(); //0-4 上一轮密钥 308位，5-8 本轮密钥 前256位
            d[baseI + 9] = (rand.nextLong() & MASK_CURRENT_KEY) | ((long) rand.nextInt(4096) << 52); // 低52位本轮密钥剩余的52位，高12位为抽签次数
        }
        return maxID++;
    }

    public int release(final @Nonnull Chunk chunk){
        final int id = chunk2data.removeInt(chunk);
        if(id<0) return -1;
        final int endID = maxID-1;
        if(endID == id){
            maxID --;
            data2chunk.set(id, null);
            return id;
        }
        final int base = id*160;
        final int baseMax = endID*160;
        final long[] d = data.elements();
        System.arraycopy(d, baseMax, d, base, 160);
        final @Nonnull Chunk maxChunk = data2chunk.get(endID);
        data2chunk.set(id, maxChunk);
        data2chunk.set(endID, null);
        chunk2data.put(maxChunk, id);
        maxID--;
        return id;
    }

    //
    // ICapabilityProvider
    //

    @Override
    public boolean hasCapability(@Nonnull final Capability<?> capability, @Nullable final EnumFacing facing) {
        return capability == CapabilityHandler.LOTTERY_TICK;
    }

    @Nullable
    @Override
    public <T> T getCapability(@Nonnull final Capability<T> capability, @Nullable final EnumFacing facing) {
        return capability == CapabilityHandler.LOTTERY_TICK? CapabilityHandler.LOTTERY_TICK.cast(this): null;
    }
}
