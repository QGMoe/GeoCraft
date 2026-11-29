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

package moe.qingu.orbtellus.block.snow;

import com.google.common.collect.ImmutableMap;
import moe.qingu.orbtellus.api.OTCFluids;
import moe.qingu.orbtellus.laminarifer.fluid.unit.MillibucketUnit;
import moe.qingu.orbtellus.laminarifer.AHUnit;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.BlockSnow;
import net.minecraft.block.SoundType;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraftforge.common.property.IUnlistedProperty;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import moe.qingu.orbtellus.api.atmosphere.accessor.IAtmosphereAccessor;
import moe.qingu.orbtellus.api.fluidphysics.FluidPhysicsMode;
import moe.qingu.orbtellus.api.fluid.StateOfMatter;
import moe.qingu.orbtellus.api.property.TemperatureProperty;
import moe.qingu.orbtellus.api.util.AtmosphereUtil;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Optional;
import java.util.Random;

import static moe.qingu.orbtellus.api.block.BlockProperties.MIXTURE;
import static moe.qingu.orbtellus.configs.FluidPhysicsConfig.FLUID_PHYSICS_INFO;
import static moe.qingu.orbtellus.geography.fluidphysics.FluidPhysicsInfo.CREATE_INFO_FUNC;

/**
 * @since 0.2.0-beta.2
 * @author QiguaiAAAA
 */
public class BlockSnowExtended extends BlockSnow {
    public BlockSnowExtended(){
        this.setTickRandomly(true);
        this.setDefaultState(this.blockState.getBaseState()
                .withProperty(LAYERS,1)
                .withProperty(MIXTURE,false));
        this.setSoundType(SoundType.SNOW);
    }

    /**
     * 自定义的融化行为
     */
    @Override
    public void updateTick(final @Nonnull World worldIn,final @Nonnull BlockPos pos,final @Nonnull IBlockState state,final @Nonnull Random rand) {
        if(worldIn.isRemote) return;
        trySmelt(worldIn, pos, state, rand);
    }

    @Nonnull
    @Override
    public final IBlockState getStateFromMeta(final int meta) {
        return this.getDefaultState()
                .withProperty(LAYERS,(meta&7)+1)
                .withProperty(MIXTURE,(meta&8) != 0);
    }

    @Override
    public final int getMetaFromState(final @Nonnull IBlockState state) {
        return (state.getValue(LAYERS)-1)|(state.getValue(MIXTURE)?8:0);
    }

    @Nonnull
    @Override
    protected final BlockStateContainer createBlockState() {
        return new SnowBlockStateContainer(this,LAYERS,MIXTURE);
    }

    /**
     * 尝试融化雪
     * @param world 所在世界
     * @param pos 所在位置
     * @param state 一个雪的方块状态
     * @param random 随机数发生器
     * @return 是否变成了非雪方块
     */
    protected boolean trySmelt(final @Nonnull World world,final @Nonnull BlockPos pos,final @Nonnull IBlockState state,final @Nonnull Random random){
        final int layer = state.getValue(BlockSnow.LAYERS);
        final boolean isMixture = state.getValue(MIXTURE);
        try(@Nullable IAtmosphereAccessor accessor = AtmosphereUtil.getLightedAtmosphereAccessor(world,pos,true)){
            if (world.getLightFor(EnumSkyBlock.BLOCK, pos) > 11) {
                this.turnIntoWater(world,pos, accessor,8-layer); //用的是发光Block产生的热量,所以不扣地表温度
                return true;
            }

            if(accessor == null) return false;

            if(accessor.getSkyLight() == 0 && FLUID_PHYSICS_INFO.computeIfAbsent(world.provider.getDimension(), CREATE_INFO_FUNC).getSkyLight().checkWhenSnowLayerSmelting)
                return false;

            double temp = accessor.getTemperature();
            if(temp > TemperatureProperty.ICE_POINT){
                if(isMixture){
                    this.turnIntoWater(world,pos,accessor,8-layer);
                }else{
                    this.turnIntoMixture(world,pos,layer);
                }
                accessor.drainHeatFromUnderlying(AtmosphereUtil.Constants.WATER_MELT_LATENT_HEAT_PER_QUANTA*layer/2.0);
                return isMixture;
            }else{
                if(isMixture){
                    if(layer == 8){
                        world.setBlockState(pos, Blocks.ICE.getDefaultState());
                    }else{
                        world.setBlockState(pos, Blocks.SNOW_LAYER.getDefaultState().withProperty(LAYERS,layer).withProperty(MIXTURE,false));
                    }
                    accessor.putHeatToUnderlying(AtmosphereUtil.Constants.WATER_MELT_LATENT_HEAT_PER_QUANTA*layer/2.0);
                    return layer==8;
                }
                return false;
            }
        }
    }

