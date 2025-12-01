#version 330 core
in vec3 vWorldPos;
in vec3 vNormal;

out vec4 FragColor;

uniform vec3 uViewPos;     // camera position in world space
uniform vec3 uLightPos;    // light position in world space
uniform vec3 uLightColor;  // e.g. vec3(1.0)
uniform float uLightIntensity; // e.g. 1.0

void main() {
    vec3 N = normalize(vNormal);
    vec3 V = normalize(uViewPos - vWorldPos);
    vec3 L = normalize(uLightPos - vWorldPos);

    // diffuse
    float diff = max(dot(N, L), 0.0);
    vec3 diffuse = diff * vec3(0.2, 0.2, 0.8); // blue-ish

    // Phong specular
    vec3 R = reflect(-L, N);
    float specAngle = max(dot(V, R), 0.0);
    float shininess = 32.0;
    float spec = pow(specAngle, shininess);
    vec3 specular = spec * vec3(1.0); // white highlight

    // modest ambient
    vec3 ambient = vec3(0.05, 0.05, 0.1);

    vec3 color = (ambient + diffuse + specular) * uLightColor * uLightIntensity;
    FragColor = vec4(color, 1.0);
}
