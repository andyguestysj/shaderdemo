package com.example.lwjglshadow;

import org.joml.Matrix4f;
import org.joml.Vector3f;

public class Camera {

    private final Vector3f position;
    private final Vector3f forward;
    private final Vector3f up;

    private float fov;
    private float aspect;
    private float near;
    private float far;

    private final Matrix4f proj = new Matrix4f();
    private final Matrix4f view = new Matrix4f();

    public Camera(Vector3f position, float fov, float aspect, float near, float far) {
        this.position = position;
        this.forward = new Vector3f(0, 0, -1);
        this.up = new Vector3f(0, 1, 0);
        this.fov = fov;
        this.aspect = aspect;
        this.near = near;
        this.far = far;
        updateProjection();
    }

    public void setAspect(float aspect) {
        this.aspect = aspect;
        updateProjection();
    }

    private void updateProjection() {
        proj.setPerspective(fov, aspect, near, far);
    }

    public Matrix4f getProjectionMatrix() {
        return proj;
    }

    public Matrix4f getViewMatrix() {
        Vector3f center = new Vector3f(position).add(forward);
        view.setLookAt(position, center, up);
        return view;
    }

    public Vector3f getPosition() {
        return position;
    }

    public void moveForward(float amount) {
        position.fma(amount, forward);
    }

    public void moveRight(float amount) {
        Vector3f right = new Vector3f();
        forward.cross(up, right).normalize();
        position.fma(amount, right);
    }

    public void rotateYaw(float angle) {
        Matrix4f rot = new Matrix4f().rotateY(angle);
        rot.transformDirection(forward);
        forward.normalize();
    }
}
