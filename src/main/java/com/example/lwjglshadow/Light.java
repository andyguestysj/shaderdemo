package com.example.lwjglshadow;

import org.joml.Vector3f;

public class Light {
    public final Vector3f position;
    public final Vector3f color;
    public float intensity;

    public final Vector3f direction;  // for dir/spot
    public float constant;            // attenuation for point/spot
    public float linear;
    public float quadratic;
    public float innerCutoff;         // cos(inner angle)
    public float outerCutoff;         // cos(outer angle)

    public Light(Vector3f position, Vector3f color, float intensity) {
        this.position = position;
        this.color = color;
        this.intensity = intensity;

        this.direction = new Vector3f(-0.3f, -1.0f, -0.3f).normalize();

        this.constant = 1.0f;
        this.linear = 0.09f;
        this.quadratic = 0.032f;

        this.innerCutoff = (float) Math.cos(Math.toRadians(15.0f));
        this.outerCutoff = (float) Math.cos(Math.toRadians(20.0f));
    }
}
