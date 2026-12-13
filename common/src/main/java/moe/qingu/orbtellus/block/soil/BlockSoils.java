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

package moe.qingu.orbtellus.block.soil;

import moe.qingu.orbtellus.api.atmosphere.AtmosphereSystemManager;
import moe.qingu.orbtellus.api.atmosphere.accessor.IAtmosphereAccessor;
import moe.qingu.orbtellus.api.fluid.StateOfMatter;
import moe.qingu.orbtellus.laminarifer.fluid.unit.MillibucketUnit;
import moe.qingu.orbtellus.api.fluidphysics.FluidPhysicsDesign;
import moe.qingu.orbtellus.laminarifer.ILaminarifer;
import moe.qingu.orbtellus.laminarifer.ImpetusPulse;
import moe.qingu.orbtellus.laminarifer.Laminarifers;
import moe.qingu.orbtellus.laminarifer.fluid.unit.QBUnit;
import moe.qingu.orbtellus.laminarifer.flow.source.FlowSources;
import moe.qingu.orbtellus.laminarifer.request.ExtractLaminariferRequest;
import moe.qingu.orbtellus.api.soil.IBlockSoil;
import moe.qingu.orbtellus.api.util.AtmosphereUtil;
import moe.qingu.orbtellus.api.util.annotation.MultiThread;
import moe.qingu.orbtellus.api.util.annotation.ThreadOnly;
import moe.qingu.orbtellus.api.util.annotation.ThreadType;
import moe.qingu.orbtellus.laminarifer.util.math.LaminariferMathUtil;
import moe.qingu.orbtellus.laminarifer.util.math.vec.MBlockPos;
import moe.qingu.orbtellus.laminarifer.util.modifier.BlockFlagModifiers;
import moe.qingu.orbtellus.geography.fluidphysics.vanilla.VanillaFlowingVanilla;
import moe.qingu.orbtellus.api.soil.Soil;
import moe.qingu.orbtellus.util.BaseUtil;
import moe.qingu.orbtellus.util.ChunkUtil;
import moe.qingu.orbtellus.util.WaterUtil;
import moe.qingu.orbtellus.util.fluid.FluidOperationUtil;
import moe.qingu.orbtellus.laminarifer.request.FillLaminariferRequest;
import net.minecraft.block.Block;
import net.minecraft.block.BlockCauldron;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.PotionTypes;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionUtils;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.fluids.FluidRegistry;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Random;

import static moe.qingu.orbtellus.api.fluidphysics.FluidPhysicsMode.getCurrentMode;

/**
 * @author QGMoe
 */
public final class BlockSoils {
    @ThreadOnly(ThreadType.MINECRAFT_SERVER) private static final MBlockPos mutablePos = new MBlockPos();
    @ThreadOnly(ThreadType.MINECRAFT_SERVER) private static final FillLaminariferRequest fillRequest = new FillLaminariferRequest();
    @ThreadOnly(ThreadType.MINECRAFT_SERVER) private static final ExtractLaminariferRequest extractRequest = new ExtractLaminariferRequest();

    private BlockSoils(){}

    @Nonnull
    private static FillLaminariferRequest getFillRequest(){
        if(fillRequest.isUsing()) return new FillLaminariferRequest(); //一般情况下不应该using的
        else return fillRequest;
    }

    @Nonnull
    private static ExtractLaminariferRequest getExtractRequest(){
        if(extractRequest.isUsing()) return new ExtractLaminariferRequest(); //一般情况下不应该using的
        else return extractRequest;
    }

    private static abstract class 壤中流情况 {

