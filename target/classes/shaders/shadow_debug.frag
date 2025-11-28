#version 330 core

in vec2 vUV;
out vec4 FragColor;

uniform sampler2D uShadowMap;

void main() {
    float d = texture(uShadowMap, vUV).r;
    d = pow(d, 0.5); // gamma tweak
    FragColor = vec4(vec3(d), 1.0);
}
