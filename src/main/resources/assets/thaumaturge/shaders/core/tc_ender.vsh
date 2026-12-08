#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:projection.glsl>
#include <minecraft:dynamictransforms.glsl>

layout(location = 0) in vec3 Position;

layout(location = 0) out vec3 eyePos;

void main() {
    vec4 eye = ModelViewMat * vec4(Position, 1.0);
    eyePos = eye.xyz;
    gl_Position = ProjMat * eye;
}
