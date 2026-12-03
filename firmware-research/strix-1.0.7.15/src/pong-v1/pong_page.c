/* Pong device glue for Strix OS 1.0.7.15 — timer loop, crown/keypad input, and
 * the page open/close path. Binding draft, NOT installed hooks (same status as
 * menu8-native-lvgl.c). Compiles for the firmware ABI; the launch trampoline and
 * the exact timer/keypad signatures need on-device bring-up (marked ABI?).
 *
 * Mutable state lives only in the heap-allocated PongPage (no writable globals).
 */
#include "pong_core.h"

/* From pong_native.c */
typedef struct PongView PongView;
PongView *pong_view_create(void *page_root);
void      pong_view_destroy(PongView *);
void      pong_view_render(PongView *, const PongState *);

/* ---- stock services (addresses from ../../link.ld) ---- */
extern void *stream_memalign(uint32_t, uint32_t);
extern void  stream_free(void*);
extern void  stream_invalidate(void*);
/* timer API — ABI? arg order/handle type confirmed on device. Declared to match
 * how menu8's runtime drives periodic redraws. */
extern void *stream_timer_create(void (*cb)(void*), void *user, uint32_t period_ms);
extern void  stream_timer_period(void *timer, uint32_t period_ms);
extern void  stream_timer_delete(void *timer);
extern uint32_t tap_random(void);

/* Normalized crown directions the stock wheel adapter delivers (see menu8 sidecar:
 * forward/backward are already direction-normalized, not a raw crown sign). */
enum { PONG_WHEEL_FWD = 1, PONG_WHEEL_BACK = -1 };
/* Stock keypad codes (ABI? confirm: these mirror the TGR1 confirm/back values). */
enum { PONG_KEY_CONFIRM = 0x3a, PONG_KEY_BACK = 0x3b };

#define PONG_TICK_MS 33u   /* ~30 fps on-glasses target */

typedef struct {
    PongState  state;
    PongView  *view;
    void      *timer;
    void      *root;
    int        alive;
} PongPage;

static void on_tick(void *user) {
    PongPage *p = (PongPage*)user;
    if (!p || !p->alive) return;
    int fx = pong_event(&p->state, PONG_TICK);
    if (fx & PONG_FX_REDRAW) {
        pong_view_render(p->view, &p->state);
        if (p->root) stream_invalidate(p->root);
    }
    /* fx & PONG_FX_BOUNCE / PONG_FX_SCORE / PONG_FX_OVER are available here for
     * haptics or a tone once a feedback symbol is wired; none is required. */
}

/* Called by the launch hook when the user opens Pong. Returns the page or 0. */
PongPage *pong_page_open(void *page_root) {
    if (!page_root) return 0;
    PongPage *p = (PongPage*)stream_memalign(8, sizeof *p);
    if (!p) return 0;
    for (unsigned i = 0; i < sizeof *p; i++) ((uint8_t*)p)[i] = 0;
    p->root = page_root;
    p->view = pong_view_create(page_root);
    if (!p->view) { stream_free(p); return 0; }
    pong_init(&p->state, tap_random());
    pong_view_render(p->view, &p->state);
    p->alive = 1;
    p->timer = stream_timer_create(on_tick, p, PONG_TICK_MS);
    if (!p->timer) { pong_view_destroy(p->view); stream_free(p); return 0; }
    return p;
}

void pong_page_close(PongPage *p) {
    if (!p) return;
    p->alive = 0;
    if (p->timer) stream_timer_delete(p->timer);
    if (p->view) pong_view_destroy(p->view);
    stream_free(p);
}

/* Crown detent from the stock wheel hook. dir is already normalized. */
void pong_page_wheel(PongPage *p, int dir) {
    if (!p || !p->alive) return;
    int fx = pong_event(&p->state, dir >= 0 ? PONG_UP : PONG_DOWN);
    if (fx & PONG_FX_REDRAW) { pong_view_render(p->view, &p->state); if (p->root) stream_invalidate(p->root); }
}

/* Key from the stock keypad hook. Returns 1 if Pong consumed it (so the launcher
 * does not also act on it), 0 to let it fall through (e.g. to leave the page). */
int pong_page_key(PongPage *p, int code) {
    if (!p || !p->alive) return 0;
    if (code == PONG_KEY_CONFIRM) {
        int fx = pong_event(&p->state, PONG_SERVE_BTN);
        if (fx & PONG_FX_REDRAW) { pong_view_render(p->view, &p->state); if (p->root) stream_invalidate(p->root); }
        return 1;
    }
    if (code == PONG_KEY_BACK) {
        int fx = pong_event(&p->state, PONG_EXIT);
        if (fx & PONG_FX_EXIT) { pong_page_close(p); return 0; /* let launcher pop the page */ }
        return 1;
    }
    return 0;
}

/* ---------------------------------------------------------------------------
 * LAUNCH HOOK DESIGN (not code — this is where a device + the pinned toolchain
 * are required, and where the brick risk lives):
 *
 *   Pong is opened from the stock launcher by adding one menu tile (the same
 *   injection menu8 used via tio107_stock_ensure_menu / the m8 menu catalog) and
 *   routing its "open selected" to pong_page_open(page_root). While the page is
 *   alive, the existing wheel hook (stock_wheel detour) forwards normalized
 *   detents to pong_page_wheel, and the keypad hook forwards confirm/back to
 *   pong_page_key. On close the launcher pops back to the menu.
 *
 *   Building this into a flashable AP requires: (1) compiling the whole module
 *   (88 existing units + these 3) with the PINNED LLVM 15.0.4 — a different
 *   compiler changes the module bytes and invalidates every pinned trampoline;
 *   (2) regenerating the detour edits for the enlarged module (new m8 entry
 *   addresses); (3) on-device confirmation of the ABI? items above. None of (1)-
 *   (3) is reproducible off-device, so this file ships as source, not firmware.
 * ------------------------------------------------------------------------- */
