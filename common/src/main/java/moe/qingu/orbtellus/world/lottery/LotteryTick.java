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
import moe.qingu.orbtellus.api.world.lottery.ILotteryTickable;
import moe.qingu.orbtellus.handler.CapabilityHandler;
import moe.qingu.orbtellus.laminarifer.util.math.vec.MBlockPos;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.SplittableRandom;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.IntConsumer;
import java.util.stream.IntStream;

import static moe.qingu.orbtellus.world.lottery.LotteryData.*;

/**
 * 抽签刻（Lottery Tick）
 */
public final class LotteryTick implements ICapabilityProvider {
    public static final ResourceLocation ID = new ResourceLocation(OrbTellusAPI.REQUIRE, "lottery_tick");
    public final ReentrantLock tickingLock = new ReentrantLock();
    final @Nonnull LongArrayList data = new LongArrayList();
    final @Nonnull Reference2IntOpenHashMap<Chunk> chunk2data = new Reference2IntOpenHashMap<>();
    final @Nonnull ReferenceArrayList<Chunk> data2chunk = new ReferenceArrayList<>();
    final @Nonnull World world;
    final @Nonnull SplittableRandom rand = new SplittableRandom();
    final @Nonnull MBlockPos mPos = new MBlockPos();
    final @Nonnull LotteryProcessTask processing = new LotteryProcessTask();

    volatile int cot = 0;
    int processedCot = 0;

    public LotteryTick(final @Nonnull World world) {
        this.world = world;
        this.chunk2data.defaultReturnValue(-1);
    }

    @Nonnull
    public World getWorld() {
        return world;
    }

    public boolean tryProcessNext(){
        tickingLock.lock();
        try {
            if(processedCot >= cot) return false;
            //先计算，计算肯定不会出问题，保证这不会被中断
            final long[] d = data.elements();
            for(int j=0;j<16;j++){
                final int offset = processedCot * LONG_PER_CHUNK + j * LONG_PER_SECTION;
                d[offset + 5] = lottery(d, offset);
            }
            final int chunkFlagOffset = (processedCot+1)*LONG_PER_CHUNK-1;
            d[chunkFlagOffset] = 0L;
            processedCot++; //因为持有锁，这里是没有问题的

            //然后再校验，这样即使校验中断，剩余的中间状态也是可用的
            final ExtendedBlockStorage[] storages =  data2chunk.get(processedCot).getBlockStorageArray();
            int nonTicks = 0;
            for(int j=0;j<16;j++){
                final int offset = processedCot * LONG_PER_CHUNK + j * LONG_PER_SECTION;
                final ExtendedBlockStorage storage = storages[j];
                if(storage == Chunk.NULL_BLOCK_STORAGE){
                    d[offset + 5] = 0x7_000_000_000L;
                    nonTicks++;
                    continue;
                }
                long res = d[offset+5];
                int nonTickBlocks = 0;
                for(int k=0;k<3;k++){
                    final int loc = (int) (res >>> (k*12)) & 0xFFF;
                    if(!(storage.get(loc & 0xF, (loc >>> 8) & 0xF, (loc >>> 4) & 0xF).getBlock() instanceof ILotteryTickable)){
                        nonTickBlocks++;
                        res |= (1L << (36+k));
                    }
                }
                d[offset + 5] = res;
                if(nonTickBlocks >= 3) nonTicks++;
            }
            if(nonTicks >= 16) d[chunkFlagOffset] |= 1;
        }finally {
            tickingLock.unlock();
        }
        return true;
    }

    public void tick(){
        final long[] d = data.elements();
        processing.d = d;
        tickingLock.lock();
        try {
            final int diff = cot - processedCot;
            if(diff > 75) IntStream.range(processedCot, cot).parallel().forEach(processing); //这里会有一点内存开销，但是很值，1.25KB/tick，理论上可以多写一些代码降低内存，但之后再考虑
            else if(diff > 0) for(int i=processedCot;i<cot;i++) processing.accept(i);

            int i = cot;
            while (--i >= 0){
                final long chunkFlag = d[(i+1)*LONG_PER_CHUNK-1];
                if((chunkFlag & 0b1) == 0b1) continue; //没有任何需要tick的方块
                final Chunk chunk = data2chunk.get(i);
                final int baseX = chunk.x << 4;
                final int baseZ = chunk.z << 4;
                final ExtendedBlockStorage[] storages = chunk.getBlockStorageArray();
                for(int j=0;j<16;j++){
                    final ExtendedBlockStorage storage = storages[j];
                    if(storage == Chunk.NULL_BLOCK_STORAGE) continue;
                    final int offset = i*LONG_PER_CHUNK+j*LONG_PER_SECTION;
                    final int baseY = j << 4;
                    final long res = d[offset+5];
                    for(int k=0;k<3;k++){
                        if(((res >>> (36+k)) & 0b1) > 0) continue; //不能tick
                        final int loc = (int) (res >>> (k*12)) & 0xFFF;
                        final int x = loc & 0xF;
                        final int z = (loc >>> 4) & 0xF;
                        final int y = (loc >>> 8) & 0xF;
                        run(storage.get(x, y, z), baseX + x, baseY + y, baseZ + z);
                    }
                }
            }
        }finally {
            processedCot = 0;
            tickingLock.unlock();
        }
    }

