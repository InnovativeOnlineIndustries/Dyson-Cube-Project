#version 330

#moj_import < minecraft: dynamictransforms.glsl >
#moj_import <minecraft: projection.glsl >
in vec3 Position;
in vec4 Color;

out vec4 vColor;
#ifdef DYSON_SUN
 out vec3 vWorldPos;
#else
 in vec2 UV0;
out vec2 vPatternUV;
#endif

void main() {
#ifdef DYSON_SUN
    vWorldPos = Position;
#else
    vPatternUV = UV0;
#endif
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
vColor = Color;
}
