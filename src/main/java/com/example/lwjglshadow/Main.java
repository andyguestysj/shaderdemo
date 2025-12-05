package com.example.lwjglshadow;

import java.io.IOException;
import java.nio.IntBuffer;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import static org.lwjgl.glfw.GLFW.GLFW_CONTEXT_VERSION_MAJOR;
import static org.lwjgl.glfw.GLFW.GLFW_CONTEXT_VERSION_MINOR;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_1;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_2;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_3;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_4;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_A;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_C;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_D;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_H;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_L;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_LEFT;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_M;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_S;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_T;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_W;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_P;
import static org.lwjgl.glfw.GLFW.GLFW_OPENGL_CORE_PROFILE;
import static org.lwjgl.glfw.GLFW.GLFW_OPENGL_FORWARD_COMPAT;
import static org.lwjgl.glfw.GLFW.GLFW_OPENGL_PROFILE;
import static org.lwjgl.glfw.GLFW.GLFW_PRESS;
import static org.lwjgl.glfw.GLFW.GLFW_TRUE;
import static org.lwjgl.glfw.GLFW.glfwCreateWindow;
import static org.lwjgl.glfw.GLFW.glfwDestroyWindow;
import static org.lwjgl.glfw.GLFW.glfwGetFramebufferSize;
import static org.lwjgl.glfw.GLFW.glfwGetKey;
import static org.lwjgl.glfw.GLFW.glfwGetTime;
import static org.lwjgl.glfw.GLFW.glfwInit;
import static org.lwjgl.glfw.GLFW.glfwMakeContextCurrent;
import static org.lwjgl.glfw.GLFW.glfwPollEvents;
import static org.lwjgl.glfw.GLFW.glfwSetWindowShouldClose;
import static org.lwjgl.glfw.GLFW.glfwSetWindowTitle;
import static org.lwjgl.glfw.GLFW.glfwShowWindow;
import static org.lwjgl.glfw.GLFW.glfwSwapBuffers;
import static org.lwjgl.glfw.GLFW.glfwSwapInterval;
import static org.lwjgl.glfw.GLFW.glfwTerminate;
import static org.lwjgl.glfw.GLFW.glfwWindowHint;
import static org.lwjgl.glfw.GLFW.glfwWindowShouldClose;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.opengl.GL;
import static org.lwjgl.opengl.GL11.GL_BACK;
import static org.lwjgl.opengl.GL11.GL_COLOR_BUFFER_BIT;
import static org.lwjgl.opengl.GL11.GL_CULL_FACE;
import static org.lwjgl.opengl.GL11.GL_DEPTH_BUFFER_BIT;
import static org.lwjgl.opengl.GL11.GL_DEPTH_COMPONENT;
import static org.lwjgl.opengl.GL11.GL_DEPTH_TEST;
import static org.lwjgl.opengl.GL11.GL_FLOAT;
import static org.lwjgl.opengl.GL11.GL_LINEAR;
import static org.lwjgl.opengl.GL11.GL_NONE;
import static org.lwjgl.opengl.GL11.GL_TEXTURE_2D;
import static org.lwjgl.opengl.GL11.GL_TEXTURE_BORDER_COLOR;
import static org.lwjgl.opengl.GL11.GL_TEXTURE_MAG_FILTER;
import static org.lwjgl.opengl.GL11.GL_TEXTURE_MIN_FILTER;
import static org.lwjgl.opengl.GL11.GL_TEXTURE_WRAP_S;
import static org.lwjgl.opengl.GL11.GL_TEXTURE_WRAP_T;
import static org.lwjgl.opengl.GL11.GL_TRIANGLE_STRIP;
import static org.lwjgl.opengl.GL11.glBindTexture;
import static org.lwjgl.opengl.GL11.glClear;
import static org.lwjgl.opengl.GL11.glClearColor;
import static org.lwjgl.opengl.GL11.glCullFace;
import static org.lwjgl.opengl.GL11.glDeleteTextures;
import static org.lwjgl.opengl.GL11.glDisable;
import static org.lwjgl.opengl.GL11.glDrawArrays;
import static org.lwjgl.opengl.GL11.glDrawBuffer;
import static org.lwjgl.opengl.GL11.glEnable;
import static org.lwjgl.opengl.GL11.glGenTextures;
import static org.lwjgl.opengl.GL11.glIsEnabled;
import static org.lwjgl.opengl.GL11.glReadBuffer;
import static org.lwjgl.opengl.GL11.glTexImage2D;
import static org.lwjgl.opengl.GL11.glTexParameterfv;
import static org.lwjgl.opengl.GL11.glTexParameteri;
import static org.lwjgl.opengl.GL11.glViewport;
import static org.lwjgl.opengl.GL13.GL_CLAMP_TO_BORDER;
import static org.lwjgl.opengl.GL13.GL_TEXTURE0;
import static org.lwjgl.opengl.GL13.GL_TEXTURE1;
import static org.lwjgl.opengl.GL13.glActiveTexture;
import static org.lwjgl.opengl.GL15.GL_ARRAY_BUFFER;
import static org.lwjgl.opengl.GL15.GL_STATIC_DRAW;
import static org.lwjgl.opengl.GL15.glBindBuffer;
import static org.lwjgl.opengl.GL15.glBufferData;
import static org.lwjgl.opengl.GL15.glGenBuffers;
import static org.lwjgl.opengl.GL20.glEnableVertexAttribArray;
import static org.lwjgl.opengl.GL20.glVertexAttribPointer;
import static org.lwjgl.opengl.GL30.GL_DEPTH_ATTACHMENT;
import static org.lwjgl.opengl.GL30.GL_FRAMEBUFFER;
import static org.lwjgl.opengl.GL30.GL_FRAMEBUFFER_COMPLETE;
import static org.lwjgl.opengl.GL30.glBindFramebuffer;
import static org.lwjgl.opengl.GL30.glBindVertexArray;
import static org.lwjgl.opengl.GL30.glCheckFramebufferStatus;
import static org.lwjgl.opengl.GL30.glDeleteFramebuffers;
import static org.lwjgl.opengl.GL30.glFramebufferTexture2D;
import static org.lwjgl.opengl.GL30.glGenFramebuffers;
import static org.lwjgl.opengl.GL30.glGenVertexArrays;
import org.lwjgl.system.MemoryStack;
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
    private ShaderProgram lineProgram;

    private Mesh cubeMesh;
    private Mesh planeMesh;
    private Mesh sphereMesh;
    private Mesh lightMesh;
    private Mesh lineMesh;
    private Camera camera;
    private Light light;
    private Material materialMetal;
    private Material materialPlastic;
    private Material materialSphere;
    private Material materialLight;

    private boolean useLighting = true;
    private boolean useMaterial = true;
    private boolean useShadow = true;

    // 0 = original Blinn-Phong, 1 = PBR
    private int shadingMode = 0;

    private boolean lastL, lastM, lastH, lastP;

    private final Matrix4f lightView = new Matrix4f();
    private final Matrix4f lightProj = new Matrix4f();

    private boolean useCull = false;
    private boolean lastC;

    // Light type enum-like constants
    private static final int LIGHT_AMBIENT     = 0;
    private static final int LIGHT_DIRECTIONAL = 1;
    private static final int LIGHT_POINT       = 2;
    private static final int LIGHT_SPOT        = 3;

    private int lightType = LIGHT_DIRECTIONAL; // default

    // Debug: show shadow map in corner
    private boolean showShadowMapDebug = false;
    private boolean lastT = false;

    // Quad to render the shadow map
    private int debugQuadVao;
    private int debugQuadVbo;

    // Shader to display the depth texture
    private ShaderProgram shadowDebugProgram;
    private ShaderProgram highlightDebugProgram;
    private ShaderProgram currentProgram;

    
    private final float lightY = 2.0f;    
    private final float lightRadius = 6.0f;

    private final float sphereX = -2.0f;
    private final float sphereY = -0.5f;;
    private final float sphereZ = 2.0f;
    

    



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
        updateWindowTitle();

        GL.createCapabilities();

        glEnable(GL_DEPTH_TEST);
        glEnable(GL_CULL_FACE);
        glCullFace(GL_BACK);

   

        createShadowMapFBO();

        try {
            sceneProgram = new ShaderProgram(
                    "/shaders/scene.vert",
                    "/shaders/scene.frag"
            );
            depthProgram = new ShaderProgram(
                    "/shaders/depth.vert",
                    "/shaders/depth.frag"
            );
            // NEW: shadow debug shader
            shadowDebugProgram = new ShaderProgram(
                    "/shaders/shadow_debug.vert",
                    "/shaders/shadow_debug.frag"
            );
            // NEW: highlight debug shader
            highlightDebugProgram = new ShaderProgram(
                    "/shaders/highlight_debug.vert",
                    "/shaders/highlight_debug.frag"
            );
            // NEW: line shader
            lineProgram = new ShaderProgram(
                    "/shaders/line.vert",
                    "/shaders/line.frag"
            );

        } catch (IOException e) {
            throw new RuntimeException(e);
        }


        cubeMesh = Mesh.createCube();
        planeMesh = Mesh.createPlane(10.0f);
        sphereMesh = Mesh.createSphere(0.5f, 32, 32);
        lightMesh = Mesh.createSphere(0.2f, 32, 32);
        lineMesh = Mesh.createDirectedLine(new Vector3f(lightRadius, lightY, 0f), new Vector3f(0, 0, 0));

        createShadowDebugQuad();

        camera = new Camera(
                new Vector3f(0, 2, 6),
                (float) Math.toRadians(70.0f),
                (float) width / height,
                0.1f,
                100.0f
        );

        light = new Light(
                new Vector3f(lightRadius, lightY, 0f),
                new Vector3f(0f, 0f, 0f),
                new Vector3f(1.0f, 1.0f, 1.0f),
                1.0f
        );

        materialMetal = new Material(
                new Vector3f(0.8f, 0.15f, 0.15f),
                new Vector3f(1.0f, 1.0f, 1.0f),                
                64.0f
        );

        materialPlastic = new Material(
                new Vector3f(0.3f, 0.6f, 0.9f),
                new Vector3f(0.8f, 0.8f, 0.8f),
                16.0f
        );
        materialSphere = new Material(
                new Vector3f(0.0f, 1.0f, 0.0f),
                new Vector3f(1.0f, 1.0f, 1.0f),
                32.0f
        );

        materialLight = new Material(
                new Vector3f(1f, 1f, 0.0f),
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

            light.position.x = (float) Math.sin(currentTime * 0.5f) * lightRadius;
            light.position.z = (float) Math.cos(currentTime * 0.5f) * lightRadius;
            lightView.setLookAt(
                    light.position,
                    new Vector3f(0, 0, 0),
                    new Vector3f(0, 1, 0)
            );
            light.updateLight();
            

            Vector3f start, end;

            start = new Vector3f(light.position);
            end   = new Vector3f(0, 0, 0); // cube centre

            lineMesh.updateLine(start, end);

            renderDepthPass();
            renderScenePass();

            if (showShadowMapDebug) {
               renderShadowMapDebug();
        }

            glfwSwapBuffers(window);
        }
    }

    private void handleInput(float delta) {
        // Light type selection
        boolean changedLightType = false;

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

        if (glfwGetKey(window, GLFW_KEY_1) == GLFW_PRESS) {
            if (lightType != LIGHT_AMBIENT) {
                lightType = LIGHT_AMBIENT;
                changedLightType = true;
            }
        }
        if (glfwGetKey(window, GLFW_KEY_2) == GLFW_PRESS) {
            if (lightType != LIGHT_DIRECTIONAL) {
                lightType = LIGHT_DIRECTIONAL;
                changedLightType = true;
            }
        }
        if (glfwGetKey(window, GLFW_KEY_3) == GLFW_PRESS) {
            if (lightType != LIGHT_POINT) {
                lightType = LIGHT_POINT;
                changedLightType = true;
            }
        }
        if (glfwGetKey(window, GLFW_KEY_4) == GLFW_PRESS) {
            if (lightType != LIGHT_SPOT) {
                lightType = LIGHT_SPOT;
                changedLightType = true;
            }
        }

        if (changedLightType) {
            updateWindowTitle();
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
        boolean cNow = glfwGetKey(window, GLFW_KEY_C) == GLFW_PRESS;
        boolean tNow = glfwGetKey(window, GLFW_KEY_T) == GLFW_PRESS;
        boolean pNow = glfwGetKey(window, GLFW_KEY_P) == GLFW_PRESS;

        if (lNow && !lastL) useLighting = !useLighting;
        if (mNow && !lastM) useMaterial = !useMaterial;
        if (hNow && !lastH) useShadow = !useShadow;
        if (cNow && !lastC) useCull = !useCull;
        if (tNow && !lastT) showShadowMapDebug = !showShadowMapDebug;
        if (pNow && !lastP) {
            shadingMode = (shadingMode == 0) ? 1 : 0;
            updateWindowTitle();
        }

        lastL = lNow;
        lastM = mNow;
        lastH = hNow;
        lastC = cNow;
        lastT = tNow;
        lastP = pNow;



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

        model.identity().translate(sphereX, sphereY, sphereZ);
        depthProgram.setUniform("uModel", model);
        sphereMesh.render();


        depthProgram.unbind();
        glBindFramebuffer(GL_FRAMEBUFFER, 0);
    }

private void renderScenePass() {
    
    currentProgram = sceneProgram;

    glViewport(0, 0, width, height);
    glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
    glClearColor(0.1f, 0.1f, 0.15f, 1.0f);

    // Depth test ON again
    glEnable(GL_DEPTH_TEST);

    // Cull toggle if you kept it
    if (useCull) {
        glEnable(GL_CULL_FACE);
        glCullFace(GL_BACK);
    } else {
        glDisable(GL_CULL_FACE);
    }

    currentProgram.bind();

    Matrix4f proj = camera.getProjectionMatrix();
    Matrix4f view = camera.getViewMatrix();
    Matrix4f lightSpace = new Matrix4f(lightProj).mul(lightView);

    currentProgram.setUniform("uProjection", proj);
    currentProgram.setUniform("uView", view);
    currentProgram.setUniform("uLightSpaceMatrix", lightSpace);

    currentProgram.setUniform("uViewPos", camera.getPosition());

    // Light parameters
    currentProgram.setUniform("uLightPos", light.position);
    currentProgram.setUniform("uLightColor", light.color);
    currentProgram.setUniform("uLightIntensity", light.intensity);
    currentProgram.setUniform("uLightDir", light.direction);
    currentProgram.setUniform("uLightAtten",
            new org.joml.Vector3f(light.constant, light.linear, light.quadratic));
    currentProgram.setUniform("uSpotCutoff",
            new org.joml.Vector3f(light.innerCutoff, light.outerCutoff, 0.0f));

    // Light type enum
    currentProgram.setUniform("uLightType", lightType);

    // Material
    currentProgram.setUniform("uMatDiffuse", materialPlastic.diffuseColor);
    currentProgram.setUniform("uMatSpecular", materialPlastic.specularColor);
    currentProgram.setUniform("uMatShininess", materialPlastic.shininess);

    // PBR parameters (simple constants for now)
    currentProgram.setUniform("uShadingMode", shadingMode);
    currentProgram.setUniform("uPbrMetallic", 0.7f);   // tweak in code if you like
    currentProgram.setUniform("uPbrRoughness", 0.35f);  // tweak for rough/smooth
    currentProgram.setUniform("uPbrAo", 1.0f);

    // Toggles
    currentProgram.setUniform("uUseLighting", useLighting);
    currentProgram.setUniform("uUseMaterial", useMaterial);
    currentProgram.setUniform("uUseShadow", useShadow);

    // Shadow map
    glActiveTexture(GL_TEXTURE1);
    glBindTexture(GL_TEXTURE_2D, shadowMapTex);
    currentProgram.setUniform("uShadowMap", 1);


    // Plane
    Matrix4f model = new Matrix4f().identity().translate(0, -1, 0);
    currentProgram.setUniform("uModel", model);
    planeMesh.render();

    // Cube
    currentProgram.setUniform("uMatDiffuse", materialPlastic.diffuseColor);
    currentProgram.setUniform("uMatSpecular", materialPlastic.specularColor);
    currentProgram.setUniform("uMatShininess", materialPlastic.shininess);
    
    model.identity().translate(0, 0, 0);
    currentProgram.setUniform("uModel", model);
    cubeMesh.render();

    // Sphere
    currentProgram.setUniform("uMatDiffuse", materialMetal.diffuseColor);
    currentProgram.setUniform("uMatSpecular", materialMetal.specularColor);
    currentProgram.setUniform("uMatShininess", materialMetal.shininess);
    
    model.identity().translate(sphereX, sphereY, sphereZ);
    currentProgram.setUniform("uModel", model);
    sphereMesh.render();

    // Light
    if (lightType != LIGHT_AMBIENT){
        currentProgram.setUniform("uMatDiffuse", materialLight.diffuseColor);
        currentProgram.setUniform("uMatSpecular", materialLight.specularColor);
        currentProgram.setUniform("uMatShininess", materialLight.shininess);
     
        if (lightType != LIGHT_DIRECTIONAL) {

            model.identity().translate(light.position.x, light.position.y, light.position.z);
            currentProgram.setUniform("uModel", model);
            lightMesh.render();
        }

        if (lightType != LIGHT_POINT){
            
            lineProgram.bind();
            lineProgram.setUniform("uUseLighting", false);
            lineProgram.setUniform("uView", view);
            lineProgram.setUniform("uProjection", proj);
            lineProgram.setUniform("uModel", new Matrix4f().identity());
            lineProgram.setUniform("uColor", new Vector3f(0.3f, 0.3f, 0.0f));        
             
        
            glDisable(GL_DEPTH_TEST);

            lineMesh.render();  

            if (lightType == LIGHT_DIRECTIONAL){
                for (int x = -3; x <= 3; x+=2){
                    for (int y = -3; y <= 3; y+=2){
                        
                        model.identity().translate(x,y,0f);
                        lineProgram.setUniform("uModel", model);
                        lineMesh.render();
                    
                    }
                }
            }

            glEnable(GL_DEPTH_TEST);
        }
        
    }

    currentProgram.unbind();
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

    private void createShadowDebugQuad() {
    // Fullscreen quad in NDC (we'll restrict it with glViewport)
    float[] quadVerts = {
            // pos      // uv
            -1f, -1f,   0f, 0f,
             1f, -1f,   1f, 0f,
            -1f,  1f,   0f, 1f,
             1f,  1f,   1f, 1f
    };

    debugQuadVao = glGenVertexArrays();
    debugQuadVbo = glGenBuffers();

    glBindVertexArray(debugQuadVao);
    glBindBuffer(GL_ARRAY_BUFFER, debugQuadVbo);

    java.nio.FloatBuffer fb = org.lwjgl.system.MemoryUtil.memAllocFloat(quadVerts.length);
    fb.put(quadVerts).flip();
    glBufferData(GL_ARRAY_BUFFER, fb, GL_STATIC_DRAW);
    org.lwjgl.system.MemoryUtil.memFree(fb);

    int stride = 4 * Float.BYTES;
    // position (x, y)
    glVertexAttribPointer(0, 2, GL_FLOAT, false, stride, 0L);
    glEnableVertexAttribArray(0);
    // uv (u, v)
    glVertexAttribPointer(1, 2, GL_FLOAT, false, stride, 2L * Float.BYTES);
    glEnableVertexAttribArray(1);

    glBindVertexArray(0);
}

private void renderShadowMapDebug() {
    // Save current viewport (optional if you want to be pedantic)
    // For simplicity we just set it and then restore full viewport.

    // Draw in bottom-right corner: 1/4 width, 1/4 height
    int debugWidth = width / 4;
    int debugHeight = height / 4;
    glViewport(width - debugWidth, 0, debugWidth, debugHeight);

    // We don't need depth for this 2D quad
    boolean depthWasEnabled = glIsEnabled(GL_DEPTH_TEST);
    glDisable(GL_DEPTH_TEST);

    shadowDebugProgram.bind();

    // Bind the shadow map texture to unit 0 for display
    glActiveTexture(GL_TEXTURE0);
    glBindTexture(GL_TEXTURE_2D, shadowMapTex);
    shadowDebugProgram.setUniform("uShadowMap", 0);

    glBindVertexArray(debugQuadVao);
    glDrawArrays(GL_TRIANGLE_STRIP, 0, 4);
    glBindVertexArray(0);

    shadowDebugProgram.unbind();

    // Restore depth + viewport for next frame
    if (depthWasEnabled) {
        glEnable(GL_DEPTH_TEST);
    }
    glViewport(0, 0, width, height);
}

private String getLightTypeName() {
    return switch (lightType) {
        case LIGHT_AMBIENT     -> "Ambient only";
        case LIGHT_DIRECTIONAL -> "Directional";
        case LIGHT_POINT       -> "Point";
        case LIGHT_SPOT        -> "Spot";
        default                -> "Unknown";
    };
}

private void updateWindowTitle() {
    String lightName = getLightTypeName();
    String shadingName = (shadingMode == 0) ? "Blinn-Phong" : "PBR";

    String title = "LWJGL Shadow Demo  -  Light: " + lightName
            + "  | Shading: " + shadingName
            + "  | Keys [1 Ambient, 2 Directional, 3 Point, 4 Spot] Lights, [P] Shader Mode, Toggle [L]ighting: " + (useLighting ? "ON" : "OFF")
            + ", [M]aterial: " + (useMaterial ? "ON" : "OFF")
            + ", S[h]adow: " + (useShadow ? "ON" : "OFF")
            + ", [C]ull: " + (useCull ? "ON" : "OFF")
            + ", Shadow Map [T]exture: " + (showShadowMapDebug ? "ON" : "OFF");
    glfwSetWindowTitle(window, title);
}




}