    /**
     * 将指定位置的雪方块转换为混合物
     * @param worldIn 世界
     * @param pos 位置
     * @param layer 层数，应介于 1 到8
     * @throws IllegalArgumentException 如果指定的层数不在 1 到 8 之间
     */
    protected void turnIntoMixture(final @Nonnull World worldIn,final @Nonnull BlockPos pos,final int layer) {
        worldIn.setBlockState(pos, Blocks.SNOW_LAYER.getDefaultState().withProperty(LAYERS,layer).withProperty(MIXTURE,true));
    }

    /**
     * 在指定位置融化指定层数的雪方块
     * @param worldIn 所在世界
     * @param pos 位置
     * @param accessor 大气访问器，可以为空
     * @param level 融化的层数
     * @throws NullPointerException 若世界或位置参数为 null
     */
    protected void turnIntoWater(final @Nonnull World worldIn,final @Nonnull BlockPos pos,final @Nullable IAtmosphereAccessor accessor,final int level) {
        if (worldIn.provider.doesWaterVaporize()) {
            if(accessor != null && accessor.canAccessAtmosphere()){
                accessor.fillFluidToAtmosphere(FluidRegistry.WATER,(8-level)* MillibucketUnit.QUANTA_VOLUME_INT, StateOfMatter.GAS,accessor.getTemperature(true),true);
            }
            worldIn.setBlockToAir(pos);
        } else {
            if(FluidPhysicsMode.getCurrentMode() != FluidPhysicsMode.FINITE){
                worldIn.setBlockToAir(pos);
                return;
            }
            worldIn.setBlockState(pos, Blocks.WATER.getDefaultState().withProperty(BlockLiquid.LEVEL,level));
            worldIn.neighborChanged(pos, Blocks.WATER, pos);
        }
    }

    protected static final class SnowBlockStateContainer extends BlockStateContainer{

        SnowBlockStateContainer(final @Nonnull Block blockIn,
                                final @Nonnull IProperty<?>... properties) {
            super(blockIn, properties);
        }

        @Override
        @Nonnull
        protected StateImplementation createState(final @Nonnull Block block,
                                                  final @Nonnull ImmutableMap<IProperty<?>, Comparable<?>> properties,
                                                  final @Nullable ImmutableMap<IUnlistedProperty<?>, Optional<?>> unlistedProperties) {
            return new SnowBlockState(block,properties);
        }
    }

    protected static final class SnowBlockState extends BlockStateContainer.StateImplementation{

        public final int amountData;
        public final long snowEmptyHeight;

        SnowBlockState(final @Nonnull Block blockIn,
                       final @Nonnull ImmutableMap<IProperty<?>, Comparable<?>> propertiesIn) {
            super(blockIn, propertiesIn);

            if((Boolean)(propertiesIn.get(MIXTURE))){
                final int amount = (Integer) propertiesIn.get(LAYERS);
                final int maxAmount = 16 - amount;
                this.amountData = (maxAmount << 15) | (maxAmount << 10) | (amount << 5) | amount;
                this.snowEmptyHeight = amount * AHUnit.SIXTEENTH_BLOCK;
            } else{
                final int waterAmount = 0;
                final int snowAmount = 2 * (Integer) propertiesIn.get(LAYERS);
                final int snowMaxAmount = 16;
                final int waterMaxAmount = 16 - snowAmount;

                this.amountData = (snowMaxAmount << 15) | (waterMaxAmount << 10) | (snowAmount << 5) | waterAmount;
                this.snowEmptyHeight = 0L;
            }
        }

        public int getAmount(final @Nonnull Fluid fluid){
            if(fluid == FluidRegistry.WATER) return this.amountData & 0b11111;
            else if (fluid == OTCFluids.SNOW) return (this.amountData >>> 5) & 0b11111;
            return 0;
        }

        public int getMaxAmount(final @Nonnull Fluid fluid){
            if(fluid == FluidRegistry.WATER) return (this.amountData >>> 10) & 0b11111;
            else if (fluid == OTCFluids.SNOW) return (this.amountData >>> 15) & 0b11111;
            return 0;
        }

        public long getEmptyHeight(final @Nonnull Fluid fluid){
            if(fluid == OTCFluids.SNOW) return this.snowEmptyHeight;
            else return 0L;
        }
    }
}
