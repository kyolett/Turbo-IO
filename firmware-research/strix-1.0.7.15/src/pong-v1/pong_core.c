/* Pong core implementation. See pong_core.h for the state/ABI constraints.
 * Pure integer logic, no statics, no FP. */
#include "pong_core.h"

/* Small LCG (Numerical Recipes constants). Carried in state; no global RNG. */
static uint32_t rng_next(PongState *s) {
    s->rng = s->rng * 1664525u + 1013904223u;
    return s->rng;
}
/* Random vertical serve component in [-2, +2]. */
static int32_t serve_vy(PongState *s) {
    return (int32_t)(rng_next(s) >> 28) % 5 - 2;
}

static void center_ball(PongState *s) {
    s->ball_x = (PONG_FIELD_W - PONG_BALL) / 2;
    s->ball_y = (PONG_FIELD_H - PONG_BALL) / 2;
    s->ball_vx = 0;
    s->ball_vy = 0;
}

void pong_init(PongState *s, uint32_t seed) {
    s->rng = seed ? seed : 0x1a2b3c4du;
    s->player_y = (PONG_FIELD_H - PONG_PADDLE_H) / 2;
    s->cpu_y    = (PONG_FIELD_H - PONG_PADDLE_H) / 2;
    s->score_p = 0;
    s->score_c = 0;
    s->phase = PONG_SERVE;
    s->serve_dir = (rng_next(s) & 1) ? 1 : -1;
    s->hold = 0;
    s->frame = 0;
    s->cpu_target = s->cpu_y;
    center_ball(s);
}

static void launch(PongState *s) {
    s->ball_vx = s->serve_dir * PONG_BALL_VX;
    s->ball_vy = serve_vy(s);
    s->phase = PONG_PLAY;
}

/* Reflect the ball off a paddle: flip horizontal travel, nudge speed up, and set
 * the vertical component from where it struck the paddle (classic Pong "english").
 */
static void paddle_hit(PongState *s, int32_t paddle_top) {
    int32_t rel = (s->ball_y + PONG_BALL / 2) - (paddle_top + PONG_PADDLE_H / 2);
    /* english from strike offset (edge hits are steep: up to +-6 before clamp) */
    int32_t vy = rel / 2;
    /* small jitter so a rally can never lock into a flat, unendable line */
    vy += (int32_t)(rng_next(s) % 3) - 1;
    s->ball_vy = pong_clamp(vy, -PONG_BALL_VY_MAX, PONG_BALL_VY_MAX);
    int32_t mag = s->ball_vx < 0 ? -s->ball_vx : s->ball_vx;
    if (mag < PONG_BALL_VX_MAX) mag += 1;
    s->ball_vx = s->ball_vx < 0 ? mag : -mag; /* reverse direction, new magnitude */
}

static bool overlaps_paddle(int32_t ball_y, int32_t paddle_top) {
    return ball_y + PONG_BALL > paddle_top && ball_y < paddle_top + PONG_PADDLE_H;
}

/* Move the CPU paddle toward the ball, but no faster than PONG_CPU_STEP per tick
 * and only once the ball is heading its way — this makes it beatable with angles.
 */
static void cpu_track(PongState *s) {
    if (s->ball_vx <= 0) {
        /* ball receding: drift gently back to center, re-arm aim */
        int32_t home = (PONG_FIELD_H - PONG_PADDLE_H) / 2;
        if (s->cpu_y < home) s->cpu_y += 1;
        else if (s->cpu_y > home) s->cpu_y -= 1;
        s->cpu_target = s->cpu_y;
        return;
    }
    /* Reaction latency: only re-sample the ball every PONG_CPU_LATENCY ticks.
     * On fast, steep returns the ball outruns this sampling and the CPU is left
     * behind — that is what makes the match winnable for a sharp player. */
    if (s->frame % PONG_CPU_LATENCY == 0)
        s->cpu_target = s->ball_y + PONG_BALL / 2 - PONG_PADDLE_H / 2;
    int32_t d = s->cpu_target - s->cpu_y;
    if (d > PONG_CPU_STEP) d = PONG_CPU_STEP;
    if (d < -PONG_CPU_STEP) d = -PONG_CPU_STEP;
    s->cpu_y = pong_clamp(s->cpu_y + d, 0, PONG_FIELD_H - PONG_PADDLE_H);
}

