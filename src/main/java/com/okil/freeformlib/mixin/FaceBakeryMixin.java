package com.okil.freeformlib.mixin;

import com.okil.freeformlib.RotationAngles;
import com.okil.freeformlib.internal.MultiAxisRotation;

import net.minecraft.client.renderer.block.model.BlockElementRotation;
import net.minecraft.client.renderer.block.model.FaceBakery;
import net.minecraft.core.Direction;

import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Applies multi-axis element rotations and fixes the "rescale" factor for single-axis rotations.
 */
@Mixin(FaceBakery.class)
public abstract class FaceBakeryMixin {
    /**
     * Replaces vanilla's element rotation.
     * Vanilla only applies the correct "rescale" factor for 22.5 and 45 degrees,
     * and does not support multi-axis rotations.
     * In 1.21.1 to 1.21.3 this method is an instance method on FaceBakery.
     * In 1.21.4 and later it is static.
     */
    //? if neoforge {
    @Inject(
        method = "applyElementRotation(Lorg/joml/Vector3f;Lnet/minecraft/client/renderer/block/model/BlockElementRotation;)V",
        at = @At("HEAD"),
        cancellable = true,
        remap = false
    )
    //?} else {
    /*@Inject(
        method = "applyElementRotation(Lorg/joml/Vector3f;Lnet/minecraft/client/renderer/block/model/BlockElementRotation;)V",
        at = @At("HEAD"),
        cancellable = true
    )
    *///?}
    //? if <1.21.4 {
    private void freeformlib$applyElementRotation(
        Vector3f vertex,
        BlockElementRotation rotation,
        CallbackInfo ci
    ) {
    //?} else {
    /*private static void freeformlib$applyElementRotation(
        Vector3f vertex,
        BlockElementRotation rotation,
        CallbackInfo ci
    ) {
    *///?}
        if (rotation == null) {
            return;
        }

        float xAngle = 0.0F;
        float yAngle = 0.0F;
        float zAngle = 0.0F;

        // BlockElementRotation is final at compile time and implements the interface only after Mixin applies.
        Object rawRotation = rotation;
        Vector3f angles = rawRotation instanceof MultiAxisRotation multiAxis
            ? multiAxis.freeformlib$eulerAngles()
            : null;
        if (angles != null) {
            xAngle = angles.x;
            yAngle = angles.y;
            zAngle = angles.z;
        } else {
            float angle = rotation.angle();
            Direction.Axis axis = rotation.axis();
            if (axis == Direction.Axis.X) {
                xAngle = angle;
            } else if (axis == Direction.Axis.Y) {
                yAngle = angle;
            } else if (axis == Direction.Axis.Z) {
                zAngle = angle;
            }
        }

        RotationAngles.applyEulerRotation(
            vertex,
            rotation.origin(),
            xAngle,
            yAngle,
            zAngle,
            rotation.rescale()
        );
        ci.cancel();
    }
}
