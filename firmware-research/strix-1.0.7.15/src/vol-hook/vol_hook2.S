.syntax unified
.cpu cortex-m33
.thumb
.section .text.entry,"ax",%progbits
.global blob_entry
.type blob_entry,%function
.thumb_func
blob_entry:
    push   {r0, r1, r2, r3, lr}      @ save scratch + return
    bl     vol_on_raw                @ r0 = event (unchanged from entry)
    pop    {r0, r1, r2, r3, lr}      @ restore
    push   {r3, r4, r5, r6, r7, lr}  @ re-exec stock prologue (f8b5)
    mov    r5, r0                    @ re-exec stock (0546)
    b.w    raw_resume                @ tgr_raw_wheel + 4
