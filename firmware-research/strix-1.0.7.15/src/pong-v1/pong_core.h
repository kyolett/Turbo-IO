/* Pong core — pure, freestanding game state machine for the Strix OS 1.0.7.15
 * AP module (pong-v1). No I/O, no floating point, and NO writable globals or
 * function statics: the AP linker script asserts SIZEOF(.data)==0 and
 * SIZEOF(.bss)==0, so every byte of mutable state lives in PongState, which the
 * device glue heap-allocates (stream_memalign) for the lifetime of the page.
 *
 * All positions and velocities are plain integers in a virtual field whose size
 * is fixed below; the renderer scales the field to the real LVGL parent. The RNG
 * is carried in the state so the core stays referentially transparent and can be
 * replayed/tested bit-for-bit on a host. This file compiles both for the 32-bit
 * firmware ABI and for a 64-bit host test harness.
 */
#ifndef TIO_PONG_CORE_H
#define TIO_PONG_CORE_H

#include <stdbool.h>
#include <stdint.h>

/* Virtual play field. Even numbers keep the center and the paddles symmetric. */
enum {
    PONG_FIELD_W   = 192,
    PONG_FIELD_H   = 120,
    PONG_PADDLE_W  = 4,
    PONG_PADDLE_H  = 26,
    PONG_BALL      = 4,
    PONG_PLAYER_X  = 6,                         /* left paddle left edge  */
    PONG_CPU_X     = PONG_FIELD_W - 6 - PONG_PADDLE_W, /* right paddle left edge */
    PONG_PADDLE_STEP = 7,   /* field units moved per crown detent             */
    PONG_CPU_STEP    = 3,   /* max CPU travel per tick                         */
    PONG_CPU_LATENCY = 2,   /* CPU refreshes its aim every N ticks (reaction) */
    PONG_BALL_VX     = 3,   /* horizontal speed, magnitude (grows on volleys) */
    PONG_BALL_VX_MAX = 6,
    PONG_BALL_VY_MAX = 5,   /* > CPU step: steep angles beat the CPU          */
    PONG_WIN_SCORE   = 7,
};

/* Phases of a match. */
typedef enum {
    PONG_SERVE = 0, /* ball parked at center, waiting for the click to serve  */
    PONG_PLAY  = 1, /* ball live                                              */
    PONG_POINT = 2, /* a point just scored; brief hold before the next serve  */
    PONG_OVER  = 3, /* someone reached PONG_WIN_SCORE                          */
} PongPhase;

/* Input the device glue feeds in. Crown direction is already normalized by the
 * firmware wheel adapter (forward/backward), so the core never sees a raw sign.
 */
typedef enum {
    PONG_TICK = 0, /* one simulation step (timer)        */
    PONG_UP,       /* crown forward: paddle up           */
    PONG_DOWN,     /* crown backward: paddle down        */
    PONG_SERVE_BTN,/* confirm/click: serve or restart    */
    PONG_EXIT,     /* back: leave the game               */
} PongEvent;

/* Effect flags returned by pong_event, for the glue to act on (redraw / sfx).  */
enum {
    PONG_FX_NONE   = 0,
    PONG_FX_REDRAW = 1 << 0,
    PONG_FX_BOUNCE = 1 << 1, /* wall or paddle bounce   */
    PONG_FX_SCORE  = 1 << 2, /* a point was scored      */
    PONG_FX_OVER   = 1 << 3, /* match ended this event  */
    PONG_FX_EXIT   = 1 << 4, /* glue should close the page */
};

typedef struct {
    int32_t ball_x, ball_y;   /* top-left of the ball square            */
    int32_t ball_vx, ball_vy; /* per-tick velocity                      */
    int32_t player_y;         /* top of the player (left) paddle        */
    int32_t cpu_y;            /* top of the CPU (right) paddle           */
    int32_t score_p, score_c;
    int32_t phase;            /* PongPhase                              */
    int32_t serve_dir;        /* +1 serve toward CPU, -1 toward player  */
    int32_t hold;             /* ticks remaining in PONG_POINT          */
    int32_t frame;            /* tick counter, for CPU reaction latency */
    int32_t cpu_target;       /* CPU's last-sampled aim (paddle top)    */
    uint32_t rng;             /* LCG state                              */
} PongState;

/* Deterministic given seed. */
void   pong_init(PongState *s, uint32_t seed);
/* Advance the game by one event; returns a PONG_FX_* bitmask. */
int    pong_event(PongState *s, PongEvent ev);

/* Geometry helpers the renderer uses (kept here so core and glue agree). */
static inline int32_t pong_clamp(int32_t v, int32_t lo, int32_t hi) {
    return v < lo ? lo : (v > hi ? hi : v);
}

#endif /* TIO_PONG_CORE_H */
