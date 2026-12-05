#version 330

#moj_import <minecraft:dynamictransforms.glsl>
#moj_import <minecraft:projection.glsl>

in vec3 Position;

out vec3 direction;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);

    // Bufor to sześcian wyśrodkowany na kamerze (buildProceduralSkyBuffer,
    // rozmiar/odleglosc = 100), więc surowa pozycja wierzchołka JEST
    // kierunkiem patrzenia (przed rzutowaniem) - wystarczy znormalizować.
    direction = normalize(Position);
}
