/* Renders a few Pong frames to ASCII so the logic can be eyeballed off-device. */
#include "pong_core.h"
#include <stdio.h>

#define COLS 48
#define ROWS 15

static void draw(const PongState *s, int frame) {
    char g[ROWS][COLS+1];
    for (int r=0;r<ROWS;r++){ for(int c=0;c<COLS;c++) g[r][c]=' '; g[r][COLS]=0; }
    #define MX(x) ((x)*(COLS-1)/PONG_FIELD_W)
    #define MY(y) ((y)*(ROWS-1)/PONG_FIELD_H)
    for (int i=0;i<PONG_PADDLE_H;i+=2){ int r=MY(s->player_y+i); if(r>=0&&r<ROWS) g[r][MX(PONG_PLAYER_X)]='|'; }
    for (int i=0;i<PONG_PADDLE_H;i+=2){ int r=MY(s->cpu_y+i); if(r>=0&&r<ROWS) g[r][MX(PONG_CPU_X)]='|'; }
    int br=MY(s->ball_y), bc=MX(s->ball_x); if(br>=0&&br<ROWS&&bc>=0&&bc<COLS) g[br][bc]='O';
    printf("frame %-4d  player %d : %d cpu\n", frame, s->score_p, s->score_c);
    printf("+"); for(int c=0;c<COLS;c++)printf("-"); printf("+\n");
    for(int r=0;r<ROWS;r++) printf("|%s|\n", g[r]);
    printf("+"); for(int c=0;c<COLS;c++)printf("-"); printf("+\n\n");
}

static void track(PongState *s){ /* imperfect player: steps toward ball */
    int t=s->ball_y+PONG_BALL/2-PONG_PADDLE_H/2;
    if(t<s->player_y-3) pong_event(s,PONG_UP);
    else if(t>s->player_y+3) pong_event(s,PONG_DOWN);
}

int main(void){
    PongState s; pong_init(&s,2026);
    pong_event(&s,PONG_SERVE_BTN);
    for(int f=0; f<=120; f++){
        track(&s);
        pong_event(&s,PONG_TICK);
        if(s.phase==PONG_SERVE||s.phase==PONG_POINT) pong_event(&s,PONG_SERVE_BTN);
        if(f%24==0) draw(&s,f);
    }
    return 0;
}
