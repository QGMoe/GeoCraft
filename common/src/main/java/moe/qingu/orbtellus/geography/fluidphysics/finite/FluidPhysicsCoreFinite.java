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

package moe.qingu.orbtellus.geography.fluidphysics.finite;

import moe.qingu.orbtellus.laminarifer.fluid.unit.MillibucketUnit;
import net.minecraft.block.BlockSnow;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fluids.FluidRegistry;
import moe.qingu.orbtellus.api.atmosphere.Atmosphere;
import moe.qingu.orbtellus.api.atmosphere.AtmosphereSystemManager;
import moe.qingu.orbtellus.api.atmosphere.accessor.IAtmosphereAccessor;
import moe.qingu.orbtellus.api.fluid.StateOfMatter;
import moe.qingu.orbtellus.api.property.TemperatureProperty;
import moe.qingu.orbtellus.api.util.AtmosphereUtil;
import moe.qingu.orbtellus.api.util.FluidUtil;
import moe.qingu.orbtellus.util.BaseUtil;
import moe.qingu.orbtellus.util.WaterUtil;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Random;

import static net.minecraft.block.BlockLiquid.LEVEL;

/**
 * @since 0.1
 * @author QiguaiAAAA
 */
public final class FluidPhysicsCoreFinite {

    private FluidPhysicsCoreFinite(){}

    /**
     * 在指定位置执行蒸发水的操作，该操作会处理蒸发概率、水与大气的物质与热量交换，并返回蒸发后的方块状态。
     * 该方法不会实际改变水的方块状态，需要外界手动改变。
     * @param state 水的方块状态
     * @param rand 随机数发生器
     * @param accessor 该位置的大气访问器
     * @return 蒸发后的方块状态，可能为水的方块状态，或为 {@link Blocks#AIR} 的默认方块状态
     */
    @Nonnull
    public static IBlockState evaporateWater(@Nonnull final IBlockState state,
                                             @Nonnull final Random rand,
                                             @Nonnull final IAtmosphereAccessor accessor){
        if(!accessor.getWorld().isAirBlock(accessor.getPos().up())) return state;

        final int meta = state.getValue(LEVEL);
        if(meta >=8) return Blocks.AIR.getDefaultState();
        final double possibility = getWaterEvaporatePossibility(state,accessor);

        if(!BaseUtil.getRandomResult(rand,possibility)){
            return state;
        }
        if(accessor.fillFluidToAtmosphere(FluidRegistry.WATER, MillibucketUnit.QUANTA_VOLUME_INT, StateOfMatter.GAS,accessor.getTemperature(true),true) <= 0)
            return state;
        accessor.drainHeatFromUnderlying(AtmosphereUtil.Constants.WATER_EVAPORATE_LATENT_HEAT_PER_QUANTA);
        spawnEvaporatedParticle(accessor.getWorld(),accessor.getPos());
        if(meta == 7) return Blocks.AIR.getDefaultState();
        return state.withProperty(LEVEL,meta+1);
    }

    private static void spawnEvaporatedParticle(final @Nonnull World world,final @Nonnull BlockPos pos){
        if(world instanceof WorldServer){
            ((WorldServer)world).spawnParticle(EnumParticleTypes.CLOUD,
                    pos.getX(),
                    pos.getY()+1.5,
                    pos.getZ(),
                    1,0d,0d,0d,0.0);
        }else{
            world.spawnParticle(EnumParticleTypes.CLOUD,
                    pos.getX(),
                    pos.getY()+1.5,
                    pos.getZ(),
                    0,0,0);
        }
    }