    private void run(final @Nonnull IBlockState state, final int x,final int y, final int z){
        final Block block = state.getBlock();
        if(block instanceof ILotteryTickable) ((ILotteryTickable) block).lotteryTick(world, mPos.setPos(x, y, z), state, world.rand);
    }

    private static long lottery(final @Nonnull long[] d, final int offset){
        int $抽签次数 = (int) (d[offset+4] >>> 52);
        long res = 0L;
        for(int i=0;i<3;i++){
            res |= (long) forward(d, offset, $抽签次数) << (i*12);
            if( ++$抽签次数 >= 4096){
                rotate(d, offset);
                $抽签次数 = 0;
            }
        }
        d[offset+4] = (d[offset+4] & MASK_KEY) | ((long) $抽签次数 << 52);
        return res;
    }

    private static int forward(final @Nonnull long[] d, final int offset, int $抽签次数) {
        for (int $混淆层数 = 0; $混淆层数 < 9; $混淆层数++) { //密钥交替密码的思路，只不过这里每次迭代都是3次不同的变换
            final int $层密钥起始位 = $混淆层数 * 34; //每一层的密钥长34位
            final int $异或参数 = readBits(d, offset, $层密钥起始位, 11);
            final int $异或后乘数 = (readBits(d, offset, $层密钥起始位 + 11, 11) << 1) + 1;
            final int $加数 = readBits(d, offset, $层密钥起始位 + 22, 12);
            $抽签次数 = LotteryData._随机打乱表_[(($抽签次数 ^ $异或参数) * $异或后乘数 + $加数) & 0xFFF];
        }
        // 在最后，不直接用查表值，而是再异或一下
        // 异或要用12位，高10位从开头借
        return $抽签次数 ^ (readBits(d, offset, 306, 2) | readBits(d, offset, 0, 10) << 2);
    }

    private static void rotate(final @Nonnull long[] d,final int offset){
        //基于SplitMix64随机数生成新密钥
        for (int i = 0; i < 5; i++) d[offset+i] = mix64(d[offset+i] + GOLD * ((i << 1) + 1));
        d[offset+4] &= MASK_KEY;
    }

    private static int readBits(final @Nonnull long[] d, final int offset, final int $起始位, final int $长度) {
        final int $开始的下标 = offset + ($起始位 >>> 6);
        final int $开始位 = $起始位 & 63;
        long res = d[$开始的下标] >>> $开始位;
        if ($开始位 + $长度 > 64) res |= (d[$开始的下标 + 1] << (64 - $开始位));
        return (int) (res & ((1L << $长度) - 1));
    }

    //
    // Allocation
    //

    public int allocate(final @Nonnull Chunk chunk){
        tickingLock.lock();
        try {
            final int base = cot *LONG_PER_CHUNK;
            data.size(base+LONG_PER_CHUNK);
            chunk2data.put(chunk, cot);
            data2chunk.size(cot +1);
            data2chunk.set(cot, chunk);
            final long[] d = data.elements();
            for(int i=0;i<16;i++){
                final int baseI = base+i*LONG_PER_SECTION;
                for (int j = 0; j < 5; j++) d[baseI + j] = rand.nextLong(); //0-3 本轮密钥 前256位 4 低52位本轮密钥剩余的52位，高12位为抽签次数
                d[baseI + 5] = 0L;
            }
            d[(cot+1)*LONG_PER_CHUNK -1] = 0L;
            return cot++;
        }finally {
            tickingLock.unlock();
        }
    }

    public int release(final @Nonnull Chunk chunk){
        tickingLock.lock();
        try {
            final int id = chunk2data.removeInt(chunk);
            if(id<0) return -1;
            final int endID = cot -1;
            if(endID == id){
                cot--;
                if(processedCot > cot) processedCot = cot;
                data2chunk.set(id, null);
                return id;
            }
            final int base = id*LONG_PER_CHUNK;
            final int baseMax = endID*LONG_PER_CHUNK;
            final long[] d = data.elements();
            System.arraycopy(d, baseMax, d, base, LONG_PER_CHUNK);
            final @Nonnull Chunk maxChunk = data2chunk.get(endID);
            data2chunk.set(id, maxChunk);
            data2chunk.set(endID, null);
            chunk2data.put(maxChunk, id);
            cot--;
            if(id < processedCot && endID >= processedCot){ //endID没算过
                processing.d = d;
                processing.accept(id); //保留Daemon的工作，区块卸载是个大事，多一个小抽签刻推进没啥大不了
            }else if(processedCot > cot) processedCot = cot;// cot == endID
            return id;
        }finally {
            tickingLock.unlock();
        }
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

    //
    // IntConsumer Pack
    //
    private static final class LotteryProcessTask implements IntConsumer{

        private long[] d;

        @Override
        public void accept(final int i) {
            for(int j=0;j<16;j++){
                final int offset = i * LONG_PER_CHUNK + j * LONG_PER_SECTION;
                d[offset + 5] = lottery(d, offset);
            }
            d[(i+1)*LONG_PER_CHUNK-1] = 0L;
        }
    }
}
