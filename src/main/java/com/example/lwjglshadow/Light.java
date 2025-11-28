package com.example.lwjglshadow;

import org.joml.Vector3f;

public class Light {
    public final Vector3f position;
    public final Vector3f color;
    public float intensity;

    public Light(Vector3f position, Vector3f color, float intensity) {
        this.position = position;
        this.color = color;
        this.intensity = intensity;
    }
}
