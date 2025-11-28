package com.example.lwjglshadow;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.opengl.GL;
import org.lwjgl.system.MemoryStack;

import java.io.IOException;
import java.nio.IntBuffer;

import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL13.*;
import static org.lwjgl.opengl.GL30.*;
import static org.lwjgl.system.MemoryUtil.NULL;

public class Main {

    private long window;
    private int width = 1280;
    private int height = 720;

    private int shadowMapFBO;
    private int shadowMapTex;
    private final int shadowMapSize = 2048;

    private ShaderProgram sceneProgram;
    private ShaderProgram depthProgram;

    private Mesh cubeMesh;
    private Mesh planeMesh;
    private Camera camera;
    private Light light;
    private Material material;

    private boolean useLighting = true;
    private boolean useMaterial = true;
    private boolean useShadow = true;

    private boolean lastL, lastM, lastH;

    private Matrix4f lightView = new Matrix4f();
    private Matrix4f lightProj = new Matrix4f();

    public static void main(String[] args) {
        new Main().run();
    }

    public void run() {
        init();
        loop();
        cleanup();
    }

    private void init() {
        GLFWErrorCallback.createPrint(System.err).set();
        if (!glfwInit()) {
            throw new IllegalStateException("Unable to init GLFW");
        }

        glfwWindowHint(GLFW_CONTEXT_VERSION_MAJOR, 3);
        glfwWindowHint(GLFW_CONTEXT_VERSION_MINOR, 3);
        glfwWindowHint(GLFW_OPENGL_PROFILE, GLFW_OPENGL_CORE_PROFILE);
        glfwWindowHint(GLFW_OPENGL_FORWARD_COMPAT, GLFW_TRUE);

        window = glfwCreateWindow(width, height, "LWJGL Shadow Demo", NULL, NULL);
        if (window == NULL) {
            throw new RuntimeException("Failed to create window");
        }

        glfwMakeContextCurrent(window);
        glfwSwapInterval(1);
        glfwShowWindow(window);

        GL.createCapabilities();

        glEnable(GL_DEPTH_TEST);
        glEnable(GL_CULL_FACE);
        glCullFace(GL_BACK);

        try {
            sceneProgram = new ShaderProgram(
                    "/shaders/scene.vert",
                    "/shaders/scene.frag"
            );
            depthProgram = new ShaderProgram(
                    "/shaders/depth.vert",
                    "/shaders/depth.frag"
            );
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        createShadowMapFBO();

        cubeMesh = Mesh.createCube();
        planeMesh = Mesh.createPlane(10.0f);

        camera = new Camera(
                new Vector3f(0, 2, 6),
                (float) Math.toRadians(70.0f),
                (float) width / height,
                0.1f,
                100.0f
        );

        light = new Light(
                new Vector3f(-3, 6, -3),
                new Vector3f(1.0f, 0.95f, 0.8f),
                1.0f
        );

        material = new Material(
                new Vector3f(1.0f, 0.7f, 0.6f),
                new Vector3f(1.0f, 1.0f, 1.0f),
                32.0f
        );

        lightProj.setOrtho(-10, 10, -10, 10, 1.0f, 30.0f);
    }

    private void createShadowMapFBO() {
        shadowMapFBO = glGenFramebuffers();
        shadowMapTex = glGenTextures();
        glBindTexture(GL_TEXTURE_2D, shadowMapTex);
        glTexImage2D(GL_TEXTURE_2D, 0, GL_DEPTH_COMPONENT,
                shadowMapSize, shadowMapSize, 0, GL_DEPTH_COMPONENT, GL_FLOAT, (java.nio.ByteBuffer) null);

        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_BORDER);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_BORDER);
        glTexParameterfv(GL_TEXTURE_2D, GL_TEXTURE_BORDER_COLOR,
                new float[]{1f, 1f, 1f, 1f});

        glBindFramebuffer(GL_FRAMEBUFFER, shadowMapFBO);
        glFramebufferTexture2D(GL_FRAMEBUFFER, GL_DEPTH_ATTACHMENT,
                GL_TEXTURE_2D, shadowMapTex, 0);
        glDrawBuffer(GL_NONE);
        glReadBuffer(GL_NONE);

        int fbStatus = glCheckFramebufferStatus(GL_FRAMEBUFFER);
        if (fbStatus != GL_FRAMEBUFFER_COMPLETE) {
            throw new IllegalStateException("Shadow framebuffer incomplete: " + fbStatus);
        }