static int tick(PongState *s) {
    int fx = PONG_FX_REDRAW;
    if (s->phase == PONG_POINT) {
        if (--s->hold <= 0) {
            center_ball(s);
            s->phase = PONG_SERVE;
        }
        return fx;
    }
    if (s->phase != PONG_PLAY) return fx;

    s->frame += 1;
    cpu_track(s);

    s->ball_x += s->ball_vx;
    s->ball_y += s->ball_vy;

    /* top / bottom walls */
    if (s->ball_y <= 0) { s->ball_y = 0; s->ball_vy = -s->ball_vy; fx |= PONG_FX_BOUNCE; }
    else if (s->ball_y + PONG_BALL >= PONG_FIELD_H) {
        s->ball_y = PONG_FIELD_H - PONG_BALL; s->ball_vy = -s->ball_vy; fx |= PONG_FX_BOUNCE;
    }

    /* player paddle (left) */
    if (s->ball_vx < 0 && s->ball_x <= PONG_PLAYER_X + PONG_PADDLE_W &&
        s->ball_x >= PONG_PLAYER_X &&
        overlaps_paddle(s->ball_y, s->player_y)) {
        s->ball_x = PONG_PLAYER_X + PONG_PADDLE_W;
        paddle_hit(s, s->player_y);
        fx |= PONG_FX_BOUNCE;
    }
    /* CPU paddle (right) */
    if (s->ball_vx > 0 && s->ball_x + PONG_BALL >= PONG_CPU_X &&
        s->ball_x + PONG_BALL <= PONG_CPU_X + PONG_PADDLE_W &&
        overlaps_paddle(s->ball_y, s->cpu_y)) {
        s->ball_x = PONG_CPU_X - PONG_BALL;
        paddle_hit(s, s->cpu_y);
        fx |= PONG_FX_BOUNCE;
    }

    /* scoring */
    if (s->ball_x + PONG_BALL < 0) {            /* past left: CPU scores  */
        s->score_c += 1; s->serve_dir = -1; fx |= PONG_FX_SCORE;
    } else if (s->ball_x > PONG_FIELD_W) {      /* past right: player scores */
        s->score_p += 1; s->serve_dir = 1; fx |= PONG_FX_SCORE;
    }
    if (fx & PONG_FX_SCORE) {
        if (s->score_p >= PONG_WIN_SCORE || s->score_c >= PONG_WIN_SCORE) {
            s->phase = PONG_OVER;
            fx |= PONG_FX_OVER;
        } else {
            s->phase = PONG_POINT;
            s->hold = 12; /* ~ hold before next serve */
        }
    }
    return fx;
}

int pong_event(PongState *s, PongEvent ev) {
    switch (ev) {
    case PONG_TICK:
        return tick(s);
    case PONG_UP:
        s->player_y = pong_clamp(s->player_y - PONG_PADDLE_STEP, 0,
                                 PONG_FIELD_H - PONG_PADDLE_H);
        return PONG_FX_REDRAW;
    case PONG_DOWN:
        s->player_y = pong_clamp(s->player_y + PONG_PADDLE_STEP, 0,
                                 PONG_FIELD_H - PONG_PADDLE_H);
        return PONG_FX_REDRAW;
    case PONG_SERVE_BTN:
        if (s->phase == PONG_SERVE) { launch(s); return PONG_FX_REDRAW; }
        if (s->phase == PONG_OVER)  { pong_init(s, s->rng); return PONG_FX_REDRAW; }
        return PONG_FX_NONE;
    case PONG_EXIT:
        return PONG_FX_EXIT;
    }
    return PONG_FX_NONE;
}
