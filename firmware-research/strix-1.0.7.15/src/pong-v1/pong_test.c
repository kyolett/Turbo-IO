/* Host test for pong_core — validates physics, CPU AI, scoring, determinism.
 * Not shipped; compiled with the host clang. */
#include "pong_core.h"
#include <stdio.h>
#include <stdlib.h>

static int failures = 0;
#define CHECK(cond, msg) do { if(!(cond)){ printf("FAIL: %s\n", msg); failures++; } } while(0)

/* An AI "player" that perfectly tracks the ball, for the control opponent. */
static void perfect_player(PongState *s) {
    int target = s->ball_y + PONG_BALL/2 - PONG_PADDLE_H/2;
    if (target < s->player_y - 1) pong_event(s, PONG_UP);
    else if (target > s->player_y + 1) pong_event(s, PONG_DOWN);
}

static void check_invariants(PongState *s, const char *where) {
    CHECK(s->player_y >= 0 && s->player_y <= PONG_FIELD_H - PONG_PADDLE_H, where);
    CHECK(s->cpu_y    >= 0 && s->cpu_y    <= PONG_FIELD_H - PONG_PADDLE_H, where);
    if (s->phase == PONG_PLAY) {
        /* during play the ball is either in the field or just crossing an end */
        CHECK(s->ball_y >= -PONG_BALL && s->ball_y <= PONG_FIELD_H, where);
    }
}

int main(void) {
    /* 1) Determinism: same seed -> identical trace. */
    {
        PongState a, b; pong_init(&a, 42); pong_init(&b, 42);
        pong_event(&a, PONG_SERVE_BTN); pong_event(&b, PONG_SERVE_BTN);
        for (int i = 0; i < 2000; i++) { pong_event(&a, PONG_TICK); pong_event(&b, PONG_TICK); }
        CHECK(a.ball_x==b.ball_x && a.ball_y==b.ball_y && a.score_p==b.score_p && a.score_c==b.score_c,
              "determinism: identical seeds diverged");
    }

    /* 2) Idle player loses: with no input the CPU must eventually reach 7. */
    {
        PongState s; pong_init(&s, 7);
        int guard = 0;
        while (s.phase != PONG_OVER && guard++ < 200000) {
            if (s.phase == PONG_SERVE || s.phase == PONG_POINT) pong_event(&s, PONG_SERVE_BTN);
            pong_event(&s, PONG_TICK);
            check_invariants(&s, "idle-run invariant");
        }
        CHECK(s.phase == PONG_OVER, "idle player: game never ended");
        CHECK(s.score_c >= PONG_WIN_SCORE, "idle player: CPU did not win");
        CHECK(s.score_p < PONG_WIN_SCORE, "idle player: player should not win idle");
        printf("idle run: player %d - %d cpu, ticks~%d\n", s.score_p, s.score_c, guard);
    }

    /* 3) Perfect player is competitive: should take at least some points and
     *    produce real rallies (ball reverses direction many times). */
    {
        PongState s; pong_init(&s, 123);
        int guard = 0, bounces = 0;
        while (s.phase != PONG_OVER && guard++ < 500000) {
            if (s.phase == PONG_SERVE || s.phase == PONG_POINT) pong_event(&s, PONG_SERVE_BTN);
            perfect_player(&s);
            int fx = pong_event(&s, PONG_TICK);
            if (fx & PONG_FX_BOUNCE) bounces++;
            check_invariants(&s, "perfect-run invariant");
        }
        CHECK(s.phase == PONG_OVER, "perfect player: game never ended");
        CHECK(bounces > 50, "perfect player: too few bounces (no real rallies)");
        CHECK(s.score_p >= PONG_WIN_SCORE, "perfect player: a perfect tracker should win");
        printf("perfect run: player %d - %d cpu, bounces %d\n", s.score_p, s.score_c, bounces);
    }

    /* 4) Serve mechanics: no motion until served; motion after. */
    {
        PongState s; pong_init(&s, 9);
        int x0 = s.ball_x;
        for (int i = 0; i < 20; i++) pong_event(&s, PONG_TICK);
        CHECK(s.ball_x == x0 && s.phase == PONG_SERVE, "ball moved before serve");
        pong_event(&s, PONG_SERVE_BTN);
        CHECK(s.phase == PONG_PLAY, "serve did not start play");
        pong_event(&s, PONG_TICK);
        CHECK(s.ball_x != x0, "ball did not move after serve");
    }

    /* 5) Restart after game over. */
    {
        PongState s; pong_init(&s, 5);
        s.phase = PONG_OVER; s.score_p = 7; s.score_c = 3;
        pong_event(&s, PONG_SERVE_BTN);
        CHECK(s.phase == PONG_SERVE && s.score_p == 0 && s.score_c == 0, "restart did not reset");
    }

    /* 6) Exit flag. */
    {
        PongState s; pong_init(&s, 1);
        CHECK(pong_event(&s, PONG_EXIT) & PONG_FX_EXIT, "exit did not request close");
    }

    if (failures == 0) printf("\nALL PONG CORE TESTS PASSED\n");
    else printf("\n%d FAILURE(S)\n", failures);
    return failures ? 1 : 0;
}
