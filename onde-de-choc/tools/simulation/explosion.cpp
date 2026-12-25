// Solveur de fluide pour explosions : gaz incompressible avec sources de volume, grille decalee, MacCormack, multigrille.
// Unites : la longueur 1 est le rayon de la boule de feu, le temps est en secondes pour un rayon de 5 m.
#include <cstdio>
#include <cstdlib>
#include <cmath>
#include <cstring>
#include <vector>
#include <string>
#include <random>
#include <algorithm>
#include <chrono>
#include <map>
#include <array>
using namespace std;
typedef vector<float> V;
static int NX, NY, NZ, SX, SY;
static size_t TOT;
static inline size_t ID(int i, int j, int k) {
    return (size_t)i + (size_t)SX * (j + (size_t)SY * k);
}
struct Win {
    int x0, x1, y1, z0, z1;
} W;  // fenetre active, en cellules (y part du sol)
#define FORK _Pragma("omp parallel for schedule(static)") for (int k = W.z0; k < W.z1; k++)
static map<string, double> P;  // reglages
static double par(const char* n, double d) {
    auto it = P.find(n);
    return it == P.end() ? d : it->second;
}

static inline float cells_(float h) {
    return 1.f / h;
}
static inline float tri(const float* __restrict a, float x, float y, float z) {
    x = min(max(x, 0.f), (float)NX - 1.001f + 1.f);
    y = min(max(y, 0.f), (float)NY - 0.001f);
    z = min(max(z, 0.f), (float)NZ - 0.001f);
    x = min(x, (float)NX - 0.001f);
    int i = (int)x, j = (int)y, k = (int)z;
    float fx = x - i, fy = y - j, fz = z - k;
    int id = i + SX * (j + SY * k);
    int sz = SX * SY;
    float a0 = a[id] + (a[id + 1] - a[id]) * fx, a1 = a[id + SX] + (a[id + SX + 1] - a[id + SX]) * fx,
          b0 = a[id + sz] + (a[id + sz + 1] - a[id + sz]) * fx, b1 = a[id + sz + SX] + (a[id + sz + SX + 1] - a[id + sz + SX]) * fx;
    float c0 = a0 + (a1 - a0) * fy, c1 = b0 + (b1 - b0) * fy;
    return c0 + (c1 - c0) * fz;
}
static inline void mm(const float* __restrict a, float x, float y, float z, float& lo, float& hi) {
    x = min(max(x, 0.f), (float)NX - 0.001f);
    y = min(max(y, 0.f), (float)NY - 0.001f);
    z = min(max(z, 0.f), (float)NZ - 0.001f);
    int i = (int)x, j = (int)y, k = (int)z;
    int id = i + SX * (j + SY * k), sz = SX * SY;
    float a0 = a[id], a1 = a[id + 1], a2 = a[id + SX], a3 = a[id + SX + 1], a4 = a[id + sz], a5 = a[id + sz + 1], a6 = a[id + sz + SX],
          a7 = a[id + sz + SX + 1];
    lo = min(min(min(a0, a1), min(a2, a3)), min(min(a4, a5), min(a6, a7)));
    hi = max(max(max(a0, a1), max(a2, a3)), max(max(a4, a5), max(a6, a7)));
}
static V u, v, w, u1, v1, w1, T, S, D, B, tmp, tmp2, dx, dy, dz, p, rhs, vort;
static void alloc() {
    SX = NX + 2;
    SY = NY + 2;
    TOT = (size_t)SX * SY * (NZ + 2);
    for (V* a : {&u, &v, &w, &u1, &v1, &w1, &T, &S, &D, &tmp, &tmp2, &dx, &dy, &dz, &p, &rhs, &vort})
        a->assign(TOT, 0.f);
    if (par("nuke", 0) > 0)
        B.assign(TOT, 0.f);
}

// ---------------------------------------------------------------- advection
static void advectVel(float dt) {
    // u,v,w sont aux faces basses des cellules ; chaque composante remonte son propre chemin
    for (int c = 0; c < 3; c++) {
        const float* q = c == 0 ? u.data() : c == 1 ? v.data() : w.data();
        float* o = c == 0 ? u1.data() : c == 1 ? v1.data() : w1.data();
        float *bx = dx.data(), *by = dy.data(), *bz = dz.data(), *f = tmp.data();
        float ox = c == 0 ? 0 : .5f, oy = c == 1 ? 0 : .5f, oz = c == 2 ? 0 : .5f;
        const float *U = u.data(), *Vv = v.data(), *Ww = w.data();
#pragma omp parallel for schedule(static)
        for (int k = W.z0; k < W.z1; k++)
            for (int j = 0; j < W.y1; j++) {
#pragma omp simd
                for (int i = W.x0; i < W.x1; i++) {
                    size_t id = ID(i, j, k);
                    float x = i + ox, y = j + oy, z = k + oz;
                    float a = tri(U, x, y - .5f, z - .5f), b = tri(Vv, x - .5f, y, z - .5f), d = tri(Ww, x - .5f, y - .5f, z);
                    float mx = x - .5f * dt * a, my = y - .5f * dt * b, mz = z - .5f * dt * d;
                    a = tri(U, mx, my - .5f, mz - .5f);
                    b = tri(Vv, mx - .5f, my, mz - .5f);
                    d = tri(Ww, mx - .5f, my - .5f, mz);
                    bx[id] = dt * a;
                    by[id] = dt * b;
                    bz[id] = dt * d;
                    f[id] = tri(q, i - dt * a, j - dt * b, k - dt * d);
                }
            }
#pragma omp parallel for schedule(static)
        for (int k = W.z0; k < W.z1; k++)
            for (int j = 0; j < W.y1; j++) {
#pragma omp simd
                for (int i = W.x0; i < W.x1; i++) {
                    size_t id = ID(i, j, k);
                    float back = tri(f, i + bx[id], j + by[id], k + bz[id]);
                    float r = f[id] + .5f * (q[id] - back);
                    float lo, hi;
                    mm(q, i - bx[id], j - by[id], k - bz[id], lo, hi);
                    o[id] = min(max(r, lo), hi);
                }
            }
    }
    u.swap(u1);
    v.swap(v1);
    w.swap(w1);
}
static void paths(float dt) {
    const float *U = u.data(), *Vv = v.data(), *Ww = w.data();
    float *bx = dx.data(), *by = dy.data(), *bz = dz.data();
#pragma omp parallel for schedule(static)
    for (int k = W.z0; k < W.z1; k++)
        for (int j = 0; j < W.y1; j++) {
#pragma omp simd
            for (int i = W.x0; i < W.x1; i++) {
                size_t id = ID(i, j, k);
                float a = .5f * (U[id] + U[id + 1]), b = .5f * (Vv[id] + Vv[id + SX]), d = .5f * (Ww[id] + Ww[id + (size_t)SX * SY]);
                float x = i + .5f - .5f * dt * a, y = j + .5f - .5f * dt * b, z = k + .5f - .5f * dt * d;
                bx[id] = dt * tri(U, x, y - .5f, z - .5f);
                by[id] = dt * tri(Vv, x - .5f, y, z - .5f);
                bz[id] = dt * tri(Ww, x - .5f, y - .5f, z);
            }
        }
}
static void advectScalar(V& q) {
    const float* a = q.data();
    float *f = tmp.data(), *o = tmp2.data();
    const float *bx = dx.data(), *by = dy.data(), *bz = dz.data();
#pragma omp parallel for schedule(static)
    for (int k = W.z0; k < W.z1; k++)
        for (int j = 0; j < W.y1; j++) {
#pragma omp simd
            for (int i = W.x0; i < W.x1; i++) {
                size_t id = ID(i, j, k);
                f[id] = tri(a, i - bx[id], j - by[id], k - bz[id]);
            }
        }
#pragma omp parallel for schedule(static)
    for (int k = W.z0; k < W.z1; k++)
        for (int j = 0; j < W.y1; j++) {
#pragma omp simd
            for (int i = W.x0; i < W.x1; i++) {
                size_t id = ID(i, j, k);
                float back = tri(f, i + bx[id], j + by[id], k + bz[id]);
                float r = f[id] + .5f * (a[id] - back);
                float lo, hi;
                mm(a, i - bx[id], j - by[id], k - bz[id], lo, hi);
                o[id] = min(max(r, lo), hi);
            }
        }
    q.swap(tmp2);
}

