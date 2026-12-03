/* Pong render binding for Strix OS 1.0.7.15 — maps the pure core to the stock
 * LVGL object wrappers resolved by the offline linker (see ../../link.ld).
 *
 * Status: verified-symbol binding draft, NOT installed hooks. It compiles for the
 * 32-bit firmware ABI with the project's pinned flags, and every external is one
 * the linker already provides to the existing menu8 app. Object lifetime, the
 * exact LV_ALIGN values, and the allocator argument order still require on-device
 * confirmation — points marked ABI? below. All mutable state is heap-allocated;
 * there are no writable globals (the linker asserts .data/.bss are empty).
 */
#include "pong_core.h"

#if defined(__arm__) && (UINTPTR_MAX != 0xffffffff)
#error This binding is only for the 32-bit firmware ABI
#endif

/* ---- stock LVGL object wrappers (addresses from link.ld) ---- */
extern void   *tio_lv_obj_create_ex(void*, uint32_t);
extern void    tio_lv_obj_delete(void*);
extern int32_t tio_lv_obj_get_width(void*), tio_lv_obj_get_height(void*);
extern void    tio_lv_obj_set_size(void*, int32_t, int32_t);
extern void    tio_lv_obj_align(void*, int32_t, int32_t, int32_t);
extern void    tio_lv_obj_set_style_bg_color(void*, uint32_t, uint32_t);
extern void    tio_lv_obj_set_style_bg_opa(void*, uint8_t, uint32_t);
extern void    tio_lv_obj_set_style_border_width(void*, int32_t, uint32_t);
extern void    tio_lv_obj_set_style_radius(void*, int32_t, uint32_t);
extern void    tio_lv_obj_remove_flag(void*, uint32_t);
/* ---- label + text ---- */
extern void   *native_label_create(void*);
extern void    native_label_text(void*, const char*);
extern void    native_text_color(void*, uint32_t, uint32_t);
/* ---- allocator (ABI? confirm arg order on device) ---- */
extern void   *stream_memalign(uint32_t, uint32_t);
extern void    stream_free(void*);

/* LVGL enums (ABI? confirmed against menu8: CENTER==9). */
enum { LV_ALIGN_TOP_LEFT = 1, LV_ALIGN_CENTER = 9 };
enum { LV_FLAG_SCROLLABLE = 16, LV_FLAG_CLICKABLE = 2 };
#define WHITE 0x00FFFFFFu
#define BLACK 0x00000000u

typedef struct {
    void   *scr;          /* game container, child of the page root        */
    void   *pad_l, *pad_r, *ball, *score;
    int32_t pw, ph;       /* pixel size of the container                   */
    char    score_buf[8]; /* "P : C" — heap, never a static                */
} PongView;

/* virtual field -> pixels (independent x/y scale fills the whole container) */
static int32_t sx(const PongView *v, int32_t x) { return x * v->pw / PONG_FIELD_W; }
static int32_t sy(const PongView *v, int32_t y) { return y * v->ph / PONG_FIELD_H; }

static void *rect(void *parent, uint32_t color) {
    void *o = tio_lv_obj_create_ex(parent, 0);
    if (!o) return 0;
    tio_lv_obj_remove_flag(o, LV_FLAG_SCROLLABLE);
    tio_lv_obj_remove_flag(o, LV_FLAG_CLICKABLE);
    tio_lv_obj_set_style_border_width(o, 0, 0);
    tio_lv_obj_set_style_radius(o, 0, 0);
    tio_lv_obj_set_style_bg_color(o, color, 0);
    tio_lv_obj_set_style_bg_opa(o, 255, 0);
    return o;
}

PongView *pong_view_create(void *page_root) {
    int32_t w = tio_lv_obj_get_width(page_root), h = tio_lv_obj_get_height(page_root);
    if (w < 88 || h < 60 || w > 1024 || h > 1024) return 0;

    PongView *v = (PongView*)stream_memalign(8, sizeof *v);
    if (!v) return 0;
    for (unsigned i = 0; i < sizeof *v; i++) ((uint8_t*)v)[i] = 0;
    v->pw = w; v->ph = h;

    v->scr = tio_lv_obj_create_ex(page_root, 0);
    if (!v->scr) { stream_free(v); return 0; }
    tio_lv_obj_set_size(v->scr, w, h);
    tio_lv_obj_align(v->scr, LV_ALIGN_TOP_LEFT, 0, 0);
    tio_lv_obj_remove_flag(v->scr, LV_FLAG_SCROLLABLE);
    tio_lv_obj_set_style_border_width(v->scr, 0, 0);
    tio_lv_obj_set_style_radius(v->scr, 0, 0);
    tio_lv_obj_set_style_bg_color(v->scr, BLACK, 0);
    tio_lv_obj_set_style_bg_opa(v->scr, 255, 0);

    v->pad_l = rect(v->scr, WHITE);
    v->pad_r = rect(v->scr, WHITE);
    v->ball  = rect(v->scr, WHITE);
    v->score = native_label_create(v->scr);
    if (!v->pad_l || !v->pad_r || !v->ball || !v->score) { tio_lv_obj_delete(v->scr); stream_free(v); return 0; }
    native_text_color(v->score, WHITE, 0);
    return v;
}

void pong_view_destroy(PongView *v) {
    if (!v) return;
    if (v->scr) tio_lv_obj_delete(v->scr); /* deletes children too */
    stream_free(v);
}

static void place(const PongView *v, void *o, int32_t x, int32_t y, int32_t w, int32_t h) {
    int32_t pw = sx(v, w), ph = sy(v, h);
    tio_lv_obj_set_size(o, pw < 1 ? 1 : pw, ph < 1 ? 1 : ph);
    tio_lv_obj_align(o, LV_ALIGN_TOP_LEFT, sx(v, x), sy(v, y));
}

static void fmt_score(PongView *v, int32_t p, int32_t c) {
    /* scores are 0..7 single digits; format "p : c" without libc */
    char *b = v->score_buf;
    b[0] = (char)('0' + (p < 0 ? 0 : p > 9 ? 9 : p));
    b[1] = ' '; b[2] = ':'; b[3] = ' ';
    b[4] = (char)('0' + (c < 0 ? 0 : c > 9 ? 9 : c));
    b[5] = 0;
}

void pong_view_render(PongView *v, const PongState *s) {
    if (!v) return;
    place(v, v->pad_l, PONG_PLAYER_X, s->player_y, PONG_PADDLE_W, PONG_PADDLE_H);
    place(v, v->pad_r, PONG_CPU_X,    s->cpu_y,    PONG_PADDLE_W, PONG_PADDLE_H);
    place(v, v->ball,  s->ball_x,     s->ball_y,   PONG_BALL,     PONG_BALL);
    fmt_score(v, s->score_p, s->score_c);
    native_label_text(v->score, v->score_buf);
    tio_lv_obj_align(v->score, LV_ALIGN_CENTER, 0, -sy(v, PONG_FIELD_H) / 2 + 8);
}
