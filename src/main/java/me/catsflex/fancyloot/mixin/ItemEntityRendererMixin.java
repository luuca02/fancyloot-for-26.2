package me.catsflex.fancyloot.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import me.catsflex.fancyloot.config.ModConfiguration;
import me.catsflex.fancyloot.util.ItemRenderMode;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntityRenderer.class)
public class ItemEntityRendererMixin {
	
	@Inject(method = "submit*", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/ItemEntityRenderer;submitMultipleFromCount(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/ItemClusterRenderState;Lnet/minecraft/util/RandomSource;Lnet/minecraft/world/phys/AABB;)V"))
	private void renderDroppedItems(ItemEntityRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState, CallbackInfo ci) {
		var config = ModConfiguration.getInstance();
		if (!config.isEnabled || config.itemRenderMode == ItemRenderMode.VANILLA) return;
		
		var mode = config.itemRenderMode;
		var camera = Minecraft.getInstance().gameRenderer.getMainCamera();
		
		switch (mode.billboardMode) {
			case SPHERICAL -> {
				cancelVanillaSpin(state, poseStack);
				faceCamera(camera, poseStack);
			}
			case CYLINDRICAL -> {
				cancelVanillaSpin(state, poseStack);
				faceCameraYawOnly(camera, poseStack);
			}
		}
		
		if (!mode.is3D && isItem(state)) {
			
			// Make model ultra-thin
			poseStack.scale(1.0F, 1.0F, 0.001F);
		}
	}
	
	@Unique
	private void cancelVanillaSpin(ItemEntityRenderState state, PoseStack poseStack) {
		float vanillaSpin = ItemEntity.getSpin(state.ageInTicks, state.bobOffset);
		
		// Spin an item in the other direction on Y-plane
		poseStack.mulPose(Axis.YN.rotation(vanillaSpin));
	}
	
	@Unique
	private void faceCamera(Camera camera, PoseStack poseStack) {
		poseStack.mulPose(camera.rotation());
	}
	
	@Unique
	private void faceCameraYawOnly(Camera camera, PoseStack poseStack) {
		
		// Rotate 180 degrees so the item faces the player instead of facing away
		float yaw = camera.yRot() + 180.0F;
		poseStack.mulPose(Axis.YN.rotationDegrees(yaw));
	}
	
	@Unique
	private boolean isItem(ItemEntityRenderState state) {
		
		// Items' Z thickness is 1/16th (= 0.0625) of a whole block
		return state.item.getModelBoundingBox().getZsize() <= 0.0625F;
	}
}