// ---------------------------------------------------------------- pression : multigrille, p=0 sur les bords ouverts, sol imperméable
struct Lv {
    int nx, ny, nz;
    V p, r, t;
};
static vector<Lv> G;
static inline size_t LI(const Lv& g, int i, int j, int k) {
    return (size_t)(i + 1) + (size_t)(g.nx + 2) * ((j + 1) + (size_t)(g.ny + 2) * (k + 1));
}
static void ghosts(Lv& g) {  // sol : derivee nulle ; ailleurs p=0 a la face
    size_t sx = g.nx + 2;
#pragma omp parallel for
    for (int k = 0; k < g.nz; k++) {
        for (int i = 0; i < g.nx; i++) {
            g.p[LI(g, i, -1, k)] = g.p[LI(g, i, 0, k)];
            g.p[LI(g, i, g.ny, k)] = -g.p[LI(g, i, g.ny - 1, k)];
        }
        for (int j = 0; j < g.ny; j++) {
            g.p[LI(g, -1, j, k)] = -g.p[LI(g, 0, j, k)];
            g.p[LI(g, g.nx, j, k)] = -g.p[LI(g, g.nx - 1, j, k)];
        }
    }
    for (int j = 0; j < g.ny; j++)
        for (int i = 0; i < g.nx; i++) {
            g.p[LI(g, i, j, -1)] = -g.p[LI(g, i, j, 0)];
            g.p[LI(g, i, j, g.nz)] = -g.p[LI(g, i, j, g.nz - 1)];
        }
    (void)sx;
}
static void smooth(Lv& g, int n, float h2) {
    size_t sx = g.nx + 2, sz = sx * (g.ny + 2);
    for (int it = 0; it < n; it++)
        for (int c = 0; c < 2; c++) {
            ghosts(g);
#pragma omp parallel for schedule(static)
            for (int k = 0; k < g.nz; k++)
                for (int j = 0; j < g.ny; j++) {
                    float* q = &g.p[LI(g, 0, j, k)];
                    const float* r = &g.r[LI(g, 0, j, k)];
                    int s = (j + k + c) & 1;
#pragma GCC ivdep
                    for (int i = s; i < g.nx; i += 2)
                        q[i] = (q[i - 1] + q[i + 1] + q[i - (long)sx] + q[i + sx] + q[i - (long)sz] + q[i + sz] - h2 * r[i]) * (1.f / 6);
                }
        }
}
static void vcycle(int l, float h2) {
    Lv& g = G[l];
    if (l == (int)G.size() - 1) {
        smooth(g, 30, h2);
        return;
    }
    smooth(g, 2, h2);
    ghosts(g);
    size_t sx = g.nx + 2, sz = sx * (g.ny + 2);
#pragma omp parallel for schedule(static)
    for (int k = 0; k < g.nz; k++)
        for (int j = 0; j < g.ny; j++) {
            const float* q = &g.p[LI(g, 0, j, k)];
            const float* r = &g.r[LI(g, 0, j, k)];
            float* t = &g.t[LI(g, 0, j, k)];
            for (int i = 0; i < g.nx; i++)
                t[i] = r[i] - (q[i - 1] + q[i + 1] + q[i - (long)sx] + q[i + sx] + q[i - (long)sz] + q[i + sz] - 6 * q[i]) / h2;
        }
    Lv& c = G[l + 1];
#pragma omp parallel for schedule(static)
    for (int k = 0; k < c.nz; k++)
        for (int j = 0; j < c.ny; j++)
            for (int i = 0; i < c.nx; i++) {
                float s = 0;
                for (int a = 0; a < 8; a++)
                    s += g.t[LI(g, 2 * i + (a & 1), 2 * j + ((a >> 1) & 1), 2 * k + (a >> 2))];
                c.r[LI(c, i, j, k)] = s * .125f;
            }
    fill(c.p.begin(), c.p.end(), 0.f);
    vcycle(l + 1, h2 * 4);
    ghosts(c);
#pragma omp parallel for schedule(static)
    for (int k = 0; k < g.nz; k++)
        for (int j = 0; j < g.ny; j++)
            for (int i = 0; i < g.nx; i++) {
                int I = i >> 1, J = j >> 1, K = k >> 1, di = (i & 1) ? 1 : -1, dj = (j & 1) ? 1 : -1, dk = (k & 1) ? 1 : -1;
                float a = c.p[LI(c, I, J, K)], b = c.p[LI(c, I + di, J, K)], d = c.p[LI(c, I, J + dj, K)], e = c.p[LI(c, I, J, K + dk)];
                g.p[LI(g, i, j, k)] += .25f * (a + b + d + e) * 1.f;
            }
    smooth(g, 2, h2);
}
static float VM = 0;
static Win Wp = {0, 0, 0, 0, 0};
// bords ouverts : l'air qui sort garde son elan, et une bande de quelques cellules l'amortit
static void edges() {
#pragma omp parallel for
    for (int k = W.z0; k <= W.z1; k++)
        for (int j = 0; j <= W.y1; j++)
            for (int i = W.x0; i <= W.x1; i++) {
                if (i == W.x1 && i > 0)
                    u[ID(i, j, k)] = u[ID(i - 1, j, k)];
                if (k == W.z1 && k > 0)
                    w[ID(i, j, k)] = w[ID(i, j, k - 1)];
                if (j == W.y1)
                    v[ID(i, j, k)] = v[ID(i, j - 1, k)];
                int e = min(min(i - W.x0, W.x1 - i), min(min(k - W.z0, W.z1 - k), W.y1 - j));
                if (e < 5) {
                    float g = .86f + .028f * e;
                    size_t id = ID(i, j, k);
                    u[id] *= g;
                    v[id] *= g;
                    w[id] *= g;
                }
            }
}
static void project(float dt, int cycles) {
    edges();
    int nx = W.x1 - W.x0, ny = W.y1, nz = W.z1 - W.z0;
    if (memcmp(&W, &Wp, sizeof W)) {  // nouvelle fenetre : nouvelles grilles
        G.clear();
        int a = nx, b = ny, c = nz;
        while (true) {
            Lv g;
            g.nx = a;
            g.ny = b;
            g.nz = c;
            size_t n = (size_t)(a + 2) * (b + 2) * (c + 2);
            g.p.assign(n, 0);
            g.r.assign(n, 0);
            g.t.assign(n, 0);
            G.push_back(move(g));
            if (a % 2 || b % 2 || c % 2 || min(a, min(b, c)) <= 6)
                break;
            a /= 2;
            b /= 2;
            c /= 2;
        }
        Lv& g = G[0];
#pragma omp parallel for
        for (int k = 0; k < nz; k++)
            for (int j = 0; j < ny; j++)
                for (int i = 0; i < nx; i++)
                    g.p[LI(g, i, j, k)] = p[ID(i + W.x0, j, k + W.z0)];
        Wp = W;
    }
    Lv& g = G[0];
    size_t sz = (size_t)SX * SY;
#pragma omp parallel for
    for (int k = 0; k < nz; k++)
        for (int j = 0; j < ny; j++)
            for (int i = 0; i < nx; i++) {
                size_t id = ID(i + W.x0, j, k + W.z0);
                g.r[LI(g, i, j, k)] = (u[id + 1] - u[id] + v[id + SX] - v[id] + w[id + sz] - w[id] - rhs[id]);
            }
    for (int c = 0; c < cycles; c++)
        vcycle(0, 1.f);
    ghosts(g);
#pragma omp parallel for
    for (int k = 0; k <= nz; k++)
        for (int j = 0; j <= ny; j++)
            for (int i = 0; i <= nx; i++) {
                size_t id = ID(i + W.x0, j, k + W.z0);
                size_t l = LI(g, i, j, k);
                size_t lx = g.nx + 2, lz = lx * (g.ny + 2);
                if (j < ny && k < nz)
                    u[id] -= g.p[l] - g.p[l - 1];
                if (i < nx && k < nz) {
                    if (j == 0)
                        v[id] = 0;
                    else
                        v[id] -= g.p[l] - g.p[l - lx];
                }
                if (i < nx && j < ny)
                    w[id] -= g.p[l] - g.p[l - lz];
            }
#pragma omp parallel for
    for (int k = 0; k < nz; k++)
        for (int j = 0; j < ny; j++)
            for (int i = 0; i < nx; i++)
                p[ID(i + W.x0, j, k + W.z0)] = g.p[LI(g, i, j, k)];
}

