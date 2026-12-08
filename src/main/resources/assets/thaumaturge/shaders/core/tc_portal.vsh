#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:fog.glsl>
#include <minecraft:dynamictransforms.glsl>
#include <minecraft:projection.glsl>

layout(location = 0) in vec3 Position;

layout(location = 0) out vec3 viewRay;
layout(location = 1) out float sphericalVertexDistance;
layout(location = 2) out float cylindricalVertexDistance;

void main() {
    vec4 clip = ProjMat * ModelViewMat * vec4(Position, 1.0);
    gl_Position = clip;

    float scaleX = length(vec3(ProjMat[0][0], ProjMat[1][0], ProjMat[2][0]));
    float scaleY = length(vec3(ProjMat[0][1], ProjMat[1][1], ProjMat[2][1]));
    vec3 steadyEye = vec3(clip.x / scaleX, clip.y / scaleY, -clip.w);
    viewRay = transpose(mat3(ModelViewMat)) * steadyEye;
    sphericalVertexDistance = fog_spherical_distance(Position);
    cylindricalVertexDistance = fog_cylindrical_distance(Position);
}
