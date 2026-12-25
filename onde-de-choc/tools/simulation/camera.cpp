// Filme les volumes de pyro : lumiere venue de six cotes, rayonnement du corps noir, lueur du feu dans la suie, mouvement.
#include <cstdio>
#include <cstdlib>
#include <cmath>
#include <vector>
#include <string>
#include <map>
#include <algorithm>
#include <cstring>
using namespace std;
typedef vector<float> V;
static map<string, double> P;
static double par(const char* n, double d) {
    auto it = P.find(n);
    return it == P.end() ? d : it->second;
}
struct Vol {
    int nx, ny, nz, x0, z0, NX, NY, NZ;
    float t;
    V T, S, D, vel;
    int hx, hy, hz;
};
static bool load(const string& f, Vol& o) {
    FILE* q = fopen(f.c_str(), "rb");
    if (!q)
        return false;
    int h[8];
    if (fread(h, 4, 8, q) != 8)
        return false;
    if (fread(&o.t, 4, 1, q) != 1)
        return false;
    o.nx = h[0];
    o.ny = h[1];
    o.nz = h[2];
    o.x0 = h[3];
    o.z0 = h[4];
    o.NX = h[5];
    o.NY = h[6];
    o.NZ = h[7];
    size_t n = (size_t)o.nx * o.ny * o.nz;
    vector<unsigned short> tt(n);
    if (fread(tt.data(), 2, n, q) != n)
        return false;
    vector<unsigned char> a(n * 2);
    if (fread(a.data(), 1, n * 2, q) != n * 2)
        return false;
    o.T.resize(n);
    o.S.resize(n);
    o.D.resize(n);
#pragma omp parallel for
    for (size_t i = 0; i < n; i++) {
        o.T[i] = tt[i] / 50000.f;
        float s = a[i] / 200.f, d = a[n + i] / 200.f;
        o.S[i] = s * s;
        o.D[i] = d * d;
    }
    o.hx = o.nx / 2;
    o.hy = o.ny / 2;
    o.hz = o.nz / 2;
    o.vel.resize((size_t)o.hx * o.hy * o.hz * 2);
    if (fread(o.vel.data(), 4, o.vel.size(), q) != o.vel.size())
        return false;
    fclose(q);
    return true;
}
static inline float ms(float t) {
    return .52f * expf(-t) + .30f * expf(-.33f * t) + .18f * expf(-.075f * t);
}
static const float C2 = 10.06f;  // c2 / (0,65 um * 2200 K)
// image : 6 lumieres, alpha, emission (lineaire), mouvement x y
static const int CH = 11;
struct Img {
    int w, h;
    vector<float> c;
    Img(int a, int b) : w(a), h(b), c((size_t)a * b * CH, 0.f) {}
    float* at(int x, int y) { return &c[((size_t)y * w + x) * CH]; }
};
// cadre : centre cx (en R), bas y0, largeur wide (en R)
static Img shoot(Vol& g, int w, int hh, float cells, float x0, float y0, float wide, int axis) {
    int nx = axis == 0 ? g.nx : g.nz, nz = axis == 0 ? g.nz : g.nx, ny = g.ny;
    auto at = [&](int i, int j, int k) -> size_t {
        return axis == 0 ? (size_t)i + (size_t)g.nx * (j + (size_t)g.ny * k)
                         : (size_t)k + (size_t)g.nx * (j + (size_t)g.ny * (nz - 1 - 0 - 0 >= 0 ? i : i));
    };
    float kS = par("ext", 30) / cells, kD = par("extd", 26) / cells, kE = par("emit", 22) / cells, sh = par("shadow", .62),
          gain = par("gain", 1);
    // le feu renvoye par la suie : une diffusion sur une grille quatre fois plus grosse
    int mx = (nx + 3) / 4, my = (ny + 3) / 4, mz = (nz + 3) / 4;
    V e((size_t)mx * my * mz, 0), a((size_t)mx * my * mz, 0), f, f2;
    auto M = [&](int i, int j, int k) { return (size_t)i + (size_t)mx * (j + (size_t)my * k); };
#pragma omp parallel for
    for (int k = 0; k < mz; k++)
        for (int j = 0; j < my; j++)
            for (int i = 0; i < mx; i++) {
                float s = 0, d = 0;
                for (int q = 0; q < 64; q += 1) {
                    int x = min(nx - 1, 4 * i + (q & 3)), y = min(ny - 1, 4 * j + ((q >> 2) & 3)), z = min(nz - 1, 4 * k + (q >> 4));
                    size_t id = at(x, y, z);
                    float T = g.T[id];
                    if (T > .3f)
                        s += expf(-C2 / T + C2);
                    d += g.S[id] * kS + g.D[id] * kD;
                }
                e[M(i, j, k)] = s / 64;
                a[M(i, j, k)] = d / 64 * 4;
            }
    f = e;
    f2 = e;
    for (int it = 0; it < (int)par("glowit", 36); it++) {
#pragma omp parallel for
        for (int k = 0; k < mz; k++)
            for (int j = 0; j < my; j++)
                for (int i = 0; i < mx; i++) {
                    size_t id = M(i, j, k);
                    float s = (i ? f[id - 1] : 0) + (i < mx - 1 ? f[id + 1] : 0) + (j ? f[id - mx] : f[id]) +
                              (j < my - 1 ? f[id + mx] : 0) + (k ? f[id - (size_t)mx * my] : 0) +
                              (k < mz - 1 ? f[id + (size_t)mx * my] : 0);
                    f2[id] = s / 6 * (1 - .10f * min(1.f, a[id])) * .985f + e[id] * .5f;
                }
        f.swap(f2);
    }
    Img o(w, hh);
    V wm((size_t)w * hh, 1e-4f), tr((size_t)w * hh, 1.f), tau((size_t)w * hh, 0.f), tot((size_t)w * hh, 0.f);
    float sx = wide / w;  // R par pixel
    auto px = [&](int x) { return (x0 + (x + .5f) * sx) * cells + (axis == 0 ? g.NX * .5f - g.x0 : g.NZ * .5f - g.z0) - .5f; };
    auto py = [&](int y) { return (y0 + (hh - 1 - y + .5f) * sx) * cells - .5f; };
    int n = nx * ny;
    V s(n), r(n), l(n), u(n), d(n), ssum(n, 0.f);
    vector<V> keep;  // epaisseur derriere : une premiere passe pour le total
    V back(n, 0.f);
    for (int k = 0; k < nz; k++) {
#pragma omp parallel for
        for (int j = 0; j < ny; j++)
            for (int i = 0; i < nx; i++) {
                size_t id = at(i, j, k);
                back[i + nx * j] += g.S[id] * kS + g.D[id] * kD;
            }
    }
    V front(n, 0.f);
    for (int kk = nz - 1; kk >= 0; kk--) {  // de la camera vers le fond
        int k = kk;
#pragma omp parallel for
        for (int j = 0; j < ny; j++)
            for (int i = 0; i < nx; i++) {
                size_t id = at(i, j, k);
                s[i + nx * j] = g.S[id] * kS + g.D[id] * kD;
            }
#pragma omp parallel for
        for (int j = 0; j < ny; j++) {
            float q = 0;
            for (int i = 0; i < nx; i++) {
                l[i + nx * j] = q + .5f * s[i + nx * j];
                q += s[i + nx * j];
            }
            q = 0;
            for (int i = nx - 1; i >= 0; i--) {
                r[i + nx * j] = q + .5f * s[i + nx * j];
                q += s[i + nx * j];
            }
        }
#pragma omp parallel for
        for (int i = 0; i < nx; i++) {
            float q = 0;
            for (int j = 0; j < ny; j++) {
                d[i + nx * j] = q + .5f * s[i + nx * j];
                q += s[i + nx * j];
            }
            q = 0;
            for (int j = ny - 1; j >= 0; j--) {
                u[i + nx * j] = q + .5f * s[i + nx * j];
                q += s[i + nx * j];
            }
        }
#pragma omp parallel for schedule(dynamic, 8)
        for (int y = 0; y < hh; y++) {
            float Y = py(y);
            if (Y < 0 || Y >= ny - 1)
                continue;
            int j = (int)Y;
            float fy = Y - j;
            for (int x = 0; x < w; x++) {
                size_t p = (size_t)y * w + x;
                if (tr[p] < .003f)
                    continue;
                float X = px(x);
                if (X < 0 || X >= nx - 1)
                    continue;
                int i = (int)X;
                float fx = X - i;
                int id = i + nx * j;
                auto bi = [&](const V& q) {
                    return (q[id] * (1 - fx) + q[id + 1] * fx) * (1 - fy) + (q[id + nx] * (1 - fx) + q[id + nx + 1] * fx) * fy;
                };
                float den = bi(s);
                size_t a0 = at(i, j, k), a1 = at(i + 1, j, k), a2 = at(i, j + 1, k), a3 = at(i + 1, j + 1, k);
                float T = (g.T[a0] * (1 - fx) + g.T[a1] * fx) * (1 - fy) + (g.T[a2] * (1 - fx) + g.T[a3] * fx) * fy;
                float em = T > .32f ? expf(-C2 / T + C2) : 0;
                float kem = kE * min(1.f, (T - .3f) * 3) * (T > .3f);
                if (den < 1e-5f && em <= 0)
                    continue;
                float* c = o.at(x, y);
                float opa = 1 - expf(-den), w_ = tr[p] * opa;
                float tf = tau[p];
                float tb = max(0.f, bi(back) - tf - den);  // devant, derriere
                c[0] += w_ * ms(bi(r) * sh);
                c[1] += w_ * ms(bi(u) * sh);
                c[2] += w_ * ms((tf + .5f * den) * sh);
                c[3] += w_ * ms(bi(l) * sh);
                c[4] += w_ * ms(bi(d) * sh);
                c[5] += w_ * ms((tb + .5f * den) * sh);
                c[6] += w_;
                c[10] += w_ * (g.D[a0] * kD) / (g.S[a0] * kS + g.D[a0] * kD + 1e-9f);
                float gi = min((float)mx - 1.001f, max(0.f, X / 4 - .375f)), gj = min((float)my - 1.001f, max(0.f, Y / 4 - .375f)),
                      gk = min((float)mz - 1.001f, max(0.f, k / 4.f - .375f));
                int I = (int)gi, J = (int)gj, K = (int)gk;
                float a_ = gi - I, b_ = gj - J, c_ = gk - K;
                size_t m = M(I, J, K), m2 = m + (size_t)mx * my;
                auto L = [&](size_t q) {
                    return (f[q] * (1 - a_) + f[q + 1] * a_) * (1 - b_) + (f[q + mx] * (1 - a_) + f[q + mx + 1] * a_) * b_;
                };
                float gl = L(m) * (1 - c_) + L(m2) * c_;
                c[7] += tr[p] * (1 - expf(-kem)) * em + w_ * gl * (float)par("glow", .10);
                if (g.hx > 1) {
                    int vi = min(g.hx - 1, (axis == 0 ? i : k) / 2), vk = min(g.hz - 1, (axis == 0 ? k : i) / 2), vj = min(g.hy - 1, j / 2);
                    size_t q = ((size_t)vi + (size_t)g.hx * (vj + (size_t)g.hy * vk)) * 2;
                    float ww = w_ + tr[p] * (1 - expf(-kem));
                    wm[p] += ww;
                    c[8] += ww * g.vel[q];
                    c[9] += ww * g.vel[q + 1];
                }
                tr[p] *= expf(-den);
                tau[p] += den;
            }
        }
    }
    for (size_t p = 0; p < (size_t)w * hh; p++) {
        float* c = &o.c[p * CH];
        float q = c[6] + 1e-4f;
        c[8] /= wm[p];
        c[9] /= wm[p];
        c[10] /= q;
        c[7] *= gain;
    }
    (void)ssum;
    return o;
}
// ce qu'il faut de cadre pour tenir l'explosion : demi-largeur et sommet, en R
static float span(Vol& g, float cells, float wide, float low) {
    int nx = g.nx, ny = g.ny, nz = g.nz;
    float kS = par("ext", 30) / cells, kD = par("extd", 26) / cells;
    float hw = 0, top = 0;
    float cx = g.NX * .5f - g.x0;
    vector<float> col((size_t)nx * ny, 0.f);
    for (int k = 0; k < nz; k++) {
#pragma omp parallel for
        for (int j = 0; j < ny; j++)
            for (int i = 0; i < nx; i++) {
                size_t id = (size_t)i + (size_t)nx * (j + (size_t)ny * k);
                col[i + (size_t)nx * j] += g.S[id] * kS + g.D[id] * kD;
            }
    }
    // on neglige les tout derniers filaments : 0,4 % des pixels visibles
    vector<int> hx(4096, 0), hy(4096, 0);
    long n = 0;
    for (int j = 0; j < ny; j++)
        for (int i = 0; i < nx; i++)
            if (col[i + (size_t)nx * j] > (float)par("seen", .10)) {
                hx[min(4095, (int)fabsf(i + .5f - cx))]++;
                hy[j]++;
                n++;
            }
    long c = 0;
    int a = 0, b = 0;
    for (a = 4095; a > 0; a--) {
        c += hx[a];
        if (c > n * par("lost", .008))
            break;
    }
    c = 0;
    for (b = 4095; b > 0; b--) {
        c += hy[b];
        if (c > n * par("lost", .008))
            break;
    }
    hw = (a + 2) / cells;
    top = (b + 2) / cells;
    return min(1.f, max((float)par("least", .22), 1.05f * max(2 * hw / wide, top / (wide + low))));
}
static float aces(float x) {
    x *= .8f;
    return min(1.f, max(0.f, x * (2.51f * x + .03f) / (x * (2.43f * x + .59f) + .14f)));
}
static void fire(float E, float* c, float expo) {  // E : rayonnement a 650 nm, 1 a 2200 K ; les autres couleurs en decoulent
    if (E <= 1e-7f) {
        c[0] = c[1] = c[2] = 0;
        return;
    }
    float L = logf(E) - C2;
    float invT = -L / C2;
    float lg = .65f / .565f, lb = .65f / .47f;
    c[0] = E * expo;
    c[1] = expf(-C2 * invT * lg + C2 * lg) * expo * .50f;
    c[2] = expf(-C2 * invT * lb + C2 * lb) * expo * .16f;
}
int main(int c, char** a) {
    string dir = a[1], out = a[2];
    for (int i = 3; i < c; i++) {
        string s = a[i];
        size_t e = s.find('=');
        P[s.substr(0, e)] = atof(s.c_str() + e + 1);
    }
    int res = (int)par("res", 160), cols = (int)par("cols", 6), from = (int)par("from", 0), to = (int)par("to", 63),
        st = (int)par("step", 1);
    float cells = par("cells", 40), wide = par("wide", 4.4), x0 = -wide / 2, y0 = par("y0", -.12), aspect = par("aspect", 1);
    int hh = (int)(res * aspect + .5);
    int axis = (int)par("axis", 0);
    bool raw = par("raw", 0) > 0;
    vector<Img> F;
    vector<float> ts, sc;
    float run = 0;
    bool zoom = par("zoom", 0) > 0;
    FILE* o_ = nullptr;
    if (raw) {
        o_ = fopen(out.c_str(), "wb");
        int h[4] = {0, res, hh, CH};
        fwrite(h, 4, 4, o_);
    }
    for (int f = from; f <= to; f += st) {
        char n[600];
        snprintf(n, 600, "%s/v%03d.bin", dir.c_str(), f);
        Vol v;
        if (!load(n, v))
            break;
        float s = 1;
        if (zoom) {
            run = max(run, span(v, cells, wide, y0));
            s = run;
        }
        Img im = shoot(v, res, hh, cells, x0 * s, y0 * s, wide * s, axis);
        ts.push_back(v.t);
        sc.push_back(s);
        if (raw) {
            fwrite(im.c.data(), 4, im.c.size(), o_);
            printf("%d t=%.3f cadre %.2f\n", f, v.t, s);
            fflush(stdout);
        } else
            F.push_back(move(im));
    }
    if (raw) {
        int n = (int)ts.size();
        fwrite(ts.data(), 4, n, o_);
        fwrite(sc.data(), 4, n, o_);
        fseek(o_, 0, SEEK_SET);
        fwrite(&n, 4, 1, o_);
        fclose(o_);
        return 0;
    }
    int rows = ((int)F.size() + cols - 1) / cols;
    vector<unsigned char> img((size_t)cols * res * rows * hh * 3, 40);
    float lx = par("lx", -.55), ly = par("ly", .68), lz = par("lz", .48);
    float sun[3] = {3.0f, 2.75f, 2.35f}, sky[3] = {.62f, .80f, 1.10f},
          tint[3] = {(float)par("tr", .30), (float)par("tg", .275), (float)par("tb", .25)};
    float expo = par("expo", 26);
    float ho = (hh - 1) - (0 - y0) / wide * res;
    for (size_t q = 0; q < F.size(); q++) {
        int ox = (q % cols) * res, oy = (q / cols) * hh;
        for (int y = 0; y < hh; y++)
            for (int x = 0; x < res; x++) {
                float* p = F[q].at(x, y);
                float bg[3];
                if (y < ho - 3) {
                    float k = (float)y / hh;
                    bg[0] = .32f + .25f * k;
                    bg[1] = .52f + .22f * k;
                    bg[2] = .95f + .05f * k;
                } else {
                    bg[0] = .16f;
                    bg[1] = .22f;
                    bg[2] = .09f;
                }
                float s = lx * lx * (lx > 0 ? p[0] : p[3]) + ly * ly * (ly > 0 ? p[1] : p[4]) + lz * lz * (lz > 0 ? p[2] : p[5]);
                float am = .10f * (p[0] + p[3] + p[2] + p[5]) + .42f * p[1] + .10f * p[4];
                float e[3];
                fire(p[7], e, expo);
                for (int k = 0; k < 3; k++) {
                    float v = tint[k] * (s * sun[k] + am * sky[k]) + e[k] + bg[k] * (1 - p[6]);
                    img[(((size_t)(oy + y)) * cols * res + ox + x) * 3 + k] = (unsigned char)(255 * powf(aces(v), 1 / 2.2f) + .5f);
                }
            }
    }
    FILE* o = fopen(out.c_str(), "wb");
    fprintf(o, "P6\n%d %d\n255\n", cols * res, rows * hh);
    fwrite(img.data(), 1, img.size(), o);
    fclose(o);
    return 0;
}
