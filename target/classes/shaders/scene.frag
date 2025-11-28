#version 330 core

struct Light {
    vec3 position;
    vec3 color;
    float intensity;
};

struct Material {
    vec3 diffuseColor;
    vec3 specularColor;
    float shininess;
};

in vec3 vWorldPos;
in vec3 vNormal;
in vec4 vLightSpacePos;

out vec4 FragColor;

uniform vec3 uViewPos;
uniform Light uLight;
uniform Material uMaterial;

uniform sampler2D uShadowMap;

uniform bool uUseLighting;
uniform bool uUseMaterial;
uniform bool uUseShadow;

float calculateShadow(vec4 lightSpacePos) {
    vec3 projCoords = lightSpacePos.xyz / lightSpacePos.w;
    projCoords = projCoords * 0.5 + 0.5;

    if (projCoords.z > 1.0) {
        return 0.0;
    }

    float bias = 0.005;
    float shadow = 0.0;
    vec2 texelSize = 1.0 / textureSize(uShadowMap, 0);

    for (int x = -1; x <= 1; x++) {
        for (int y = -1; y <= 1; y++) {
            float pcfDepth = texture(uShadowMap, projCoords.xy + vec2(x, y) * texelSize).r;
            shadow += (projCoords.z - bias > pcfDepth ? 1.0 : 0.0);
        }
    }

    shadow /= 9.0;
    return shadow;
}

void main() {
    vec3 baseDiffuse = uUseMaterial ? uMaterial.diffuseColor : vec3(1.0);
    vec3 baseSpecular = uUseMaterial ? uMaterial.specularColor : vec3(0.5);
    float shininess = uUseMaterial ? uMaterial.shininess : 16.0;

    vec3 normal = normalize(vNormal);
    vec3 lightDir = normalize(uLight.position - vWorldPos);
    vec3 viewDir = normalize(uViewPos - vWorldPos);
    vec3 halfDir = normalize(lightDir + viewDir);

    float diff = max(dot(normal, lightDir), 0.0);
    float spec = pow(max(dot(normal, halfDir), 0.0), shininess);

    float shadow = uUseShadow ? calculateShadow(vLightSpacePos) : 0.0;

    vec3 ambient = 0.1 * baseDiffuse;
    vec3 diffuse = diff * baseDiffuse * uLight.color * uLight.intensity;
    vec3 specular = spec * baseSpecular * uLight.color * uLight.intensity;

    vec3 color;
    if (uUseLighting) {
        color = ambient + (1.0 - shadow) * (diffuse + specular);
    } else {
        color = baseDiffuse;
    }

    FragColor = vec4(color, 1.0);
}
