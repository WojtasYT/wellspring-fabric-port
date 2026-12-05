#version 330

// Uniform block "WellspringTime" - zapisywany w Javie przez writeTimeUniform():
// Std140Builder.onStack(stack, 16).putFloat(timeSeconds).get()
uniform WellspringTime {
    float Time;
};

in vec3 direction;

out vec4 fragColor;

#define TWOPI 6.28318530718
#define PI 3.14159265358979323846

float sharpness = 8.0;
float starBrightness = 1.5;
float densityOffset = 0.2;

// =====================================================================
// CYKL DNIA I NOCY
//
// Time (sekundy) = (gameTime % 1_000_000) / 20, wiec 1 doba MC = 1200 s.
// dayPhase = fract(Time / 1200.0) odpowiada tickowi doby / 24000:
//   0.00 (tick 0)     - poranek
//   0.25 (tick 6000)  - srodek dnia
//   0.75 (tick 18000) - srodek nocy
// Kazda paleta to 4 kolory (sRGB 0-255), po jednym na kazdy "slot" chmur.
// =====================================================================

// --- PORANEK: rozowo-cyjanowo-niebiesko-fioletowo, jasno ---
const vec3 MORNING_0 = vec3( 90., 228., 232.) / 255.; // cyjan
const vec3 MORNING_1 = vec3(125., 175., 255.) / 255.; // jasny blekit
const vec3 MORNING_2 = vec3(255., 165., 205.) / 255.; // roz
const vec3 MORNING_3 = vec3(205., 145., 255.) / 255.; // fiolet

// --- DZIEN: zielono-niebiesko-rozowo-fioletowo ---
const vec3 DAY_0 = vec3(  7., 200., 141.) / 255.; // zielen
const vec3 DAY_1 = vec3(  1., 166., 198.) / 255.; // niebiesko-turkusowy
const vec3 DAY_2 = vec3(225., 150., 196.) / 255.; // roz
const vec3 DAY_3 = vec3(175., 120., 222.) / 255.; // fiolet

// --- NOC: niebiesko-turkusowo-rozowo-fioletowo, ciemniej ---
const vec3 NIGHT_0 = vec3( 20., 185., 195.) / 255.; // turkus
const vec3 NIGHT_1 = vec3( 45.,  80., 210.) / 255.; // gleboki blekit
const vec3 NIGHT_2 = vec3(205.,  95., 175.) / 255.; // roz
const vec3 NIGHT_3 = vec3(125.,  65., 205.) / 255.; // fiolet

// Jasnosc calego nieba: poranek / dzien / noc
const vec3 SKY_BRIGHTNESS = vec3(1.10, 1.00, 0.55);
// Mnoznik gwiazd: poranek / dzien / noc
const vec3 STAR_MULT = vec3(0.70, 0.50, 1.70);

// Wagi (poranek, dzien, noc) - sumuja sie do 1, przejscia sa plynne i cykliczne.
vec3 phaseWeights(float t) {
    float toDay     = smoothstep(0.10, 0.20, t); // poranek -> dzien
    float toNight   = smoothstep(0.46, 0.56, t); // dzien   -> noc (zachod)
    float toMorning = smoothstep(0.90, 0.98, t); // noc     -> poranek (switch)
    float wDay   = toDay * (1.0 - toNight);
    float wNight = toNight * (1.0 - toMorning);
    float wMorn  = 1.0 - wDay - wNight;
    return vec3(wMorn, wDay, wNight);
}

// =====================================================================
// COMMON (ShaderToy) - https://www.shadertoy.com/view/XsX3zB
//
// The MIT License
// Copyright (c) 2013 Nikita Miropolskiy
// (license changed from CCA-NC-SA 3.0 to MIT; simplified by FabriceNeyret2)
// =====================================================================

#define random3(c) fract( sin(dot(c,vec3(17, 59.4, 15))) * exp2(vec3(18,15,21)) ) -.5

