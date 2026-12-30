#define _POSIX_C_SOURCE 200809L
#include <stdlib.h>
#include <stdio.h>
#include <string.h>
#include <stdint.h>
#include "caps.h"
#include "proto.h"
void avd_log(const char *fmt, ...) {(void)fmt;}
int sf_has_hdr(void) { return 0; }
int sf_limit(uint32_t codec, int *w, int *h, int *fps) {
    if (codec != AVD_CODEC_H264) return 0;
    *w=1920; *h=1080; *fps=60; return 1;
}
int main(int argc, char **argv) {
    if (argc != 6) return 2;
    caps.webos = atoi(argv[1]);
    snprintf(caps.fw,sizeof(caps.fw),"%s",argv[1]);
    snprintf(caps.machine,sizeof(caps.machine),"%s",argv[2]);
    caps.jail_ok = atoi(argv[3]);
    setenv("ATLVDEC_CAPS",argv[5],1);
    caps_write(argv[4]);
    return 0;
}
