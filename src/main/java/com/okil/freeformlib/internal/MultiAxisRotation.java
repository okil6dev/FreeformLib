package com.okil.freeformlib.internal;

import org.joml.Vector3f;

/**
 * Internal interface added to BlockElementRotation by Mixin to store multi-axis Euler angles.
 */
public interface MultiAxisRotation {
    void freeformlib$setEulerAngles(float x, float y, float z);

    /**
     * Returns the x, y, z Euler angles in degrees, or null for a single-axis rotation.
     */
    Vector3f freeformlib$eulerAngles();
}