// ---------------------------------------------------------------- forces
// un anneau tourbillonnant, celui que la bulle chaude forme en montant : on l'entretient au debut
static float ringForce = 0;
static float ringY = 0, ringA = 0;
static void ring(float dt, float h, float t) {
    double m = 0, my = 0, mr = 0;
    float cx = NX * .5f, cz = NZ * .5f;
#pragma omp parallel for reduction(+ : m, my, mr)
    for (int k = W.z0; k < W.z1; k++)
        for (int j = 0; j < W.y1; j++)
            for (int i = W.x0; i < W.x1; i++) {
                size_t id = ID(i, j, k);
                float q = max(0.f, B[id] - .05f);
                if (q > 0) {
                    float x = i + .5f - cx, z = k + .5f - cz;
                    m += q;
                    my += q * (j + .5f);
                    mr += q * sqrtf(x * x + z * z);
                }
            }
    if (m <= 0)
        return;
    ringY = my / m;
    ringA = 1.05f * mr / m;
    float s = .42f * ringA, f = ringForce * expf(-t / (float)par("ringlast", 3.5)) / h;
    if (f < 1e-4f)
        return;
#pragma omp parallel for
    for (int k = W.z0; k < W.z1; k++)
        for (int j = 1; j < W.y1; j++)
            for (int i = W.x0; i < W.x1; i++) {
                size_t id = ID(i, j, k);
                float x = i + .5f - cx, z = k + .5f - cz, r = sqrtf(x * x + z * z) + 1e-3f, a = r - ringA, b = j + .5f - ringY;
                float g = (a * a + b * b) / (2 * s * s);
                if (g > 6)
                    continue;
                g = f * dt * expf(-g) / s;
                v[id] -= g * a;
                u[id] += g * b * x / r;
                w[id] += g * b * z / r;
            }
}
static void forces(float dt, float buoy, float weight, float conf) {
    size_t sz = (size_t)SX * SY;
    const V& H = B.empty() ? T : B;
    FORK for (int j = 1; j < W.y1; j++) for (int i = W.x0; i < W.x1; i++) {
        size_t id = ID(i, j, k);
        float t = .5f * (H[id] + H[id - SX]), s = .5f * (S[id] + S[id - SX]), d = .5f * (D[id] + D[id - SX]);
        v[id] += dt * (buoy * t - weight * (s + 4 * d));
    }
    if (conf <= 0)
        return;
    // confinement : rend aux petits tourbillons ce que la grille leur prend
    V &ox = u1, &oy = v1, &oz = w1;
    FORK for (int j = 1; j < W.y1 - 1; j++) for (int i = max(W.x0, 1); i < W.x1 - 1; i++) {
        if (k < 1 || k >= NZ - 1)
            continue;
        size_t id = ID(i, j, k);
        auto cu = [&](size_t q) { return .5f * (u[q] + u[q + 1]); };
        auto cv = [&](size_t q) { return .5f * (v[q] + v[q + SX]); };
        auto cw = [&](size_t q) { return .5f * (w[q] + w[q + sz]); };
        float a = .5f * (cw(id + SX) - cw(id - SX) - cv(id + sz) + cv(id - sz)),
              b = .5f * (cu(id + sz) - cu(id - sz) - cw(id + 1) + cw(id - 1)),
              c = .5f * (cv(id + 1) - cv(id - 1) - cu(id + SX) + cu(id - SX));
        ox[id] = a;
        oy[id] = b;
        oz[id] = c;
        vort[id] = sqrtf(a * a + b * b + c * c);
    }
    V &fx = dx, &fy = dy, &fz = dz;
    FORK for (int j = 2; j < W.y1 - 2; j++) for (int i = max(W.x0, 2); i < W.x1 - 2; i++) {
        if (k < 2 || k >= NZ - 2)
            continue;
        size_t id = ID(i, j, k);
        float gx = vort[id + 1] - vort[id - 1], gy = vort[id + SX] - vort[id - SX], gz = vort[id + sz] - vort[id - sz];
        float l = 1.f / (sqrtf(gx * gx + gy * gy + gz * gz) + 1e-4f);
        gx *= l;
        gy *= l;
        gz *= l;
        float m = conf * min(1.f, (S[id] + D[id]) * 6 + T[id] * 3) * min(1.f, 25.f / (vort[id] + 1e-3f));
        fx[id] = m * (gy * oz[id] - gz * oy[id]);
        fy[id] = m * (gz * ox[id] - gx * oz[id]);
        fz[id] = m * (gx * oy[id] - gy * ox[id]);
    }
    FORK for (int j = 3; j < W.y1 - 3; j++) for (int i = max(W.x0, 3); i < W.x1 - 3; i++) {
        if (k < 3 || k >= NZ - 3)
            continue;
        size_t id = ID(i, j, k);
        u[id] += dt * .5f * (fx[id] + fx[id - 1]);
        v[id] += dt * .5f * (fy[id] + fy[id - SX]);
        w[id] += dt * .5f * (fz[id] + fz[id - sz]);
    }
}
static void cool(float dt, float rad, float mix, float fade, float t) {
    FORK for (int j = 0; j < W.y1; j++) {
#pragma omp simd
        for (int i = W.x0; i < W.x1; i++) {
            size_t id = ID(i, j, k);
            float a = max(T[id], 0.f);
            float a3 = a * a * a;
            float in = min(1.f, max(0.f, (S[id] - .30f) * 1.7f));
            in = in * in * (3 - 2 * in);
            a = a / cbrtf(1.f + 3.f * rad * (1.f - .90f * in) * dt * a3);
            T[id] = a * (1.f - mix * (1.f - .7f * in) * dt);
            S[id] = max(S[id] - fade * dt, 0.f);
            D[id] = max(D[id] - fade * dt, 0.f);
        }
    }
}

