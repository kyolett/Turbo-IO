/* Crown -> phone volume forwarder (vol-hook-v1).
 * Runs inside the stock wheel path (detour on stock_wheel_accumulate). On a crown
 * detent while the glasses are on the launcher home screen, send a business-15
 * message to the phone; the phone add-on adjusts media volume only if music plays.
 * No writable globals (linker asserts .data/.bss empty); only const rodata + stack. */
#include <stdint.h>
#include <stdbool.h>

extern void*       nav_monitors(void);
extern void*       nav_input(void*);
extern bool        nav_folded(void*);
extern const char* nav_top_app(void);
extern int         tdp_rnlink_send(unsigned business, const uint8_t* data, unsigned len, void* cb);

static bool streq(const char* a, const char* b){
    if(!a) return false;
    while(*a && *a==*b){ a++; b++; }
    return *a==*b;
}

/* Called by the detour (vol_hook.S) with the crown delta. */
void vol_on_wheel(int delta){
    if(delta==0) return;
    void* mon = nav_monitors();     if(!mon) return;
    void* in  = nav_input(mon);     if(!in)  return;
    if(nav_folded(in)) return;                         /* glasses folded/off */
    if(!streq(nav_top_app(), "com.rayneo.liteos.launcher")) return; /* only on home */

    /* business-15 envelope, same framing the reader uses:
     * [8,1,16,6,26, varint(jsonLen)] + {"cmd":"turbo_vol_v1","payload":{"data":"U"}} */
    static const char pre[] = "{\"cmd\":\"turbo_vol_v1\",\"payload\":{\"data\":\"";
    static const char suf[] = "\"}}";
    const char* d = (delta>0) ? "01" : "00";   /* 1 hex byte: 01 = up, 00 = down */
    uint8_t out[64]; unsigned pos=0;
    unsigned jlen = (sizeof pre - 1) + 2 + (sizeof suf - 1);
    out[pos++]=8; out[pos++]=1; out[pos++]=16; out[pos++]=6; out[pos++]=26;
    out[pos++]=(uint8_t)((jlen & 127) | 128); out[pos++]=(uint8_t)(jlen >> 7);
    for(unsigned i=0;i<sizeof pre-1;i++) out[pos++]=(uint8_t)pre[i];
    out[pos++]=(uint8_t)d[0]; out[pos++]=(uint8_t)d[1];
    for(unsigned i=0;i<sizeof suf-1;i++) out[pos++]=(uint8_t)suf[i];
    (void)tdp_rnlink_send(15, out, pos, 0);
}
