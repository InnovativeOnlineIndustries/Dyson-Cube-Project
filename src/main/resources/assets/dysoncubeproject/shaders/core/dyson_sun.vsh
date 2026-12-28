#version 330

#moj_import < minecraft: dynamictransforms.glsl >
#moj_import <minecraft: projection.glsl >
#moj_import < minecraft: globals.glsl >

in vec3 Position;
in vec4 Color;


out vec4 vColor;
out vec3 vWorldPos;

void main() {
// Pass through world-space position (before ModelView transform) for procedural effects
vWorldPos = Position;
gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
vColor = Color;
}