// une diffusion infime : elle efface les stries d'une cellule que laisse le transport, rien de plus
static void soften(V& q, float k_) {
    const float* a = q.data();
    float* o = tmp2.data();
    const size_t sz = (size_t)SX * SY;
#pragma omp parallel for schedule(static)
    for (int k = W.z0; k < W.z1; k++)
        for (int j = 0; j < W.y1; j++) {
#pragma omp simd
            for (int i = W.x0; i < W.x1; i++) {
                size_t id = ID(i, j, k);
                float c = a[id];
                float s =
                    (i > 0 ? a[id - 1] : c) + a[id + 1] + (j > 0 ? a[id - SX] : c) + a[id + SX] + (k > 0 ? a[id - sz] : c) + a[id + sz];
                o[id] = c + k_ * (s - 6 * c);
            }
        }
    q.swap(tmp2);
}

// ---------------------------------------------------------------- combustible : des particules qui brulent en vol
struct Part {
    float x, y, z, vx, vy, vz, m, tb, t0, kind, drag;
};
static vector<Part> Q;
static void burn(float t, float dt, float h, float gravity, float vol, float soot, float dustVol) {
    fill(rhs.begin(), rhs.end(), 0.f);
    size_t sz = (size_t)SX * SY;
    static V dT, dS, dD, mU, mV, mW, mM;
    if (dT.empty())
        for (V* q : {&dT, &dS, &dD, &mU, &mV, &mW, &mM})
            q->assign(TOT, 0.f);
    const float K = (float)par("mass", .10) / (h * h * h);
    vector<size_t> touched;
    touched.reserve(Q.size() * 8);
    for (auto& q : Q) {
        if (t < q.t0 || q.m <= 0)
            continue;
        float gx = q.x / h, gy = q.y / h, gz = q.z / h;
        if (gx < 2 || gx > NX - 3 || gz < 2 || gz > NZ - 3 || gy > NY - 3) {
            q.m = 0;
            continue;
        }
        float a = tri(u.data(), gx, gy - .5f, gz - .5f) * h, b = tri(v.data(), gx - .5f, gy, gz - .5f) * h,
              c = tri(w.data(), gx - .5f, gy - .5f, gz) * h;
        float e = 1 - expf(-q.drag * dt);
        float ix = (a - q.vx) * e, iy = (b - q.vy) * e, iz = (c - q.vz) * e;
        q.vx += ix;
        q.vy += iy - gravity * dt * (q.kind > 0 ? 1.f : .3f);
        q.vz += iz;
        q.x += q.vx * dt;
        q.y += q.vy * dt;
        q.z += q.vz * dt;
        if (q.y < .5f * h) {
            q.y = .5f * h;
            q.vy = fabsf(q.vy) * .2f;
            q.vx *= .7f;
            q.vz *= .7f;
        }
        float dm = q.m * (1 - expf(-dt / q.tb));
        q.m -= dm;
        if (q.m < 1e-9f) {
            q.m = 0;
        }
        if (!(q.x > 3 * h && q.x < (NX - 4) * h && q.z > 3 * h && q.z < (NZ - 4) * h && q.y < (NY - 4) * h)) {
            q.m = 0;
            continue;
        }
        gx = q.x / h - .5f;
        gy = max(q.y / h - .5f, 0.f);
        gz = q.z / h - .5f;
        int i = (int)gx, j = (int)gy, k = (int)gz;
        float fx = gx - i, fy = gy - j, fz = gz - k;
        size_t id = ID(i, j, k);
        float vv = dm * (q.kind > 0 ? dustVol : vol) / (h * h * h);
        for (int n = 0; n < 8; n++) {
            size_t d = id + (n & 1) + ((n >> 1) & 1) * SX + (n >> 2) * sz;
            float wg = ((n & 1) ? fx : 1 - fx) * (((n >> 1) & 1) ? fy : 1 - fy) * ((n >> 2) ? fz : 1 - fz);
            if (q.kind > 0)
                dD[d] += wg * vv;
            else {
                dT[d] += wg * vv;
                dS[d] += wg * vv * soot;
            }
            // l'elan passe au gaz ; les particules d'une meme cellule se partagent le travail
            float mom = wg * q.drag * dt * q.m * K;
            mU[d] += mom * q.vx / h;
            mV[d] += mom * q.vy / h;
            mW[d] += mom * q.vz / h;
            mM[d] += mom;
            touched.push_back(d);
        }
    }
    for (size_t d : touched) {
        if (mM[d] > 0) {
            float g = 1.f / (1 + mM[d]);
            u[d] = (u[d] + mU[d]) * g;
            v[d] = (v[d] + mV[d]) * g;
            w[d] = (w[d] + mW[d]) * g;
            mU[d] = mV[d] = mW[d] = mM[d] = 0;
        }
        float a = dT[d], s = dS[d], b = dD[d];
        if (a + b <= 0)
            continue;
        float vol_ = a;
        float k = 1.f / (1 + a + b * .15f);
        T[d] = (T[d] + a * 1.05f) * k;
        S[d] = (S[d] + s) * k;
        D[d] = (D[d] + b) * k;
        rhs[d] = min(vol_ + b * .15f, .9f) / dt;
        dT[d] = dS[d] = dD[d] = 0;
    }
}

