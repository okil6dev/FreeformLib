package com.okil.freeformlib;

import com.google.gson.JsonParseException;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/**
 * Angle checks and rotation math shared by the model rotation Mixins.
 */
public final class RotationAngles {
    private static final float MIN_ANGLE = -180.0F;
    private static final float MAX_ANGLE = 180.0F;
    private static final float DEG_TO_RAD = (float) Math.PI / 180.0F;

    private RotationAngles() {
    }

    /**
     * Returns the angle if it is a finite value in the inclusive range -180 to 180.
     *
     * @throws JsonParseException if the angle is outside the allowed range
     */
    public static float validate(float angle) {
        if (!isAllowed(angle)) {
            throw new JsonParseException("Invalid rotation " + angle + " found, only angles from -180 to 180 allowed");
        }
        return angle;
    }

    /**
     * Returns the angle of a named multi-axis field if it is a finite value in the inclusive range -180 to 180.
     *
     * @throws JsonParseException if the angle is outside the allowed range
     */
    public static float validateAxis(String axis, float angle) {
        if (!isAllowed(angle)) {
            throw new JsonParseException(
                "Invalid rotation " + angle + " found for axis " + axis + ", only angles from -180 to 180 allowed"
            );
        }
        return angle;
    }

    private static boolean isAllowed(float angle) {
        return Float.isFinite(angle) && angle >= MIN_ANGLE && angle <= MAX_ANGLE;
    }

    /**
     * Rotates {@code vertex} around {@code origin} with an X-Y-Z Euler rotation.
     * The vertex rotates around X first, then Y, then Z, the same order as modern Minecraft.
     */
    public static void applyEulerRotation(
        Vector3f vertex,
        Vector3fc origin,
        float xAngle,
        float yAngle,
        float zAngle,
        boolean rescale
    ) {
        Matrix4f transform = eulerTransform(xAngle, yAngle, zAngle, rescale);
        vertex.sub(origin);
        transform.transformPosition(vertex);
        vertex.add(origin);
    }

    /**
     * Returns the transform for an X-Y-Z Euler rotation. The element rotates around X first, then Y, then Z.
     * With {@code rescale}, each axis gets the modern Minecraft scale factor of
     * {@code 1 / max(|x|, |y|, |z|)} for its rotated unit vector.
     */
    public static Matrix4f eulerTransform(float xAngle, float yAngle, float zAngle, boolean rescale) {
        Matrix4f transform = new Matrix4f()
            .rotationZYX(zAngle * DEG_TO_RAD, yAngle * DEG_TO_RAD, xAngle * DEG_TO_RAD);
        if (rescale) {
            Vector3f scratch = new Vector3f();
            Vector3f scale = new Vector3f(
                eulerRescale(transform, scratch.set(1.0F, 0.0F, 0.0F)),
                eulerRescale(transform, scratch.set(0.0F, 1.0F, 0.0F)),
                eulerRescale(transform, scratch.set(0.0F, 0.0F, 1.0F))
            );
            transform.scale(scale);
        }
        return transform;
    }

    private static float eulerRescale(Matrix4f rotation, Vector3f axis) {
        Vector3f transformed = rotation.transformDirection(axis);
        float largestComponent = Math.max(
            Math.max(Math.abs(transformed.x), Math.abs(transformed.y)),
            Math.abs(transformed.z)
        );
        return 1.0F / largestComponent;
    }
}