float G3 = .1666667;
float simplex3d(vec3 p) {
    vec3 s = floor(p + dot(p, vec3(G3))*2.),
         x = p - s + dot(s, vec3(G3)),
         e = step( 0., x - x.yzx),
         i1 = e*(1. - e.zxy),
         i2 = 1. - e.zxy*(1.-e),
         x1 = x - i1 +    G3,
         x2 = x - i2 + 2.*G3,
         x3 = x - 1. + 3.*G3;
    vec4 w = vec4( dot(x , x ),
                   dot(x1, x1),
                   dot(x2, x2),
                   dot(x3, x3) ),
         d = vec4( dot(random3(s     ), x ),
                   dot(random3(s + i1), x1),
                   dot(random3(s + i2), x2),
                   dot(random3(s + 1.), x3) );
    w = max(.6 - w, 0.);
    return dot(d*w*w*w*w, vec4(52));
}

// From https://www.shadertoy.com/view/WtccD7
// sRGB color transform and inverse from
// https://bottosson.github.io/posts/colorwrong/#what-can-we-do%3F

vec3 srgb_from_linear_srgb(vec3 x) {
    vec3 xlo = 12.92*x;
    vec3 xhi = 1.055 * pow(x, vec3(0.4166666666666667)) - 0.055;
    return mix(xlo, xhi, step(vec3(0.0031308), x));
}

vec3 linear_srgb_from_srgb(vec3 x) {
    vec3 xlo = x / 12.92;
    vec3 xhi = pow((x + 0.055)/(1.055), vec3(2.4));
    return mix(xlo, xhi, step(vec3(0.04045), x));
}

// oklab transform and inverse from https://bottosson.github.io/posts/oklab/

const mat3 fwdA = mat3(1.0, 1.0, 1.0,
                       0.3963377774, -0.1055613458, -0.0894841775,
                       0.2158037573, -0.0638541728, -1.2914855480);

const mat3 fwdB = mat3(4.0767245293, -1.2681437731, -0.0041119885,
                       -3.3072168827, 2.6093323231, -0.7034763098,
                       0.2307590544, -0.3411344290,  1.7068625689);

const mat3 invB = mat3(0.4121656120, 0.2118591070, 0.0883097947,
                       0.5362752080, 0.6807189584, 0.2818474174,
                       0.0514575653, 0.1074065790, 0.6302613616);

const mat3 invA = mat3(0.2104542553, 1.9779984951, 0.0259040371,
                       0.7936177850, -2.4285922050, 0.7827717662,
                       -0.0040720468, 0.4505937099, -0.8086757660);

vec3 oklab_from_linear_srgb(vec3 c) {
    vec3 lms = invB * c;
    return invA * (sign(lms)*pow(abs(lms), vec3(0.3333333333333)));
}

vec3 linear_srgb_from_oklab(vec3 c) {
    vec3 lms = fwdA * c;
    return fwdB * (lms * lms * lms);
}

// sRGB (0-1) -> oklab, uzywane do budowy palety
vec3 oklab_from_srgb(vec3 c) {
    return oklab_from_linear_srgb(linear_srgb_from_srgb(c));
}

// =====================================================================
// IMAGE (ShaderToy tab)
// =====================================================================

float fbm(vec3 uv) {
    float r = 0.0;
    for (float s = 1.0; s <= 64.; s *= 2.) {
        r += simplex3d(uv * s) / pow(s, 1.2);
    }
    return r;
}

vec2 fbm2(vec3 uv) {
    return vec2(fbm(uv), fbm(uv + 50.));
}

float angleDist(vec2 uv, float angle) {
    return distance(uv, vec2(cos(angle), sin(angle)));
}