static float hsh(int x, int y, int z) {
    unsigned n = x * 374761393u + y * 668265263u + z * 2147483647u * 3u + z * 1274126177u;
    n = (n ^ (n >> 13)) * 1274126177u;
    return ((n ^ (n >> 16)) & 0xffffff) / 16777216.f;
}
static void writeVol(const char* dir, int f, float t) {
    // T, S, D et la vitesse projetee, sur 8 et 16 bits, reduits a la fenetre
    char nm[512];
    snprintf(nm, 512, "%s/v%03d.bin", dir, f);
    FILE* o = fopen(nm, "wb");
    int hd[8] = {W.x1 - W.x0, W.y1, W.z1 - W.z0, W.x0, W.z0, NX, NY, NZ};
    fwrite(hd, 4, 8, o);
    fwrite(&t, 4, 1, o);
    size_t n = (size_t)hd[0] * hd[1] * hd[2];
    vector<unsigned char> a(n * 2);
    vector<unsigned short> tt(n);
    size_t q = 0;
    for (int k = W.z0; k < W.z1; k++)
        for (int j = 0; j < W.y1; j++)
            for (int i = W.x0; i < W.x1; i++, q++) {
                size_t id = ID(i, j, k);
                tt[q] = (unsigned short)min(65535.f, max(0.f, T[id]) * 50000 + .5f);
                a[q] = (unsigned char)min(255.f, sqrtf(max(0.f, S[id])) * 200 + .5f);
                a[n + q] = (unsigned char)min(255.f, sqrtf(max(0.f, D[id])) * 200 + .5f);
            }
    fwrite(tt.data(), 2, n, o);
    fwrite(a.data(), 1, a.size(), o);
    // vitesse, une cellule sur deux
    int hx = hd[0] / 2, hy = hd[1] / 2, hz = hd[2] / 2;
    vector<float> vel((size_t)hx * hy * hz * 2);
    q = 0;
    for (int k = 0; k < hz; k++)
        for (int j = 0; j < hy; j++)
            for (int i = 0; i < hx; i++) {
                size_t id = ID(W.x0 + 2 * i, 2 * j, W.z0 + 2 * k);
                vel[q++] = u[id];
                vel[q++] = v[id];
            }
    fwrite(vel.data(), 4, vel.size(), o);
    fclose(o);
}
int main(int c, char** a) {
    string dir = a[1];
    for (int i = 2; i < c; i++) {
        string s = a[i];
        size_t e = s.find('=');
        P[s.substr(0, e)] = atof(s.c_str() + e + 1);
    }
    double cells = par("cells", 40);
    float h = 1.f / cells;
    NX = ((int)(par("wide", 5) * cells) + 15) / 16 * 16;
    NZ = NX;
    NY = ((int)(par("tall", 5) * cells) + 15) / 16 * 16;
    alloc();
    printf("grille %d x %d x %d\n", NX, NY, NZ);
    mt19937 rg((int)par("seed", 1));
    auto U = [&](float x, float y) { return x + (y - x) * (rg() % 1000003) / 1000003.f; };
    auto N = [&]() { return (U(0, 1) + U(0, 1) + U(0, 1) + U(0, 1) - 2) * 1.732f; };
    float cx = NX * h * .5f, cz = NZ * h * .5f, cy = par("height", .22);
    int nb = (int)par("body", 26000), nf = (int)par("fingers", 22);
    double fast = par("speed", 9);
    float sumM = 0;
    auto dir3 = [&](float up0, float up1, float& X, float& Y, float& Z) {
        float y = U(up0, up1), r = sqrtf(max(0.f, 1 - y * y)), q = U(0, 6.2832f);
        X = r * cosf(q);
        Y = y;
        Z = r * sinf(q);
    };
    // le corps : un nuage bosselle, plusieurs foyers decales
    int foci = (int)par("foci", 9);
    vector<array<float, 5>> fo;
    for (int i = 0; i < foci; i++) {
        float X, Y, Z;
        dir3(par("focilow", -.1), 1, X, Y, Z);
        float r = U(.0f, .20f);
        fo.push_back({X * r, Y * r, Z * r, U(.5f, 1.25f), U(.0f, .035f)});
    }
    for (int n = 0; n < nb; n++) {
        auto& f = fo[rg() % foci];
        float X, Y, Z;
        dir3(par("bodylow", -.25), 1, X, Y, Z);
        float r = .10f * cbrtf(U(0, 1));
        Part q;
        q.x = cx + f[0] + X * r;
        q.y = max(cy + f[1] + Y * r, h);
        q.z = cz + f[2] + Z * r;
        float s = fast * f[3] * (.35f + .65f * U(0, 1)) * (1 + .25f * N());
        float bx = X + f[0] * 2.5f, by = Y + f[1] * 2.5f + .12f, bz = Z + f[2] * 2.5f;
        q.vx = bx * s;
        q.vy = by * s;
        q.vz = bz * s;
        q.m = U(.5f, 1.5f);
        q.tb = par("burn", .055) * U(.5f, 1.8f);
        q.t0 = f[4];
        q.kind = 0;
        q.drag = par("drag", 16) * U(.6f, 1.6f);
        Q.push_back(q);
        sumM += q.m;
    }
    // les doigts : des paquets lances plus loin, qui trainent leur feu et leur suie
    for (int i = 0; i < nf; i++) {
        float X, Y, Z;
        dir3(par("fingerlow", .10), .98f, X, Y, Z);
        float s0 = fast * U(1.1f, 2.3f), wd = U(.05f, .13f) * (float)par("tight", 1);
        int m = (int)(U(160, 520) * par("fingermass", 1));
        for (int n = 0; n < m; n++) {
            Part q;
            float k = U(.35f, 1);
            q.x = cx + X * .1f + N() * .02f;
            q.y = max(cy + Y * .1f + N() * .02f, h);
            q.z = cz + Z * .1f + N() * .02f;
            q.vx = (X + N() * wd) * s0 * k;
            q.vy = (Y + N() * wd) * s0 * k;
            q.vz = (Z + N() * wd) * s0 * k;
            q.m = U(.4f, 1.2f);
            q.tb = .13f * U(.5f, 1.7f);
            q.t0 = U(0, .012f);
            q.kind = 0;
            q.drag = 5.5f * U(.6f, 1.5f);
            Q.push_back(q);
            sumM += q.m;
        }
    }
    float share = 1.f / sumM;
    for (auto& q : Q)
        q.m *= share;
    // la terre arrachee
    int nd = (int)par("dirt", 0);
    if (nd > 0) {
        float sd = 0;
        size_t from = Q.size();
        int jets = (int)par("dirtjets", 26);
        for (int i = 0; i < jets; i++) {
            float X, Y, Z;
            dir3(par("dirtlow", .35), par("dirthigh", .97), X, Y, Z);
            float s0 = fast * U(.8f, 2.4f) * (.5f + .7f * Y), wd = U(.035f, .10f) * (float)par("dirtwide", 1);
            int m = nd / jets;
            for (int n = 0; n < m; n++) {
                Part q;
                float k = powf(U(0.03f, 1), .7f);
                q.x = cx + X * .12f + N() * (float)par("dirtfoot", .05);
                q.y = h * 2 + fabsf(N()) * (float)par("dirtrise", 0);
                q.z = cz + Z * .12f + N() * (float)par("dirtfoot", .05);
                q.vx = (X + N() * wd) * s0 * k;
                q.vy = (Y + N() * wd) * s0 * k;
                q.vz = (Z + N() * wd) * s0 * k;
                q.m = U(.3f, 1.3f);
                q.tb = .28f * U(.4f, 2.f);
                q.t0 = U(0, .02f);
                q.kind = 1;
                q.drag = 3.2f * U(.5f, 1.8f);
                Q.push_back(q);
                sd += q.m;
            }
        }
        for (size_t i = from; i < Q.size(); i++)
            Q[i].m /= sd;
    }
    bool nuke = par("nuke", 0) > 0;
    if (nuke) {
        Q.clear();
        float hy = par("height", 1.05), bump = par("bump", .16), lay = par("layer", .16), far = par("layerfar", 3.2);
#pragma omp parallel for
        for (int k = 0; k < NZ; k++)
            for (int j = 0; j < NY; j++)
                for (int i = 0; i < NX; i++) {
                    float x = (i + .5f) * h - cx, y = (j + .5f) * h, z = (k + .5f) * h - cz;
                    float n = 0, a = 1, fr = 2.1f;
                    for (int o = 0; o < 4; o++) {
                        float X = x * fr + 31.7f * o, Y = y * fr + 11.3f * o, Z = z * fr + 5.1f * o;
                        int I = (int)floorf(X), J = (int)floorf(Y), K = (int)floorf(Z);
                        float A = X - I, B = Y - J, C = Z - K;
                        A = A * A * (3 - 2 * A);
                        B = B * B * (3 - 2 * B);
                        C = C * C * (3 - 2 * C);
                        float q = 0;
                        for (int m = 0; m < 8; m++)
                            q += ((m & 1) ? A : 1 - A) * ((m & 2) ? B : 1 - B) * ((m & 4) ? C : 1 - C) *
                                 (hsh(I + (m & 1) + (int)par("seed", 1) * 57, J + ((m >> 1) & 1), K + (m >> 2)) * 2 - 1);
                        n += a * q;
                        a *= .55f;
                        fr *= 2.05f;
                    }
                    float d = sqrtf(x * x + (y - hy) * (y - hy) + z * z), e = 1 + bump * n;
                    float in = min(1.f, max(0.f, (e - d) * cells_(h) * .5f + .5f));
                    size_t id = ID(i, j, k);
                    T[id] = in * (1.0f + .05f * n);
                    B[id] = in;
                    S[id] = in * (float)par("soot", .55) * (1 + .35f * n);
                    float r = sqrtf(x * x + z * z);
                    float top = lay * (1 + .8f * n) * max(0.f, 1 - r / far) * 1.6f;
                    D[id] =
                        (1 - in) * min(1.f, max(0.f, (top - y) * cells_(h) * .4f + .5f)) * (r < far ? 1.f : 0.f) * (float)par("dust", .9);
                }
    }
    // une boule de plasma pour les armes a energie : rien ne monte, tout bouillonne sur place
    bool plasma = par("plasma", 0) > 0;
    float py = NY * h * .5f;
    if (plasma) {
        Q.clear();
#pragma omp parallel for
        for (int k = 0; k < NZ; k++)
            for (int j = 0; j < NY; j++)
                for (int i = 0; i < NX; i++) {
                    float x = (i + .5f) * h - cx, y = (j + .5f) * h - py, z = (k + .5f) * h - cz;
                    float d = sqrtf(x * x + y * y + z * z);
                    float in = min(1.f, max(0.f, (1.f - d) * cells_(h) * .5f + .5f));
                    size_t id = ID(i, j, k);
                    T[id] = in;
                    S[id] = in;
                }
    }
    int frames = (int)par("frames", 64);
    double end = par("end", 5), pw = par("pow", 1.7);
    int stopAt = (int)par("stop", frames);
    double t = 0;
    int f = 0, step = 0;
    float R0 = .5;
    auto grow = [&]() {  // la fenetre suit l'explosion, par blocs de 16 cellules
        int x0 = NX, x1 = 0, z0 = NZ, z1 = 0, y1 = 0;
#pragma omp parallel for reduction(min : x0, z0) reduction(max : x1, z1, y1)
        for (int k = W.z0; k < W.z1; k++)
            for (int j = 0; j < W.y1; j++)
                for (int i = W.x0; i < W.x1; i++) {
                    size_t id = ID(i, j, k);
                    if (T[id] > .02f || S[id] > .004f || D[id] > .004f) {
                        x0 = min(x0, i);
                        x1 = max(x1, i);
                        z0 = min(z0, k);
                        z1 = max(z1, k);
                        y1 = max(y1, j);
                    }
                }
        int m = (int)(.45 * cells) + 6;
        if (x1 < x0) {
            return;
        }
        Win n;
        n.x0 = max(0, min(W.x0, (x0 - m) / 16 * 16));
        n.x1 = min(NX, max(W.x1, (x1 + m + 15) / 16 * 16));
        n.z0 = max(0, min(W.z0, (z0 - m) / 16 * 16));
        n.z1 = min(NZ, max(W.z1, (z1 + m + 15) / 16 * 16));
        n.y1 = min(NY, max(W.y1, (y1 + m + 15) / 16 * 16));
        // memes dimensions divisibles par 32 pour la multigrille
        while ((n.x1 - n.x0) % 32) {
            if (n.x0 > 0)
                n.x0 -= 16;
            else if (n.x1 < NX)
                n.x1 += 16;
            else
                break;
        }
        while ((n.z1 - n.z0) % 32) {
            if (n.z0 > 0)
                n.z0 -= 16;
            else if (n.z1 < NZ)
                n.z1 += 16;
            else
                break;
        }
        while (n.y1 % 32 && n.y1 < NY)
            n.y1 += 16;
        W = n;
    };
    {
        int m = (int)(R0 * cells + 15) / 16 * 16;
        W.x0 = max(0, NX / 2 - m);
        W.x1 = min(NX, NX / 2 + m);
        W.z0 = W.x0;
        W.z1 = W.x1;
        W.y1 = min(NY, 2 * m);
    }
    // l'air n'est jamais immobile : une turbulence douce, sans divergence, a deux echelles
    {
        double amp = par("turb", .55);
        if (amp > 0) {
            auto lat = [&](int c, int x, int y, int z) { return hsh(x * 7 + c * 131 + (int)par("seed", 1) * 17, y, z) * 2 - 1; };
            auto noise = [&](int c, float x, float y, float z) {
                int i = (int)floorf(x), j = (int)floorf(y), k = (int)floorf(z);
                float a = x - i, b = y - j, d = z - k;
                a = a * a * (3 - 2 * a);
                b = b * b * (3 - 2 * b);
                d = d * d * (3 - 2 * d);
                float r = 0;
                for (int n = 0; n < 8; n++)
                    r += ((n & 1) ? a : 1 - a) * ((n & 2) ? b : 1 - b) * ((n & 4) ? d : 1 - d) *
                         lat(c, i + (n & 1), j + ((n >> 1) & 1), k + (n >> 2));
                return r;
            };
            V &A = dx, &B = dy, &C_ = dz;
#pragma omp parallel for
            for (int k = 0; k <= NZ; k++)
                for (int j = 0; j <= NY; j++)
                    for (int i = 0; i <= NX; i++) {
                        size_t id = ID(i, j, k);
                        float x = i * h, y = j * h, z = k * h;
                        float r[3];
                        for (int c = 0; c < 3; c++)
                            r[c] = noise(c, x * 1.3f, y * 1.3f, z * 1.3f) + .5f * noise(c + 3, x * 3.1f, y * 3.1f, z * 3.1f);
                        float g = min(1.f, y * 2);
                        A[id] = r[0] * g;
                        B[id] = r[1] * g;
                        C_[id] = r[2] * g;
                    }
            float q = amp / 2.4f / (h * h);
            size_t sz = (size_t)SX * SY;
#pragma omp parallel for
            for (int k = 0; k < NZ; k++)
                for (int j = 0; j < NY; j++)
                    for (int i = 0; i < NX; i++) {
                        size_t id = ID(i, j, k);
                        u[id] = q * ((C_[id + SX] - C_[id]) - (B[id + sz] - B[id]));
                        v[id] = j ? q * ((A[id + sz] - A[id]) - (C_[id + 1] - C_[id])) : 0;
                        w[id] = q * ((B[id + 1] - B[id]) - (A[id + SX] - A[id]));
                    }
            float vm = 0;
            for (size_t i = 0; i < TOT; i++)
                vm = max(vm, fabsf(u[i]) * h);
            printf("turbulence max %.2f R/s\n", vm);
        }
    }
    if (nuke) {
        int m = min(NX / 2, (int)((par("layerfar", 3.2) + .6) * cells + 15) / 16 * 16);
        W.x0 = NX / 2 - m;
        W.x1 = NX / 2 + m;
        W.z0 = W.x0;
        W.z1 = W.x1;
        W.y1 = min(NY, (int)(3.4 * cells + 31) / 32 * 32);
    }
    if (plasma) {
        W.x0 = 0;
        W.x1 = NX;
        W.z0 = 0;
        W.z1 = NZ;
        W.y1 = NY;
    }
    // le brassage qu'entretient le coeur : un champ de tourbillons qui change lentement
    auto stir = [&](float dt, float t) {
        float amp = par("stir", 9) * dt / h;
        const int M = 18;
        static vector<array<float, 8>> m;
        if (m.empty())
            for (int i = 0; i < M; i++) {
                float X, Y, Z;
                dir3(-1, 1, X, Y, Z);
                float a, b, c_;
                dir3(-1, 1, a, b, c_);
                float k = U((float)par("stirlow", 3), (float)par("stirhigh", 9));
                float vx = Y * c_ - Z * b, vy = Z * a - X * c_, vz = X * b - Y * a, l = 1.f / (sqrtf(vx * vx + vy * vy + vz * vz) + 1e-3f);
                m.push_back({X * k, Y * k, Z * k, vx * l, vy * l, vz * l, U(0, 6.28f), U(-3, 3)});
            }
#pragma omp parallel for schedule(static)
        for (int k = 0; k < NZ; k++)
            for (int j = 1; j < NY; j++)
                for (int i = 0; i < NX; i++) {
                    float x = (i + .5f) * h - cx, y = (j + .5f) * h - py, z = (k + .5f) * h - cz;
                    float d = sqrtf(x * x + y * y + z * z);
                    if (d > 1.05f)
                        continue;
                    float g = amp * min(1.f, (1.05f - d) * 4);
                    float a = 0, b = 0, c_ = 0;
                    for (auto& q : m) {
                        float s = sinf(q[0] * x + q[1] * y + q[2] * z + q[6] + q[7] * t);
                        a += q[3] * s;
                        b += q[4] * s;
                        c_ += q[5] * s;
                    }
                    size_t id = ID(i, j, k);
                    u[id] += g * a * .25f;
                    v[id] += g * b * .25f;
                    w[id] += g * c_ * .25f;
                }
    };
    auto feed = [&](float dt) {
        float heat = par("feed", 5), skin = par("skin", 9);
#pragma omp parallel for schedule(static)
        for (int k = 0; k < NZ; k++)
            for (int j = 0; j < NY; j++)
                for (int i = 0; i < NX; i++) {
                    float x = (i + .5f) * h - cx, y = (j + .5f) * h - py, z = (k + .5f) * h - cz;
                    float d = sqrtf(x * x + y * y + z * z);
                    size_t id = ID(i, j, k);
                    float core = min(1.f, max(0.f, (.86f - d) * 6));
                    T[id] += (1.f - T[id]) * (1 - expf(-heat * core * dt));
                    float rim = min(1.f, max(0.f, (d - .80f) * 5));
                    T[id] *= expf(-skin * rim * dt * T[id] * T[id]);
                    float out = max(0.f, d - 1.02f);
                    float e = expf(-out * (float)par("outer", 60) * dt);
                    T[id] *= e;
                    S[id] *= e;
                    S[id] += (1.f - S[id]) * (1 - expf(-12 * dt)) * (d < .97f ? 1.f : 0.f);
                    if (d > 1.0f) {
                        float q = expf(-3 * dt);
                        u[id] *= q;
                        v[id] *= q;
                        w[id] *= q;
                    }
                }
    };
    auto T0 = chrono::steady_clock::now();
    float buoy = par("buoy", 6.5), rad = par("rad", 4.2), mix = par("mix", .10), conf = par("conf", 7), vol = par("vol", 2.4),
          soot = par("soot", 1.0), fade0 = par("fade", .012), weight = par("weight", .25), wind = par("wind", 0);
    while (f < frames && f < stopAt) {
        double next = par("begin", 0) + end * pow((f + (f == 0 ? .35 : 0.)) / (double)(frames - 1), pw);
        if (t >= next - 1e-7) {
            writeVol(dir.c_str(), f, t);
            double el = chrono::duration<double>(chrono::steady_clock::now() - T0).count();
            if (f % 6 == 0 || f == frames - 1) {
                printf("image %d t=%.3f pas %d fenetre %dx%dx%d vitesse %.1f  %.0fs\n", f, t, step, W.x1 - W.x0, W.y1, W.z1 - W.z0, VM * h,
                       el);
                fflush(stdout);
            }
            f++;
            continue;
        }
        float vm = 1;
#pragma omp parallel for reduction(max : vm)
        for (int k = W.z0; k < W.z1; k++)
            for (int j = 0; j < W.y1; j++)
                for (int i = W.x0; i < W.x1; i++) {
                    size_t id = ID(i, j, k);
                    vm = max(vm, max(fabsf(u[id]), max(fabsf(v[id]), fabsf(w[id]))));
                }
        VM = vm;
        float dt = min({par("cfl", 2.5) / vm, .03, next - t});
        if (t < .05)
            dt = min(dt, .0022f);
        burn(t, dt, h, 9.8f / 5, vol, soot, par("dirtvol", .5));
        if (nuke) {
            ringForce = par("ring", 1.2);
            ring(dt, h, t);
        }
        if (plasma)
            stir(dt, t);
        forces(dt, buoy / h, weight / h, conf);
// la vitesse est en cellules par seconde
#pragma omp parallel for
        for (size_t i = 0; i < TOT; i++)
            rhs[i] *= 1.f;
        project(dt, t < .3 ? 3 : 2);
        paths(dt);
        advectScalar(T);
        advectScalar(S);
        advectScalar(D);
        if (nuke) {
            advectScalar(B);
            float ga = par("strat", .035) * h * dt;
            FORK for (int j = 0; j < W.y1; j++) for (int i = W.x0; i < W.x1; i++) {
                size_t id = ID(i, j, k);
                B[id] -= ga * .5f * (v[id] + v[id + SX]) * min(1.f, (j * h) * .5f);
            }
        }
        advectVel(dt);
        if (par("diff", 0) > 0) {
            float q = par("diff", 0);
            soften(S, q);
            soften(D, q);
            soften(T, q);
        }
        if (plasma)
            feed(dt);
        cool(dt, rad, mix, t > end * .35 ? fade0 * (1 + 3 * (t / end)) : 0, t);
        t += dt;
        step++;
        if (!plasma && step % 2 == 0)
            grow();
    }
    return 0;
}
