package com.okil.freeformlib.mixin;

import java.util.Objects;

import com.okil.freeformlib.internal.MultiAxisRotation;

import net.minecraft.client.renderer.block.model.BlockElementRotation;
import net.minecraft.core.Direction;

import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

/**
 * Adds storage for multi-axis Euler angles to vanilla's single-axis rotation record
 * and includes that state in equals, hashCode and toString.
 */
@Mixin(BlockElementRotation.class)
public abstract class BlockElementRotationMixin implements MultiAxisRotation {
    //? if neoforge {
    @Shadow(remap = false)
    //?} else {
    /*@Shadow
    *///?}
    public abstract Vector3f origin();

    //? if neoforge {
    @Shadow(remap = false)
    //?} else {
    /*@Shadow
    *///?}
    public abstract Direction.Axis axis();

    //? if neoforge {
    @Shadow(remap = false)
    //?} else {
    /*@Shadow
    *///?}
    public abstract float angle();

    //? if neoforge {
    @Shadow(remap = false)
    //?} else {
    /*@Shadow
    *///?}
    public abstract boolean rescale();

    @Unique
    private Vector3f freeformlib$eulerAngles;

    @Override
    public void freeformlib$setEulerAngles(float x, float y, float z) {
        this.freeformlib$eulerAngles = new Vector3f(x, y, z);
    }

    @Override
    public Vector3f freeformlib$eulerAngles() {
        return this.freeformlib$eulerAngles;
    }

    /**
     * Record equality that also compares the multi-axis state added by this mod.
     */
    @Overwrite
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof BlockElementRotation other)) {
            return false;
        }
        if (!Objects.equals(this.origin(), other.origin()) || this.rescale() != other.rescale()) {
            return false;
        }
        Vector3f ownAngles = this.freeformlib$eulerAngles;
        Vector3f otherAngles = ((MultiAxisRotation) (Object) other).freeformlib$eulerAngles();
        if (ownAngles != null || otherAngles != null) {
            return ownAngles != null
                && otherAngles != null
                && Float.compare(ownAngles.x, otherAngles.x) == 0
                && Float.compare(ownAngles.y, otherAngles.y) == 0
                && Float.compare(ownAngles.z, otherAngles.z) == 0;
        }
        return this.axis() == other.axis() && Float.compare(this.angle(), other.angle()) == 0;
    }

    /**
     * Record hash code that also includes the multi-axis state added by this mod.
     */
    @Overwrite
    public int hashCode() {
        int result = Objects.hashCode(this.origin());
        result = 31 * result + Boolean.hashCode(this.rescale());
        Vector3f angles = this.freeformlib$eulerAngles;
        if (angles != null) {
            result = 31 * result + 1;
            result = 31 * result + Float.hashCode(angles.x);
            result = 31 * result + Float.hashCode(angles.y);
            result = 31 * result + Float.hashCode(angles.z);
        } else {
            result = 31 * result + Objects.hashCode(this.axis());
            result = 31 * result + Float.hashCode(this.angle());
        }
        return result;
    }

    /**
     * Record string that shows the multi-axis state added by this mod.
     */
    @Overwrite
    public String toString() {
        Vector3f angles = this.freeformlib$eulerAngles;
        if (angles != null) {
            return "BlockElementRotation[origin=" + this.origin()
                + ", euler=[" + angles.x + ", " + angles.y + ", " + angles.z
                + "], rescale=" + this.rescale() + "]";
        }
        return "BlockElementRotation[origin=" + this.origin()
            + ", axis=" + this.axis() + ", angle=" + this.angle() + ", rescale=" + this.rescale() + "]";
    }
}
