package com.okil.freeformlib.mixin;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.okil.freeformlib.RotationAngles;
import com.okil.freeformlib.internal.MultiAxisRotation;

import net.minecraft.client.renderer.block.model.BlockElementRotation;
import net.minecraft.core.Direction;
import net.minecraft.util.GsonHelper;

import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Replaces vanilla's single-axis angle limit (a fixed list in 1.21.1 to 1.21.5, a -45 to 45
 * range in 1.21.6 to 1.21.10) with the full inclusive range -180 to 180, and adds the
 * multi-axis x/y/z rotation format.
 */
@Mixin(targets = "net.minecraft.client.renderer.block.model.BlockElement$Deserializer")
public abstract class BlockElementDeserializerMixin {
    //? if neoforge {
    @Shadow(remap = false)
    //?} else {
    /*@Shadow
    *///?}
    private Vector3f getVector3f(JsonObject json, String key) {
        throw new AssertionError();
    }

    //? if neoforge {
    @Inject(method = "getAngle", at = @At("HEAD"), cancellable = true, remap = false)
    //?} else {
    /*@Inject(method = "getAngle", at = @At("HEAD"), cancellable = true)
    *///?}
    private void freeformlib$allowFullAngleRange(JsonObject json, CallbackInfoReturnable<Float> cir) {
        float angle = GsonHelper.getAsFloat(json, "angle");
        cir.setReturnValue(RotationAngles.validate(angle));
    }

    /**
     * Reads rotation objects that use the multi-axis format: "x", "y" and "z" angles.
     * Objects with "axis" or "angle" use the single-axis format instead, like in modern Minecraft.
     */
    //? if neoforge {
    @Inject(method = "getRotation", at = @At("HEAD"), cancellable = true, remap = false)
    //?} else {
    /*@Inject(method = "getRotation", at = @At("HEAD"), cancellable = true)
    *///?}
    private void freeformlib$readMultiAxisRotation(JsonObject json, CallbackInfoReturnable<BlockElementRotation> cir) {
        if (!json.has("rotation")) {
            return;
        }
        JsonObject rotation = GsonHelper.getAsJsonObject(json, "rotation");
        if (rotation.has("axis") || rotation.has("angle")) {
            return;
        }
        if (!rotation.has("x") && !rotation.has("y") && !rotation.has("z")) {
            throw new JsonParseException(
                "Missing rotation value, expected either 'axis' and 'angle' or 'x', 'y' and 'z'"
            );
        }

        float x = RotationAngles.validateAxis("x", GsonHelper.getAsFloat(rotation, "x", 0.0F));
        float y = RotationAngles.validateAxis("y", GsonHelper.getAsFloat(rotation, "y", 0.0F));
        float z = RotationAngles.validateAxis("z", GsonHelper.getAsFloat(rotation, "z", 0.0F));
        Vector3f origin = this.getVector3f(rotation, "origin");
        origin.mul(0.0625F);
        boolean rescale = GsonHelper.getAsBoolean(rotation, "rescale", false);

        // Axis and angle are placeholders. FaceBakeryMixin uses the Euler angles for this rotation.
        BlockElementRotation result = new BlockElementRotation(origin, Direction.Axis.Y, 0.0F, rescale);
        ((MultiAxisRotation) (Object) result).freeformlib$setEulerAngles(x, y, z);
        cir.setReturnValue(result);
    }
}