        private static final 壤中流情况[] _所有情况_ = new 壤中流情况[]{
                new 壤中流情况() {
                    @Override
                    protected boolean 满足条件(@Nonnull final EnumFacing facing, @Nonnull final IBlockState $土壤面对方块状态) {
                        return $土壤面对方块状态.getMaterial() == Material.AIR;
                    }

                    @Override
                    protected int 进行流动(@Nonnull final World world,
                                           @Nonnull final EnumFacing facing,
                                           @Nonnull final BlockPos $土壤面对位置,
                                           @Nonnull final IBlockState $土壤面对方块状态,
                                           @Nonnull final Soil $土壤,
                                           final long pulse,
                                           final long amount) {
                        if(amount>=0L) return 0;
                        final int layer = QBUnit.sampleQuantaAsInt(world.rand, amount);
                        if(layer >= 0) return 0;
                        if(getCurrentMode().design == FluidPhysicsDesign.FINITE)
                            world.setBlockState($土壤面对位置, Blocks.FLOWING_WATER.getDefaultState().withProperty(BlockLiquid.LEVEL, 8+layer), Constants.BlockFlags.DEFAULT);
                        return layer;
                    }
                },
                new 壤中流情况() {
                    @Override
                    protected boolean 满足条件(@Nonnull final EnumFacing facing, @Nonnull final IBlockState $土壤面对方块状态) {
                        return Laminarifers.isLaminarifer($土壤面对方块状态);
                    }

                    @Override
                    protected int 进行流动(@Nonnull final World world,
                                           @Nonnull final EnumFacing facing,
                                           @Nonnull final BlockPos $土壤面对位置,
                                           @Nonnull final IBlockState $土壤面对方块状态,
                                           @Nonnull final Soil $土壤,
                                           final long pulse,
                                           final long amount) {
                        if(amount > 0L){
                            try (final ExtractLaminariferRequest request = getExtractRequest().open()){
                                return (int) request.target((ILaminarifer) $土壤面对方块状态.getBlock())
                                        .to(world,$土壤面对位置,$土壤面对方块状态).side(facing.getOpposite())
                                        .specific(FluidRegistry.WATER)
                                        .amount(amount)
                                        .pulse(pulse)
                                        .drainer($土壤)
                                        .extractAs(true,QBUnit.QUANTA_VOLUME);
                            }
                        }else if(amount < 0L){
                            try (final FillLaminariferRequest request = getFillRequest().open()){
                                return (int) -request.target((ILaminarifer) $土壤面对方块状态.getBlock())
                                        .to(world,$土壤面对位置,$土壤面对方块状态).side(facing.getOpposite())
                                        .specific(FluidRegistry.WATER)
                                        .amount(-amount)
                                        .pulse(pulse)
                                        .source($土壤)
                                        .fillAs(true, QBUnit.QUANTA_VOLUME);

                            }
                        }else return 0;
                    }
                },
                new 壤中流情况() {
                    @Override
                    protected boolean 满足条件(@Nonnull final EnumFacing facing,@Nonnull final IBlockState $土壤面对方块状态) {
                        return !VanillaFlowingVanilla.isBlocked($土壤面对方块状态);
                    }

                    @Override
                    protected int 进行流动(@Nonnull final World world,
                                           @Nonnull final EnumFacing facing,
                                           @Nonnull final BlockPos $土壤面对位置,
                                           @Nonnull final IBlockState $土壤面对方块状态,
                                           @Nonnull final Soil $土壤,
                                           final long pulse,
                                           final long amount) {
                        if(amount >= 0L) return 0;
                        final int actual = QBUnit.sampleQuantaAsInt(world.rand, amount);
                        if(actual < 0 && getCurrentMode().design == FluidPhysicsDesign.FINITE) {
                            FluidOperationUtil.triggerDestroyBlockEffectByFluid(world, $土壤面对位置, $土壤面对方块状态,FluidRegistry.WATER);
                            world.setBlockState($土壤面对位置, Blocks.FLOWING_WATER.getDefaultState().withProperty(BlockLiquid.LEVEL,8 + actual), Constants.BlockFlags.DEFAULT);
                        }
                        return actual;
                    }
                },
        };

