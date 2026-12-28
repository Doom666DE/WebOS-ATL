import pathlib, re, subprocess, sys, tempfile
source = pathlib.Path(sys.argv[1]).read_text()
m = re.search(r"static void\ngdk_wayland_surface_configure \(GdkSurface \*surface\)\n\{.*?\n\}", source, re.S)
assert m, "production configure function not found"
preamble = r"""
#include <assert.h>
#include <stdbool.h>
#include <stdint.h>
#include <stdlib.h>
#include <string.h>
#include <stdio.h>
typedef struct Surface {
 int initial_configure_received, awaiting_frame_frozen, top_level;
 void *frame_callback, *presentation_time;
 uint64_t pending_frame_counter;
 int has_uncommitted_ack_configure, last_configure_serial;
 struct { int is_initial_configure, serial; } pending;
 int freezes, clears, presentation_clears, configures, mapped;
} GdkSurface, GdkWaylandSurface;
#define TRUE 1
#define FALSE 0
#define GDK_WAYLAND_SURFACE(s) (s)
#define GDK_IS_TOPLEVEL(s) ((s)->top_level)
#define g_getenv getenv
#define g_strcmp0(a,b) strcmp((a)?(a):"", (b)?(b):"")
static void gdk_surface_thaw_updates(GdkSurface *s){assert(s->freezes>0);s->freezes--;}
static void gdk_wayland_surface_clear_frame_callback(GdkWaylandSurface *s){s->clears++;s->frame_callback=NULL;}
static void gdk_wayland_presentation_time_free(void *p){(void)p;}
#define g_clear_pointer(pp, destroy) do { if (*(pp)) { destroy(*(pp)); *(pp)=NULL; } } while(0)
static void maybe_notify_mapped(GdkSurface *s){s->mapped++;}
static void handle_configure(GdkWaylandSurface *s){s->configures++;}
static struct {void (*handle_configure)(GdkWaylandSurface *);} cls={handle_configure};
#define GDK_WAYLAND_SURFACE_GET_CLASS(s) (&cls)
"""
tests = r"""
static GdkSurface pending(void) {
 return (GdkSurface){.initial_configure_received=1,.awaiting_frame_frozen=1,.top_level=1,.frame_callback=(void*)1,.presentation_time=(void*)1,.pending_frame_counter=12,.freezes=2,.pending={.serial=23}};
}
int main(void){
 unsetenv("ATL_WEBOS3_FRAME_RESUME");
 GdkSurface s=pending();gdk_wayland_surface_configure(&s);
 assert(s.freezes==2 && s.frame_callback && s.configures==1);
 setenv("ATL_WEBOS3_FRAME_RESUME","1",1);s=pending();
 gdk_wayland_surface_configure(&s);
 assert(s.freezes==1 && !s.frame_callback && !s.presentation_time && !s.pending_frame_counter && !s.awaiting_frame_frozen);
 assert(s.clears==1 && s.configures==1 && s.last_configure_serial==23 && s.has_uncommitted_ack_configure);
 gdk_wayland_surface_configure(&s);
 assert(s.freezes==1 && s.clears==1 && s.configures==2);
 s=pending();s.top_level=0;gdk_wayland_surface_configure(&s);
 assert(s.freezes==2 && s.frame_callback);
 s=pending();s.initial_configure_received=0;s.awaiting_frame_frozen=0;s.frame_callback=NULL;s.freezes=1;
 gdk_wayland_surface_configure(&s);assert(s.freezes==0 && s.mapped==1 && s.clears==0);
 s=pending();s.awaiting_frame_frozen=0;gdk_wayland_surface_configure(&s);assert(s.freezes==2 && s.frame_callback);
 s=pending();s.frame_callback=NULL;gdk_wayland_surface_configure(&s);assert(s.freezes==2 && !s.clears);
 puts("configure recovery cases passed (isolated production-function harness)");
}
"""
with tempfile.TemporaryDirectory() as td:
 path = pathlib.Path(td)
 (path/"test.c").write_text(preamble+m.group(0)+tests)
 subprocess.run(["gcc","-O2","-Wall","-Wextra",str(path/"test.c"),"-o",str(path/"test")],check=True)
 subprocess.run([str(path/"test")],check=True)