    /**
     * 在指定位置进行冻结水操作，会处理潜热交换和概率，并返回冻结后的方块状态。
     * 该方法不会实际改变水的方块状态，需要外接手动改变。
     * @param state 水的方块状态
     * @param rand 随机数发生器
     * @param accessor 该位置的大气访问器
     * @return 冻结后的方块状态，可能为水的方块状态（冻结未成功）
     */
    @Nonnull
    public static IBlockState freezeWater(@Nonnull final IBlockState state,
                                          @Nonnull final Random rand,
                                          @Nonnull final IAtmosphereAccessor accessor){
        final int meta = state.getValue(LEVEL);
        if(meta >=8) return state;
        if(!accessor.getSystem().getAtmosphereInfo().canWaterFreeze()) return state;

        double possibility  = WaterUtil.getFreezePossibility(accessor);
        if(possibility <= 0) return state;
        if(meta >= 5) possibility = Math.min(possibility*(1<<(meta-4)),1);
        if(!BaseUtil.getRandomResult(rand,possibility*0.85+0.15)){
            return state;
        }
        if(meta == 0){
            if(!accessor.getSystem().getAtmosphereInfo().canWaterFreeze(accessor.getPos(),true)) return state;
            return Blocks.ICE.getDefaultState();
        }
        if(!WaterUtil.canPlaceSnow(accessor.getWorld(),accessor.getPos())) return state;
        final int quanta = 8-meta;
        accessor.putHeatToUnderlying(AtmosphereUtil.Constants.WATER_MELT_LATENT_HEAT_PER_QUANTA*quanta);
        return Blocks.SNOW_LAYER.getDefaultState().withProperty(BlockSnow.LAYERS,quanta);
    }

    /**
     * 计算指定位置水的蒸发概率
     * @param state 水的方块状态
     * @param accessor 该位置的大气访问器
     * @return 一个概率，范围为 [0,1]
     */
    public static double getWaterEvaporatePossibility(@Nonnull final IBlockState state,
                                                      @Nonnull final IAtmosphereAccessor accessor){
        final double possibility = WaterUtil.getWaterEvaporatePossibility(accessor);
        if(possibility >= 0.9999d) return 1;
        if(!accessor.getWorld().isAreaLoaded(accessor.getPos(),1)) return possibility;

        final int meta = state.getValue(LEVEL);
        if(meta <5) return possibility;

        byte neighborsAir = 0;
        for(final @Nonnull EnumFacing facing:EnumFacing.HORIZONTALS){
            BlockPos facingPos = accessor.getPos().offset(facing);
            if(accessor.getWorld().isAirBlock(facingPos)) neighborsAir++;
        }
        if(neighborsAir <= 1) return possibility;

        if(accessor.getPos().getY() <= 0) return possibility;
        final @Nonnull IBlockState downState= accessor.getWorld().getBlockState(accessor.getPos().down());
        if(FluidUtil.getFluid(downState) == FluidRegistry.WATER) return possibility;

        return Math.min(possibility*(1<<(neighborsAir-1)),1);
    }

    /**
     * 是否能够在指定位置降水
     * @param world 世界
     * @param pos 位置
     * @return 如果能，则返回true
     */
    public static boolean canRainAt(@Nonnull final World world,@Nonnull final BlockPos pos){
        @Nullable final Atmosphere atmosphere = AtmosphereSystemManager.getAtmosphere(world, pos);
        if(atmosphere == null) return false;
        if(atmosphere.drainWater(MillibucketUnit.QUANTA_VOLUME_INT,pos,false)< MillibucketUnit.QUANTA_VOLUME_INT) return false;
        final float temp = atmosphere.getAtmosphereTemperature(pos);
        if(temp <= TemperatureProperty.UNAVAILABLE) return false;
        if (!(temp < TemperatureProperty.ICE_POINT) && !(temp > TemperatureProperty.BOILED_POINT)) {
            if (pos.getY() >= 0 && pos.getY() < 256) {
                final @Nonnull IBlockState state = world.getBlockState(pos);

                return state.getBlock().isAir(state, world, pos) && Blocks.FLOWING_WATER.canPlaceBlockAt(world, pos);
            }

        }
        return false;
    }

}
