package com.example.lwjglshadow;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;

import static org.lwjgl.opengl.GL11.GL_FLOAT;
import static org.lwjgl.opengl.GL11.GL_LINES;
import static org.lwjgl.opengl.GL11.GL_TRIANGLES;
import static org.lwjgl.opengl.GL11.GL_UNSIGNED_INT;
import static org.lwjgl.opengl.GL11.glDrawElements;
import static org.lwjgl.opengl.GL15.GL_ARRAY_BUFFER;
import static org.lwjgl.opengl.GL15.GL_ELEMENT_ARRAY_BUFFER;
import static org.lwjgl.opengl.GL15.GL_STATIC_DRAW;
import static org.lwjgl.opengl.GL15.glBindBuffer;
import static org.lwjgl.opengl.GL15.glBufferData;
import static org.lwjgl.opengl.GL15.glBufferSubData;
import static org.lwjgl.opengl.GL15.glDeleteBuffers;
import static org.lwjgl.opengl.GL15.glGenBuffers;
import static org.lwjgl.opengl.GL20.glEnableVertexAttribArray;
import static org.lwjgl.opengl.GL20.glVertexAttribPointer;
import static org.lwjgl.opengl.GL30.glBindVertexArray;
import static org.lwjgl.opengl.GL30.glDeleteVertexArrays;
import static org.lwjgl.opengl.GL30.glGenVertexArrays;

import org.joml.Vector3f;
import org.lwjgl.system.MemoryUtil;

public class Mesh {

    private final int vao;
    private final int vbo;
    private final int ebo;
    private final int vertexCount;
    public int primitiveType = GL_TRIANGLES;

    private Mesh(float[] vertices, int[] indices) {
        vertexCount = indices.length;

        vao = glGenVertexArrays();
        glBindVertexArray(vao);

        vbo = glGenBuffers();
        glBindBuffer(GL_ARRAY_BUFFER, vbo);

        FloatBuffer vb = MemoryUtil.memAllocFloat(vertices.length);
        vb.put(vertices).flip();
        glBufferData(GL_ARRAY_BUFFER, vb, GL_STATIC_DRAW);
        MemoryUtil.memFree(vb);

        ebo = glGenBuffers();
        glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, ebo);
        IntBuffer ib = MemoryUtil.memAllocInt(indices.length);
        ib.put(indices).flip();
        glBufferData(GL_ELEMENT_ARRAY_BUFFER, ib, GL_STATIC_DRAW);
        MemoryUtil.memFree(ib);

        int stride = 6 * Float.BYTES;
        glVertexAttribPointer(0, 3, GL_FLOAT, false, stride, 0);
        glEnableVertexAttribArray(0);
        glVertexAttribPointer(1, 3, GL_FLOAT, false, stride, 3L * Float.BYTES);
        glEnableVertexAttribArray(1);

        glBindVertexArray(0);
    }

    public static Mesh createCube() {
        float[] vertices = {
                // pos              // normal
                // front
                -1, -1,  1,         0, 0, 1,
                 1, -1,  1,         0, 0, 1,
                 1,  1,  1,         0, 0, 1,
                -1,  1,  1,         0, 0, 1,
                // back
                -1, -1, -1,         0, 0,-1,
                 1, -1, -1,         0, 0,-1,
                 1,  1, -1,         0, 0,-1,
                -1,  1, -1,         0, 0,-1,
                // left
                -1, -1, -1,        -1, 0, 0,
                -1, -1,  1,        -1, 0, 0,
                -1,  1,  1,        -1, 0, 0,
                -1,  1, -1,        -1, 0, 0,
                // right
                 1, -1, -1,         1, 0, 0,
                 1, -1,  1,         1, 0, 0,
                 1,  1,  1,         1, 0, 0,
                 1,  1, -1,         1, 0, 0,
                // bottom
                -1, -1, -1,         0,-1, 0,
                 1, -1, -1,         0,-1, 0,
                 1, -1,  1,         0,-1, 0,
                -1, -1,  1,         0,-1, 0,
                // top
                -1,  1, -1,         0, 1, 0,
                 1,  1, -1,         0, 1, 0,
                 1,  1,  1,         0, 1, 0,
                -1,  1,  1,         0, 1, 0
        };

        int[] indices = {
                0,1,2, 2,3,0,
                4,5,6, 6,7,4,
                8,9,10, 10,11,8,
                12,13,14, 14,15,12,
                16,17,18, 18,19,16,
                20,21,22, 22,23,20
        };

        return new Mesh(vertices, indices);
    }

