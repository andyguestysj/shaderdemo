#version 330 core

in vec3 vWorldPos;
in vec3 vNormal;
in vec4 vLightSpacePos;

out vec4 FragColor;

// View / lighting inputs
uniform vec3 uViewPos;

// Light parameters
uniform vec3  uLightPos;
uniform vec3  uLightColor;
uniform float uLightIntensity;

uniform vec3  uLightDir;     // xyz = direction
uniform vec3  uLightAtten;   // x=constant, y=linear, z=quadratic
uniform vec3  uSpotCutoff;   // x=inner cos, y=outer cos (z unused)

// Material parameters
uniform vec3  uMatDiffuse;
uniform vec3  uMatSpecular;
uniform float uMatShininess;

// Shadow map
uniform sampler2D uShadowMap;

// Toggles
uniform bool uUseLighting;
uniform bool uUseMaterial;
uniform bool uUseShadow;

// 0 = ambient only, 1 = directional, 2 = point, 3 = spot
uniform int uLightType;

// --------- PBR controls and parameters ---------
uniform int   uShadingMode;   // 0 = original Blinn-Phong, 1 = PBR

uniform float uPbrMetallic;
uniform float uPbrRoughness;
uniform float uPbrAo;

const float PI = 3.14159265359;

// ---------- Floor grid colour ----------
vec3 gridColor(vec2 worldXZ) {
    float scale = 1.0;
    vec2 p = worldXZ * scale;

    float cx = floor(p.x);
    float cz = floor(p.y);
    float checker = mod(cx + cz, 2.0);

    vec3 col1 = vec3(0.85);
    vec3 col2 = vec3(0.65);

    return mix(col1, col2, checker);
}

// ---------- Shadow (directional only, simple PCF) ----------
float calculateShadow(vec4 lightSpacePos) {
    vec3 projCoords = lightSpacePos.xyz / lightSpacePos.w;
    projCoords = projCoords * 0.5 + 0.5;

    // outside light frustum
    if (projCoords.z > 1.0) {
        return 0.0;
    }

    float bias = 0.005;
    float shadow = 0.0;
    vec2 texelSize = 1.0 / textureSize(uShadowMap, 0);

    // 3x3 PCF
    for (int x = -1; x <= 1; x++) {
        for (int y = -1; y <= 1; y++) {
            float pcfDepth = texture(uShadowMap,
                                     projCoords.xy + vec2(x, y) * texelSize).r;
            shadow += (projCoords.z - bias > pcfDepth ? 1.0 : 0.0);
        }
    }

    shadow /= 9.0;
    return shadow;
}

// ---------- PBR helper functions ----------

// GGX / Trowbridge-Reitz normal distribution function (NDF)
float DistributionGGX(vec3 N, vec3 H, float roughness)
{
    float a  = roughness * roughness;
    float a2 = a * a;

    float NdotH  = max(dot(N, H), 0.0);
    float NdotH2 = NdotH * NdotH;

    float denom = (NdotH2 * (a2 - 1.0) + 1.0);
    denom = denom * denom;              // note: no / PI here => brighter for demo

    return a2 / max(denom, 0.0000001);
}

// Geometry shadowing function (Schlick-GGX)
float GeometrySchlickGGX(float NdotV, float roughness)
{
    float r = (roughness + 1.0);
    float k = (r * r) / 8.0;

    float denom = NdotV * (1.0 - k) + k;
    return NdotV / max(denom, 0.0000001);
}

float GeometrySmith(vec3 N, vec3 V, vec3 L, float roughness)
{
    float NdotV = max(dot(N, V), 0.0);
    float NdotL = max(dot(N, L), 0.0);
    float ggx2  = GeometrySchlickGGX(NdotV, roughness);
    float ggx1  = GeometrySchlickGGX(NdotL, roughness);
    return ggx1 * ggx2;
}

// Fresnel term (Schlick)
vec3 fresnelSchlick(float cosTheta, vec3 F0)
{
    return F0 + (1.0 - F0) * pow(1.0 - cosTheta, 5.0);
}

