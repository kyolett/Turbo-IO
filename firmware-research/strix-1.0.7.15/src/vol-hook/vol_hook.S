    .syntax unified
    .cpu cortex-m33
    .thumb
    .section .text.entry,"ax",%progbits
    .global blob_entry
    .thumb_func
blob_entry:
    push    {r0, r1, r2, r3, lr}      @ save struct-return ptr + args + return
    mov     r0, r2                    @ r2 = crown delta -> arg0
    bl      vol_on_wheel
    pop     {r0, r1, r2, r3, lr}      @ restore
    push.w  {r4, r5, r6, r7, r8, lr}  @ replay the overwritten prologue
    b.w     stock_wheel_resume        @ continue stock_wheel_accumulate + 4
