#include <stdint.h>
/* Crown -> media volume, reworked:
 * Hooked at tgr_raw_wheel (the raw crown source) so it fires on EVERY screen,
 * the dashboard included - not just the app menu. We only forward a direction to
 * the phone; the phone throttles (one volume step per several detents) and only
 * acts while music is playing. We do NOT modify the event, so navigation is
 * untouched when no music plays. */
extern const char* nav_top_app(void);
extern void* nav_monitors(void);
extern void* nav_input(void*);
extern int   nav_folded(void*);
extern int   tdp_rnlink_send(int business, const void* data, unsigned len, int flag);

static int streq(const char* a, const char* b){
    if(!a||!b) return 0;
    while(*a && *a==*b){a++;b++;}
    return *a==*b;
}

void vol_on_raw(void* evt){
    if(!evt) return;
    /* only on the launcher (home screen / dashboard / app menu), not inside apps */
    if(!streq(nav_top_app(), "com.rayneo.liteos.launcher")) return;
    void* m = nav_monitors();
    void* in = m ? nav_input(m) : 0;
    if(in && nav_folded(in)) return;
    short dv = *(volatile short*)((char*)evt + 6);   /* signed detent delta */
    if(dv == 0 || dv > 8 || dv < -8) return;          /* ignore noise / non-wheel events */
    const char* d = (dv > 0) ? "01" : "00";           /* 01 = up, 00 = down (hex byte) */
    static const char pre[] = "{\"cmd\":\"turbo_vol_v1\",\"payload\":{\"data\":\"";
    static const char suf[] = "\"}}";
    uint8_t out[64]; unsigned pos=0;
    unsigned jlen = (sizeof pre - 1) + 2 + (sizeof suf - 1);
    out[pos++]=8; out[pos++]=1; out[pos++]=16; out[pos++]=6; out[pos++]=26;
    out[pos++]=(uint8_t)((jlen & 127) | 128); out[pos++]=(uint8_t)(jlen >> 7);
    for(unsigned i=0;i<sizeof pre-1;i++) out[pos++]=(uint8_t)pre[i];
    out[pos++]=(uint8_t)d[0]; out[pos++]=(uint8_t)d[1];
    for(unsigned i=0;i<sizeof suf-1;i++) out[pos++]=(uint8_t)suf[i];
    (void)tdp_rnlink_send(15, out, pos, 0);
}
