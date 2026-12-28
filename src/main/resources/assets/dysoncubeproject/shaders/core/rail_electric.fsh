#version 330

#moj_import < minecraft: globals.glsl >

in vec2 vUV;
in vec4 vColor;

out vec4 fragColor;

void main() {
float time = GameTime * 1200.0;
float distanceFromCore = abs(vUV.y);
float filament = exp(- 48.0 * distanceFromCore * distanceFromCore);
float halo = pow(max(0.0, 1.0 - distanceFromCore), 2.2);
float pulse = pow(0.5 + 0.5 * sin(6.2831853 * (vUV.x * 2.8 - time * 3.2)), 5.0);
float shimmer = 0.86 + 0.14 * sin(vUV.x * 72.0 - time * 35.0);
float whiteness = clamp(filament * 0.8 + pulse * 0.2, 0.0, 1.0);
vec3 color = mix(vColor.rgb, vec3(0.92, 0.98, 1.0), whiteness);
float opacity = vColor.a * (0.66 * filament + 0.34 * halo) * (0.74 + 0.26 * pulse) * shimmer;
fragColor = vec4(color, opacity);
}
