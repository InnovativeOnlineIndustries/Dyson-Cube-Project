#version 330

#moj_import < minecraft: dynamictransforms.glsl >
#moj_import <minecraft: projection.glsl >
#moj_import < minecraft: globals.glsl >

in vec3 Position;
in vec4 Color;
in vec2 UV0;

#define uTime (GameTime * 1200.0)
#define uIntensity Color.a

out vec4 vColor;
out float vX;
out vec2 vRC; // radial coords (y,z) for beam falloff

void main(){
vec4 viewPos = ModelViewMat * vec4(Position, 1.0);
gl_Position = ProjMat * viewPos;

vColor = Color;

// Pass along longitudinal and radial info in model space (already oriented by pose)
vX = UV0.x;
vRC = vec2(UV0.y, 0.0);
}