// palette: 4 kolory w oklab (kolumny), zalezne od pory dnia
vec3 clouds(vec2 uv, float t, out vec2 offset, mat4x3 palette) {
    offset = 0.15*fbm2(vec3(uv, t*3.));
    uv += offset;
    vec2 r = fbm2(vec3(uv, t * 10.));

    r.x += 0.1;
    vec4 weights = vec4(
        angleDist(r, 0.0),
        angleDist(r, TWOPI*0.25),
        angleDist(r, TWOPI*0.50),
        angleDist(r, TWOPI*0.75)
    );
    weights = exp(weights*-sharpness);
    weights /= dot(weights, vec4(1));
    return palette * weights;
}

float stars(vec2 uv, float t) {
    t *= 0.3;
    uv *= 8.0;
    vec2 id = floor(uv);
    t += dot(vec2(311.83139, 82.5321), id);
    vec3 r1 = random3(vec3(id, floor(t)));
    vec3 r2 = random3(vec3(id, floor(t)+1.));
    vec3 r = mix(r1, r2, smoothstep(0., 1., fract(t)));
    uv = fract(uv);
    uv -= 0.5 + r.yz * 0.5;
    uv /= 0.25 * mix(0.2,1.,r.x+0.5);
    return smoothstep(0.5, 0., length(uv));
}

// =====================================================================
// direction (kamera->kierunek, z wellspring_sky.vsh) -> uv equirectangular
// =====================================================================

// Rzut stereograficzny (konforemny - gwiazdy zostaja okragle) z zlozeniem na
// horyzoncie przez abs(dir.y). Brak szwu w azymucie i brak osobliwosci na
// zenicie, bo xz/(1+|y|) jest gladka funkcja kierunku. Dolna polkula jest
// lustrzanym odbiciem gornej (ciaglosc wartosci na horyzoncie, zaladamek
// pochodnej tylko tam, gdzie i tak zwykle jest teren).
// UV_SCALE steruje wielkoscia detali chmur/gwiazd (mniej = wieksze detale).
const float UV_SCALE = 0.9;

vec2 dirToUV(vec3 dir) {
    return dir.xz / (1.0 + abs(dir.y)) * UV_SCALE;
}

// =====================================================================
// MAIN (odpowiednik mainImage, fragCoord/iResolution -> uv z kierunku,
// iTime -> Time z uniformu WellspringTime)
// =====================================================================

void main() {
    vec3 dir = normalize(direction);
    vec2 uv = dirToUV(dir);

    // --- pora dnia -> wagi faz i paleta ---
    float dayPhase = fract(Time / 1200.0);
    vec3 pw = phaseWeights(dayPhase); // x = poranek, y = dzien, z = noc

    mat4x3 palette = mat4x3(
        oklab_from_srgb(MORNING_0 * pw.x + DAY_0 * pw.y + NIGHT_0 * pw.z),
        oklab_from_srgb(MORNING_1 * pw.x + DAY_1 * pw.y + NIGHT_1 * pw.z),
        oklab_from_srgb(MORNING_2 * pw.x + DAY_2 * pw.y + NIGHT_2 * pw.z),
        oklab_from_srgb(MORNING_3 * pw.x + DAY_3 * pw.y + NIGHT_3 * pw.z)
    );
    float skyBright = dot(SKY_BRIGHTNESS, pw);
    float starMul   = dot(STAR_MULT, pw);

    vec2 offset;
    vec3 col = clamp(srgb_from_linear_srgb(linear_srgb_from_oklab(clouds(uv, Time*0.007, offset, palette))), 0., 1.);
    col *= skyBright;
    uv += offset * 0.2;
    float s = stars(uv * 4., Time*0.1)*0.1
            + stars(uv*2. - 30., Time*0.25 + 80.)*0.5
            + stars(uv*1.5 + 30., Time*0.5 - 80.)*0.2;
    s *= starMul;
    float density = starBrightness * (fbm(vec3((uv + offset) * 6., Time * 0.008))-densityOffset) / (1.-densityOffset);
    s *= max(0., density);
    col += s*s*10.;
    col /= max(1. - s, max(col.r, max(col.g, col.b)));
    col += max(0., density + 0.3) * 0.03;

    fragColor = vec4(col, 1.0);
}
