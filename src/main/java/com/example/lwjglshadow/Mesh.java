package com.example.lwjglshadow;

import org.lwjgl.system.MemoryUtil;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;

import static org.lwjgl.opengl.GL15.*;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL30.*;

public class Mesh {

    private final int vao;
    private final int vbo;
    private final int ebo;
    private final int vertexCount;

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
        float[] vertices = {
                -hs, 0, -hs,   0,1,0,
                 hs, 0, -hs,   0,1,0,
                 hs, 0,  hs,   0,1,0,
                -hs, 0,  hs,   0,1,0
        };
        int[] indices = { 0,1,2, 2,3,0 };
        return new Mesh(vertices, indices);
    }

    public void render() {
        glBindVertexArray(vao);
        glDrawElements(GL_TRIANGLES, vertexCount, GL_UNSIGNED_INT, 0);
        glBindVertexArray(0);
    }

    public void cleanup() {
        glDeleteBuffers(vbo);
        glDeleteBuffers(ebo);
        glDeleteVertexArrays(vao);
    }
}