        public final int 尝试流动(@Nonnull final World world,
                                  @Nonnull final EnumFacing facing,
                                  @Nonnull final BlockPos $土壤面对位置,
                                  @Nonnull final IBlockState $土壤面对方块状态,
                                  @Nonnull final Soil $土壤,
                                  final long pulse,
                                  final long amount){
            if(满足条件(facing,$土壤面对方块状态)) return 进行流动(world, facing, $土壤面对位置, $土壤面对方块状态, $土壤, pulse, amount);
            return 114514;
        }

        protected abstract boolean 满足条件(final @Nonnull EnumFacing facing,final @Nonnull IBlockState $土壤面对方块状态);

        protected abstract int 进行流动(@Nonnull final World world,
                                        @Nonnull final EnumFacing facing,
                                        @Nonnull final BlockPos $土壤面对位置,
                                        @Nonnull final IBlockState $土壤面对方块状态,
                                        @Nonnull final Soil $土壤,
                                        final long pulse,
                                        final long amount);
    }

    static int 壤中流(final @Nonnull Soil soil,final int humidity,final @Nonnull World world, final @Nonnull BlockPos pos){
        final EnumFacing facing = EnumFacing.VALUES[world.rand.nextInt(6)];
        final long para = soil.土壤交互参数函数(humidity, facing);
        if(para == 0L) return 0;
        mutablePos.setPos(pos).offsetM(facing);
        final IBlockState facingState = world.getBlockState(mutablePos);

        final float pressure = Float.intBitsToFloat((int)(para>>>32));
        final int amount = (int)(para & 0xFFFF_FFFFL);
        final long pulse = ImpetusPulse.of(pressure, (float) Soil._抽签刻期望间隔_); //每次只尝试一个方向，所以乘6

        for(final @Nonnull 壤中流情况 $情况: 壤中流情况._所有情况_) {
            final int res;
            if ((res = $情况.尝试流动(world, facing, mutablePos, facingState, soil, pulse, amount)) == 114514) continue;
            return res;
        }
        return 0;
    }

    static int 蒸发(final int humidity,
                    final @Nonnull World world,
                    final @Nonnull BlockPos pos,
                    final @Nonnull Random random){
        final @Nonnull BlockPos up = pos.up();
        if(!world.isAirBlock(up)) return 0;
        if(humidity == 0) return 0;
        try(@Nullable final IAtmosphereAccessor accessor = AtmosphereSystemManager.getAtmosphereAccessor(world,pos,true)) {
            if (accessor == null) return 0;
            final int light = ChunkUtil.getNeighborsLightFor(world, EnumSkyBlock.SKY,pos);
            accessor.setSkyLight(light);

            if(!accessor.getAtmosphereInfo().canWaterEvaporate()) return 0;
            if(!accessor.canAccessAtmosphere()) return 0;

            double basePossibility = WaterUtil.getWaterEvaporatePossibility(accessor);
            basePossibility /= (8-humidity)*2;
            if(!BaseUtil.getRandomResult(random,basePossibility)) return 0;

            accessor.drainHeatFromUnderlying(AtmosphereUtil.Constants.WATER_EVAPORATE_LATENT_HEAT_PER_QUANTA);
            accessor.fillFluidToAtmosphere(FluidRegistry.WATER, MillibucketUnit.QUANTA_VOLUME_INT, StateOfMatter.GAS,accessor.getTemperature(true),true);
            return -1;
        }
    }

    static void onSoilTick(final @Nonnull IBlockSoil $土壤,
                           final @Nonnull World worldIn,
                           final @Nonnull BlockPos pos,
                           final @Nonnull IBlockState state,
                           final @Nonnull Random random){
        if(worldIn.isRemote) return;
        if(!worldIn.isAreaLoaded(pos, 2)) return;
        final int humidity = (int) $土壤.getLayers(worldIn,pos,state,FluidRegistry.WATER,null);
        int newHumidity = humidity;
        newHumidity += 壤中流($土壤.getSoil(state), humidity, worldIn, pos);
        if(humidity == newHumidity){
            if(humidity == 0) return;
            newHumidity += 蒸发(humidity,worldIn, pos, random);
        }
        if(humidity == newHumidity) return;
        $土壤.setLayer(worldIn,pos,state,FluidRegistry.WATER,null,newHumidity,BlockFlagModifiers.KEEP);
    }

