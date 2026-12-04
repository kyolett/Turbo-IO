tdp_rnlink_send   = 0x106aee61;
nav_monitors      = 0x105e3349;
nav_input         = 0x105e3c65;
nav_folded        = 0x105cfeed;
nav_top_app       = 0x10742649;
stock_wheel_resume = 0x10844cad;
ENTRY(blob_entry)
SECTIONS {
  . = 0x10a89980;
  .text : { *(.text.entry) *(.text .text.*) *(.rodata .rodata.*) }
  /DISCARD/ : { *(.ARM.exidx*) *(.ARM.extab*) *(.comment) *(.note*) *(.llvm_addrsig) }
  ASSERT(SIZEOF(.data)==0, "blob has writable data")
  ASSERT(SIZEOF(.bss)==0, "blob has bss")
}
