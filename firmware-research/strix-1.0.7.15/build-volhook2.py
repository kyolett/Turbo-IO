#!/usr/bin/env python3
# Build the reworked crown->volume hook on the TRANSLATED TurboIO-menu AP.
# Hook point: tgr_raw_wheel (raw crown source) -> fires on dashboard + menu.
import subprocess, struct, hashlib
FLASH = 0x10190000
TRAILER = 8
WHEEL = 0x10676658                 # tgr_raw_wheel (thumb func, even addr)
SRC = "/home/claude/turbo-io/firmware-research/strix-1.0.7.15/src/vol-hook"
AP_IN = "/tmp/ap_en.bin"           # translated TurboIO-menu AP
AP_OUT = "/tmp/ap_en_vol.bin"

ap = bytearray(open(AP_IN, "rb").read())
assert len(ap) == 9410916, len(ap)

body = ap[:-TRAILER]
pad1 = (-len(body)) % 64
blob_start = len(body) + pad1
blob_va = FLASH + blob_start
print("blob_start", blob_start, "blob_va", hex(blob_va))

ld = f"""tdp_rnlink_send   = 0x106aee61;
nav_monitors      = 0x105e3349;
nav_input         = 0x105e3c65;
nav_folded        = 0x105cfeed;
nav_top_app       = 0x10742649;
raw_resume        = 0x{(WHEEL+4)|1:08x};
ENTRY(blob_entry)
SECTIONS {{
  . = 0x{blob_va:08x};
  .text : {{ *(.text.entry) *(.text .text.*) *(.rodata .rodata.*) }}
  /DISCARD/ : {{ *(.ARM.exidx*) *(.ARM.extab*) *(.comment) *(.note*) *(.llvm_addrsig) }}
  ASSERT(SIZEOF(.data)==0, "blob has writable data")
  ASSERT(SIZEOF(.bss)==0, "blob has bss")
}}
"""
open(f"{SRC}/vol_hook2.ld", "w").write(ld)
F = "--target=arm-none-eabi -mcpu=cortex-m33 -mthumb -mfloat-abi=hard -mfpu=fpv5-sp-d16 -ffreestanding -fno-builtin -Os -Wall -Werror -ffunction-sections -fdata-sections".split()
subprocess.run(["clang", *F, "-c", f"{SRC}/vol_hook2.c", "-o", "/tmp/vh2_c.o"], check=True)
subprocess.run(["clang", *F, "-c", f"{SRC}/vol_hook2.S", "-o", "/tmp/vh2_s.o"], check=True)
subprocess.run(["ld.lld", "-T", f"{SRC}/vol_hook2.ld", "/tmp/vh2_s.o", "/tmp/vh2_c.o",
                "-o", "/tmp/vh2.elf", "--no-undefined"], check=True)
nm = subprocess.check_output(["llvm-nm", "/tmp/vh2.elf"]).decode()
entry = int([l for l in nm.split("\n") if " blob_entry" in l][0].split()[0], 16)
assert entry == blob_va, (hex(entry), hex(blob_va))
subprocess.run(["llvm-objcopy", "-O", "binary", "/tmp/vh2.elf", "/tmp/vh2.bin"], check=True)
blob = open("/tmp/vh2.bin", "rb").read()
print("blob bytes", len(blob), "entry", hex(entry))

def bw(src, dst):
    off = dst - (src + 4)
    assert -(1<<24) <= off < (1<<24) and off % 2 == 0, off
    s=(off>>24)&1; i1=(off>>23)&1; i2=(off>>22)&1
    imm10=(off>>12)&0x3FF; imm11=(off>>1)&0x7FF
    j1=(~(i1^s))&1; j2=(~(i2^s))&1
    return struct.pack("<HH", 0xF000|(s<<10)|imm10, 0x9000|(j1<<13)|(j2<<11)|imm11)
hook = bw(WHEEL, blob_va)
print("hook bytes", hook.hex())

new = bytearray(body)
new += b"\x00" * pad1
assert len(new) == blob_start
new += blob
new += b"\x00" * ((-len(new)) % 64)
new += ap[-TRAILER:]
hook_off = WHEEL - FLASH
# original first 4 bytes: f8b5 (push {r3-r7,lr}) + 0546 (mov r5,r0)
assert new[hook_off:hook_off+4] == bytes.fromhex("f8b50546"), new[hook_off:hook_off+4].hex()
new[hook_off:hook_off+4] = hook
assert bytes(new[blob_start:blob_start+len(blob)]) == blob

open(AP_OUT, "wb").write(new)
print("new AP size", len(new), "md5", hashlib.md5(new).hexdigest())
print("sha256", hashlib.sha256(new).hexdigest())