public static Mesh createPlane(float size) {
    float hs = size * 0.5f;

    // Reordered so that from above (looking down -Y), the triangles are CCW.
    float[] vertices = {
        // position        // normal (up)
        -hs, 0,  hs,   0, 1, 0,   // 0
         hs, 0,  hs,   0, 1, 0,   // 1
         hs, 0, -hs,   0, 1, 0,   // 2
        -hs, 0, -hs,   0, 1, 0    // 3
    };

    int[] indices = {
        0, 1, 2,
        2, 3, 0
    };

    return new Mesh(vertices, indices);
}


public static Mesh createSphere(float radius, int slices, int stacks) {
    // slices = around Y axis (longitude)
    // stacks = from top (north pole) to bottom (south pole) (latitude)

    int numVerts = (slices + 1) * (stacks + 1);
    int numIndices = slices * stacks * 6; // 2 triangles per quad, 3 indices each

    // 6 floats per vertex: position (3) + normal (3)
    float[] vertices = new float[numVerts * 6];
    int[] indices = new int[numIndices];

    int v = 0;

    for (int i = 0; i <= stacks; i++) {
        float vFrac = (float) i / (float) stacks;       // 0..1
        float phi = (float) (vFrac * Math.PI);          // 0..PI

        float cosPhi = (float) Math.cos(phi);
        float sinPhi = (float) Math.sin(phi);

        for (int j = 0; j <= slices; j++) {
            float uFrac = (float) j / (float) slices;   // 0..1
            float theta = (float) (uFrac * Math.PI * 2.0); // 0..2PI

            float cosTheta = (float) Math.cos(theta);
            float sinTheta = (float) Math.sin(theta);

            // Parametric sphere, Y up:
            // x = r * sin(phi) * cos(theta)
            // y = r * cos(phi)
            // z = r * sin(phi) * sin(theta)
            float x = radius * sinPhi * cosTheta;
            float y = radius * cosPhi;
            float z = radius * sinPhi * sinTheta;

            // Normal = position normalized (for a perfect sphere)
            float nx = x / radius;
            float ny = y / radius;
            float nz = z / radius;

            vertices[v++] = x;
            vertices[v++] = y;
            vertices[v++] = z;
            vertices[v++] = nx;
            vertices[v++] = ny;
            vertices[v++] = nz;
        }
    }

    int idx = 0;
    for (int i = 0; i < stacks; i++) {
        for (int j = 0; j < slices; j++) {
            int row1 = i * (slices + 1);
            int row2 = (i + 1) * (slices + 1);

            int a = row1 + j;
            int b = row1 + j + 1;
            int c = row2 + j;
            int d = row2 + j + 1;

            // Two triangles per quad, CCW when viewed from outside:
            // (a, c, b) and (b, c, d)
            indices[idx++] = a;
            indices[idx++] = c;
            indices[idx++] = b;

            indices[idx++] = b;
            indices[idx++] = c;
            indices[idx++] = d;
        }
    }

    return new Mesh(vertices, indices);
}

public static Mesh createLine(Vector3f start, Vector3f end) {
    // 2 vertices, each has position (3) + normal (3) = 6 floats
    float[] vertices = new float[] {
        // start point
        start.x, start.y, start.z,   0.0f, 0.0f, 1.0f,  // dummy normal
        // end point
        end.x,   end.y,   end.z,     0.0f, 0.0f, 1.0f   // dummy normal
    };

    // Two vertices: 0 and 1
    int[] indices = new int[] { 0, 1 };

    Mesh line = new Mesh(vertices, indices);

    // Make sure this mesh draws as a line
    line.primitiveType = GL_LINES;

    return line;
}



    public void render() {
        glBindVertexArray(vao);
        glDrawElements(primitiveType, vertexCount, GL_UNSIGNED_INT, 0);
        glBindVertexArray(0);
    }

    public void cleanup() {
        glDeleteBuffers(vbo);
        glDeleteBuffers(ebo);
        glDeleteVertexArrays(vao);
    }

public void updateLine(Vector3f start, Vector3f end) {
    float[] vertices = new float[] {
        start.x, start.y, start.z, 0.0f, 0.0f, 1.0f,
        end.x,   end.y,   end.z,   0.0f, 0.0f, 1.0f
    };

    glBindBuffer(GL_ARRAY_BUFFER, vbo);
    glBufferSubData(GL_ARRAY_BUFFER, 0, vertices);
    glBindBuffer(GL_ARRAY_BUFFER, 0);
}


}