    /**
     * 当玩家右键土壤添加水分的操作
     * @see BlockCauldron#onBlockActivated(World, BlockPos, IBlockState, EntityPlayer, EnumHand, EnumFacing, float, float, float)
     */
    @MultiThread({ThreadType.MINECRAFT_CLIENT,ThreadType.MINECRAFT_SERVER})
    static boolean onPlayerUseBottle(final @Nonnull IBlockSoil $土壤,
                                     final @Nonnull World worldIn,
                                     final @Nonnull BlockPos pos,
                                     final @Nonnull IBlockState state,
                                     final @Nonnull EntityPlayer playerIn,
                                     final @Nonnull EnumHand hand,
                                     final @Nonnull EnumFacing facing,
                                     final float hitX,
                                     final float hitY,
                                     final float hitZ){
        final ItemStack stack = playerIn.getHeldItem(hand);
        if(stack.isEmpty()) return false;
        final int moisture = (int) $土壤.getLayers(state,FluidRegistry.WATER,null);
        final Item item = stack.getItem();
        if(moisture >=4) return false;
        if (item == Items.POTIONITEM && PotionUtils.getPotionFromItem(stack) == PotionTypes.WATER) {
            worldIn.playSound(null, pos, SoundEvents.ITEM_BOTTLE_EMPTY, SoundCategory.BLOCKS, 1.0F, 1.0F);
            if(!worldIn.isRemote){
                final float pressure = (float) (playerIn.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue()
                        * Soil._重力压强_);
                final long left = QBUnit.BOTTLE_VOLUME -
                        Laminarifers.addAmountInQB($土壤,worldIn,pos,state,
                                FluidRegistry.WATER,null,QBUnit.BOTTLE_VOLUME,true,
                                ImpetusPulse.of(pressure, 5f), FlowSources.PLAYER, //为了游戏性，5 kgt是一个不错的选择
                                BlockFlagModifiers.KEEP);

                if(left > 0 && LaminariferMathUtil.sample(worldIn.rand, left, QBUnit.BOTTLE_VOLUME) != 0L) return true;

                if (!playerIn.capabilities.isCreativeMode) {
                    stack.shrink(1);
                    if(stack.isEmpty()){
                        ItemStack bottleStack = new ItemStack(Items.GLASS_BOTTLE);
                        playerIn.setHeldItem(hand, bottleStack);
                    }

                    if (playerIn instanceof EntityPlayerMP) {
                        ((EntityPlayerMP)playerIn).sendContainerToPlayer(playerIn.inventoryContainer);
                    }
                }
            }

            return true;
        }
        return false;
    }

    /**
     * 土壤在破坏时掉水的能力
     */
    static void dropWaterWhenBroken(final @Nonnull IBlockSoil $土壤,
                                    final @Nonnull World world,
                                    final @Nonnull BlockPos pos,
                                    final @Nonnull IBlockState state){
        final int humidity = (int) $土壤.getLayers(state,FluidRegistry.WATER,null);
        if(humidity == 0) return;
        switch (getCurrentMode().design){
            case FINITE:{
                world.setBlockState(pos, Blocks.FLOWING_WATER.getDefaultState().withProperty(BlockLiquid.LEVEL,8-humidity), Constants.BlockFlags.DEFAULT);
                break;
            }
            case CLASSIC: world.spawnParticle(EnumParticleTypes.BLOCK_CRACK,
                    pos.getX()+0.5, pos.getY()+0.5, pos.getZ()+0.5,
                    0, 0, 0, Block.getStateId(Blocks.WATER.getDefaultState()));
            default: break;
        }
    }
}