        glBindFramebuffer(GL_FRAMEBUFFER, 0);
    }

    private void loop() {
        float lastTime = (float) glfwGetTime();

        while (!glfwWindowShouldClose(window)) {
            float currentTime = (float) glfwGetTime();
            float delta = currentTime - lastTime;
            lastTime = currentTime;

            glfwPollEvents();
            handleInput(delta);

            light.position.x = (float) Math.sin(currentTime * 0.5f) * 5f;
            light.position.z = (float) Math.cos(currentTime * 0.5f) * 5f;
            lightView.setLookAt(
                    light.position,
                    new Vector3f(0, 0, 0),
                    new Vector3f(0, 1, 0)
            );

            renderDepthPass();
            renderScenePass();

            glfwSwapBuffers(window);
        }
    }

    private void handleInput(float delta) {
        if (glfwGetKey(window, GLFW_KEY_ESCAPE) == GLFW_PRESS) {
            glfwSetWindowShouldClose(window, true);
        }

        float moveSpeed = 5.0f * delta;
        if (glfwGetKey(window, GLFW_KEY_W) == GLFW_PRESS) {
            camera.moveForward(moveSpeed);
        }
        if (glfwGetKey(window, GLFW_KEY_S) == GLFW_PRESS) {
            camera.moveForward(-moveSpeed);
        }
        if (glfwGetKey(window, GLFW_KEY_A) == GLFW_PRESS) {
            camera.moveRight(-moveSpeed);
        }
        if (glfwGetKey(window, GLFW_KEY_D) == GLFW_PRESS) {
            camera.moveRight(moveSpeed);
        }

        float rotSpeed = (float) Math.toRadians(60) * delta;
        if (glfwGetKey(window, GLFW_KEY_LEFT) == GLFW_PRESS) {
            camera.rotateYaw(rotSpeed);
        }
        if (glfwGetKey(window, GLFW_KEY_RIGHT) == GLFW_PRESS) {
            camera.rotateYaw(-rotSpeed);
        }

        boolean lNow = glfwGetKey(window, GLFW_KEY_L) == GLFW_PRESS;
        boolean mNow = glfwGetKey(window, GLFW_KEY_M) == GLFW_PRESS;
        boolean hNow = glfwGetKey(window, GLFW_KEY_H) == GLFW_PRESS;

        if (lNow && !lastL) useLighting = !useLighting;
        if (mNow && !lastM) useMaterial = !useMaterial;
        if (hNow && !lastH) useShadow = !useShadow;

        lastL = lNow;
        lastM = mNow;
        lastH = hNow;

        try (MemoryStack stack = MemoryStack.stackPush()) {
            IntBuffer w = stack.mallocInt(1);
            IntBuffer h = stack.mallocInt(1);
            glfwGetFramebufferSize(window, w, h);
            if (w.get(0) != width || h.get(0) != height) {
                width = w.get(0);
                height = h.get(0);
                glViewport(0, 0, width, height);
                camera.setAspect((float) width / height);
            }
        }
    }

    private void renderDepthPass() {
        glViewport(0, 0, shadowMapSize, shadowMapSize);
        glBindFramebuffer(GL_FRAMEBUFFER, shadowMapFBO);
        glClear(GL_DEPTH_BUFFER_BIT);

        depthProgram.bind();
        Matrix4f lightSpace = new Matrix4f(lightProj).mul(lightView);
        depthProgram.setUniform("uLightSpaceMatrix", lightSpace);

        Matrix4f model = new Matrix4f().identity()
                .translate(0, -1, 0);
        depthProgram.setUniform("uModel", model);
        planeMesh.render();

        model.identity().translate(0, 0, 0);
        depthProgram.setUniform("uModel", model);
        cubeMesh.render();

        depthProgram.unbind();
        glBindFramebuffer(GL_FRAMEBUFFER, 0);
    }

    private void renderScenePass() {
        glViewport(0, 0, width, height);
        glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
        glClearColor(0.1f, 0.1f, 0.15f, 1.0f);

        sceneProgram.bind();

        Matrix4f proj = camera.getProjectionMatrix();
        Matrix4f view = camera.getViewMatrix();
        Matrix4f lightSpace = new Matrix4f(lightProj).mul(lightView);

        sceneProgram.setUniform("uProjection", proj);
        sceneProgram.setUniform("uView", view);
        sceneProgram.setUniform("uLightSpaceMatrix", lightSpace);

        sceneProgram.setUniform("uViewPos", camera.getPosition());
        sceneProgram.setUniform("uLight.position", light.position);
        sceneProgram.setUniform("uLight.color", light.color);
        sceneProgram.setUniform("uLight.intensity", light.intensity);

        sceneProgram.setUniform("uMaterial.diffuseColor", material.diffuseColor);
        sceneProgram.setUniform("uMaterial.specularColor", material.specularColor);
        sceneProgram.setUniform("uMaterial.shininess", material.shininess);

        sceneProgram.setUniform("uUseLighting", useLighting);
        sceneProgram.setUniform("uUseMaterial", useMaterial);
        sceneProgram.setUniform("uUseShadow", useShadow);

        glActiveTexture(GL_TEXTURE1);
        glBindTexture(GL_TEXTURE_2D, shadowMapTex);
        sceneProgram.setUniform("uShadowMap", 1);

        Matrix4f model = new Matrix4f().identity()
                .translate(0, -1, 0);
        sceneProgram.setUniform("uModel", model);
        planeMesh.render();

        model.identity().translate(0, 0, 0);
        sceneProgram.setUniform("uModel", model);
        cubeMesh.render();

        sceneProgram.unbind();
    }

    private void cleanup() {
        cubeMesh.cleanup();
        planeMesh.cleanup();
        sceneProgram.cleanup();
        depthProgram.cleanup();

        glDeleteFramebuffers(shadowMapFBO);
        glDeleteTextures(shadowMapTex);

        glfwDestroyWindow(window);
        glfwTerminate();
    }
}
