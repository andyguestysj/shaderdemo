package com.example.lwjglshadow;

import org.joml.Vector3f;

public class Material {
    public final Vector3f diffuseColor;
    public final Vector3f specularColor;
    public final float shininess;

    public Material(Vector3f diffuseColor, Vector3f specularColor, float shininess) {
        this.diffuseColor = diffuseColor;
        this.specularColor = specularColor;
        this.shininess = shininess;
    }
}