void main() {
    bool isPlane = abs(vWorldPos.y + 1.0) < 0.01;

    vec3 baseDiffuse;
    if (isPlane) {
        baseDiffuse = gridColor(vWorldPos.xz);
    } else {
        baseDiffuse = uUseMaterial ? uMatDiffuse : vec3(1.0);
    }

    vec3 baseSpecular = uUseMaterial ? uMatSpecular : vec3(0.5);
    float shininess   = uUseMaterial ? uMatShininess : 16.0;

    vec3 normal  = normalize(vNormal);
    vec3 viewDir = normalize(uViewPos - vWorldPos);

    // If lighting is disabled, just show the base colour
    if (!uUseLighting) {
        FragColor = vec4(baseDiffuse, 1.0);
        return;
    }

    // ==========================
    // PBR branch (uShadingMode == 1)
    // Bright classroom version
    // ==========================
    if (uShadingMode == 1) {
        vec3  albedo    = baseDiffuse;
        float metallic  = clamp(uPbrMetallic,  0.0, 1.0);
        float roughness = clamp(uPbrRoughness, 0.04, 1.0);
        float ao        = clamp(uPbrAo,        0.0, 1.0);

        // For teaching you may want to force dielectric here:
        // metallic = 0.0;

        vec3 color = vec3(0.0);

        // Ambient: similar ballpark to Blinn-Phong's 0.3 * baseDiffuse
        vec3 ambient = 0.2 * albedo * ao;
        color += ambient;

        // Common F0
        vec3 F0 = mix(vec3(0.04), albedo, metallic);

        if (uLightType == 0) {
            // Ambient-only mode
            FragColor = vec4(color, 1.0);
            return;
        }
        else if (uLightType == 1) {
             // PBR DIRECTIONAL – using SAME N/V/L as working Blinn-Phong

            vec3 N = normalize(normal);
            vec3 V = normalize(uViewPos - vWorldPos);    // to camera
            vec3 L = normalize(uLightPos - vWorldPos);   // to light (same as debug)
            vec3 H = normalize(V + L);

            // --- PBR material parameters ---
            vec3  albedo    = baseDiffuse;
            float metallic  = clamp(uPbrMetallic,  0.0, 1.0);
            float roughness = clamp(uPbrRoughness, 0.04, 1.0);
            float ao        = clamp(uPbrAo,        0.0, 1.0);

            // For clarity while teaching, start as a dielectric:
            // metallic = 0.0;

            float NdotL = max(dot(N, L), 0.0);
            float NdotV = max(dot(N, V), 0.0);

            vec3 F0 = mix(vec3(0.04), albedo, metallic);

            float D = DistributionGGX(N, H, roughness);
            float G = GeometrySmith (N, V, L, roughness);
            vec3  F = fresnelSchlick(max(dot(H, V), 0.0), F0);

            vec3 kS = F;
            vec3 kD = (vec3(1.0) - kS) * (1.0 - metallic);   // no diffuse for metals

            // BRIGHT, demo-friendly version:
            // - no /PI
            // - no 4*NdotL*NdotV in denom
            // - a small boost on specular
            vec3 diffuse  = kD * albedo * NdotL;
            vec3 specular = D * G * F * 1.5;    // boost so you can *see* it

            float shadow  = uUseShadow ? calculateShadow(vLightSpacePos) : 0.0;
            vec3 radiance = uLightColor * uLightIntensity;

            vec3 ambient = 0.2 * albedo * ao;

            vec3 direct = (diffuse + specular) * radiance;
            vec3 color  = ambient + (1.0 - shadow) * direct;

            FragColor = vec4(color, 1.0);
            return;
        }
        else if (uLightType == 2 || uLightType == 3) {
            // Point / spot light (no shadows in this demo)
            vec3 lightVec = uLightPos - vWorldPos;
            float dist = length(lightVec);
            vec3 lightDir = lightVec / max(dist, 0.0001);

            vec3 H = normalize(viewDir + lightDir);

            float NdotL = max(dot(normal, lightDir), 0.0);
            float NdotV = max(dot(normal, viewDir), 0.0);

            float D = DistributionGGX(normal, H, roughness);
            float G = GeometrySmith(normal, viewDir, lightDir, roughness);
            vec3  F = fresnelSchlick(max(dot(H, viewDir), 0.0), F0);

            vec3 kS = F;
            vec3 kD = (vec3(1.0) - kS) * (1.0 - metallic);

            vec3 specular = D * G * F * 2.0;
            vec3 diffuse  = kD * albedo * NdotL;

            float constant  = uLightAtten.x;
            float linear    = uLightAtten.y;
            float quadratic = uLightAtten.z;
            float attenuation = 1.0 / (constant + linear * dist + quadratic * dist * dist);

            float spotFactor = 1.0;
            if (uLightType == 3) {
                float inner  = uSpotCutoff.x;
                float outer  = uSpotCutoff.y;
                float cosAng = dot(normalize(-lightDir), normalize(uLightDir));
                float epsilon = inner - outer;
                spotFactor = clamp((cosAng - outer) / epsilon, 0.0, 1.0);
            }

            vec3 radiance = uLightColor * uLightIntensity * attenuation * spotFactor;
            vec3 direct   = (diffuse + specular) * radiance;

            color += direct;
        }

        // Final gain so PBR is comparable in brightness to Blinn-Phong
        color *= 1.2;

        FragColor = vec4(color, 1.0);
        return;
    }

    // ==========================
    // Original-style Blinn-Phong branch (uShadingMode == 0)
    // ==========================

    // Brighter ambient so we always see something
    vec3 ambient = 0.2 * baseDiffuse;

    vec3 diffuse  = vec3(0.0);
    vec3 specular = vec3(0.0);
    float shadow  = 0.0;

    if (uLightType == 0) {
        // Ambient only
        FragColor = vec4(ambient, 1.0);
        return;
    }
    else if (uLightType == 1) {// DIRECTIONAL LIGHT – USE HIGHLIGHT_DEBUG STYLE

        vec3 N = normalize(normal);
        vec3 V = normalize(uViewPos - vWorldPos);   // to camera

        // Fake directional as light coming from uLightPos direction for now:
        // OR: if you want true directional, use uLightDir instead.
        vec3 L = normalize(uLightPos - vWorldPos);

        // Diffuse
        float diff = max(dot(N, L), 0.0);
        vec3 diffuseDbg = diff * baseDiffuse * uLightColor * uLightIntensity;

        // Phong specular using reflect(), same as highlight_debug.frag
        vec3 R = reflect(-L, N);
        float specAngle = max(dot(V, R), 0.0);
        float shininess = (uUseMaterial ? uMatShininess : 32.0);
        float spec = pow(specAngle, shininess);

        // FORCE bright white specular so it's clearly visible
        vec3 specularDbg = spec * vec3(1.0) * uLightColor * uLightIntensity;

        // Moderated ambient so we see the highlight
        ambient = 0.2 * baseDiffuse;

        // Optional: keep shadowing, but you can kill it while debugging
        if (uUseShadow) {
            shadow = calculateShadow(vLightSpacePos);
        }

        diffuse  = diffuseDbg;
        specular = specularDbg;

    }
    else if (uLightType == 2) {
        // Point light
        vec3 lightVec = uLightPos - vWorldPos;
        float dist = length(lightVec);
        vec3 lightDir = lightVec / dist;

        float diff = max(dot(normal, lightDir), 0.0);
        vec3 halfDir = normalize(lightDir + viewDir);
        float spec = pow(max(dot(normal, halfDir), 0.0), shininess);

        float constant  = uLightAtten.x;
        float linear    = uLightAtten.y;
        float quadratic = uLightAtten.z;
        float attenuation = 1.0 / (constant + linear * dist + quadratic * dist * dist);

        diffuse  = diff * baseDiffuse  * uLightColor * uLightIntensity * attenuation;
        specular = spec * baseSpecular * uLightColor * uLightIntensity * attenuation;

        shadow = 0.0;
    }
    else if (uLightType == 3) {
        // Spot light
        vec3 lightVec = uLightPos - vWorldPos;
        float dist = length(lightVec);
        vec3 lightDir = lightVec / dist;

        float diff = max(dot(normal, lightDir), 0.0);
        vec3 halfDir = normalize(lightDir + viewDir);
        float spec = pow(max(dot(normal, halfDir), 0.0), shininess);

        float constant  = uLightAtten.x;
        float linear    = uLightAtten.y;
        float quadratic = uLightAtten.z;
        float attenuation = 1.0 / (constant + linear * dist + quadratic * dist * dist);

        float inner = uSpotCutoff.x;
        float outer = uSpotCutoff.y;
        float cosAngle = dot(normalize(-lightDir), normalize(uLightDir));
        float epsilon = inner - outer;
        float spotFactor = clamp((cosAngle - outer) / epsilon, 0.0, 1.0);

        diffuse  = diff * baseDiffuse  * uLightColor * uLightIntensity * attenuation * spotFactor;
        specular = spec * baseSpecular * uLightColor * uLightIntensity * attenuation * spotFactor;

        shadow = 0.0;
    }

    vec3 color = ambient + (1.0 - shadow) * (diffuse + specular);
    FragColor = vec4(color, 1.0);
}
