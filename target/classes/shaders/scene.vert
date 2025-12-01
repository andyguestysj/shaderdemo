#version 330 core

// Vertex attributes
layout(location = 0) in vec3 aPosition;
layout(location = 1) in vec3 aNormal;

// Varyings to fragment shader
out vec3 vWorldPos;
out vec3 vNormal;
out vec4 vLightSpacePos;

// Matrices
uniform mat4 uModel;
uniform mat4 uView;
uniform mat4 uProjection;
uniform mat4 uLightSpaceMatrix; // lightVP * model, or lightVP with worldPos

void main()
{
    // World-space position
    vec4 worldPos = uModel * vec4(aPosition, 1.0);
    vWorldPos = worldPos.xyz;

    // World-space normal (normal matrix)
    mat3 normalMatrix = transpose(inverse(mat3(uModel)));
    vNormal = normalize(normalMatrix * aNormal);

    // Position in light clip space for shadow mapping
    vLightSpacePos = uLightSpaceMatrix * worldPos;

    // Final clip-space position for main camera
    gl_Position = uProjection * uView * worldPos;
}
