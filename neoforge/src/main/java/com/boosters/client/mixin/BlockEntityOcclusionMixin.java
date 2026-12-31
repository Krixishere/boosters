package com.boosters.client.mixin;

import com.boosters.BoostersConfig;
import com.boosters.BoostersStats;
import com.boosters.client.OcclusionCulling;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.TheEndGatewayBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Skips chests, signs, heads and the like that are behind solid blocks. NeoForge has a second
 * overload of the hooked method that only delegates, hence the "*".
 */
@Mixin(BlockEntityRenderDispatcher.class)
public abstract class BlockEntityOcclusionMixin {

	@WrapOperation(method = "tryExtractRenderState*", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/blockentity/BlockEntityRenderer;shouldRender(Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/phys/Vec3;)Z"))
	private boolean boosters$hideBehindBlocks(BlockEntityRenderer<?, ?> renderer, BlockEntity blockEntity,
			Vec3 camera, Operation<Boolean> original) {
		if (!original.call(renderer, blockEntity, camera)) {
			return false;
		}
		if (!OcclusionCulling.isActive(BoostersConfig.get()) || renderer.shouldRenderOffScreen()
				|| !boosters$staysNearItsBlock(blockEntity)) {
			return true;
		}
		BlockPos pos = blockEntity.getBlockPos();
		// Half a block around for open lids and swinging parts, one block up for banners.
		AABB box = new AABB(pos.getX() - 0.5, pos.getY() - 0.5, pos.getZ() - 0.5,
				pos.getX() + 1.5, pos.getY() + 2.0, pos.getZ() + 1.5);
		if (!OcclusionCulling.isBlockEntityHidden(pos, box)) {
			return true;
		}
		BoostersStats.incrementHiddenBehindBlocks();
		return false;
	}

	/** Mods can draw anything of any size here, and end gateways draw a beam, so those are left alone. */
	@Unique
	private static boolean boosters$staysNearItsBlock(BlockEntity blockEntity) {
		return blockEntity.getClass().getPackageName().startsWith("net.minecraft.")
				&& !(blockEntity instanceof TheEndGatewayBlockEntity);
	}
}
