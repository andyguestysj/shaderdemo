package com.example.lwjglshadow;

import org.joml.Vector3f;

public class Light {
    public final Vector3f position;
    public final Vector3f target;
    public final Vector3f color;
    public float intensity;

    public final Vector3f direction;  // for dir/spot
    public float constant;            // attenuation for point/spot
    public float linear;
    public float quadratic;
    public float innerCutoff;         // cos(inner angle)
    public float outerCutoff;         // cos(outer angle)

    public Light(Vector3f position, Vector3f target, Vector3f color, float intensity) {
        this.position = position;
        this.target = target;
        this.color = color;
        this.intensity = intensity;

        this.direction =new Vector3f(this.target).sub(this.position).normalize();
        this.constant = 1.0f;
        this.linear = 0.09f;
        this.quadratic = 0.032f;

        this.innerCutoff = (float) Math.cos(Math.toRadians(15.0f));
        this.outerCutoff = (float) Math.cos(Math.toRadians(20.0f));
    }

    public void updateLight(){
        this.direction.set(this.target).sub(this.position).normalize();
    }
}
