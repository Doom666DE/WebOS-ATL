#define _GNU_SOURCE
#include "socket_owner.h"
#include <signal.h>
#include <stdlib.h>
#include <string.h>
#include <sys/wait.h>

static int checks, failures;
static void check(int ok, const char *name) {
    ++checks; failures += !ok;
    printf("%s %s\n", ok ? "PASS" : "FAIL", name);
}
static int child_tries(const char *path, int expected_success) {
    pid_t p = fork();
    if (p == 0) {
        int f = socket_owner_acquire(path, -1);
        _exit((f >= 0) == expected_success ? 0 : 1);
    }
    int status;
    return p > 0 && waitpid(p, &status, 0) == p && WIFEXITED(status) && WEXITSTATUS(status) == 0;
}
int main(int argc, char **argv) {
    if (argc == 4 && !strcmp(argv[1], "reexec")) {
        int f = socket_owner_acquire(argv[2], atoi(argv[3]));
        return f >= 0 && child_tries(argv[2], 0) && (fcntl(f,F_GETFD)&FD_CLOEXEC) ? 0 : 1;
    }
    char tmp[]="/tmp/atl-owner-unit-XXXXXX";
    if (!mkdtemp(tmp)) return 2;
    char path[128], lock[135], second[128], sl[135];
    snprintf(path,sizeof(path),"%s/v",tmp);
    snprintf(lock,sizeof(lock),"%s.lock",path);
    snprintf(second,sizeof(second),"%s/second",tmp);
    snprintf(sl,sizeof(sl),"%s.lock",second);
    int f = socket_owner_acquire(path,-1);
    check(f >= 0,"first owner");
    if (f < 0) return 2;
    check(child_tries(path,0),"duplicate rejected in separate process");
    check(child_tries(second,1),"different app independent");
    check((fcntl(f,F_GETFD)&FD_CLOEXEC)!=0,"descriptor close-on-exec");
    close(f);
    check(child_tries(path,1),"stale lock inode reusable");
    pid_t p=fork();
    if (p==0) {
        int fd=socket_owner_acquire(path,-1);
        char value[24]; snprintf(value,sizeof(value),"%d",fd);
        if(fd<0||fcntl(fd,F_SETFD,0)<0) _exit(1);
        execl("/proc/self/exe",argv[0],"reexec",path,value,(char*)NULL);
        _exit(2);
    }
    int st;
    check(p>0&&waitpid(p,&st,0)==p&&WIFEXITED(st)&&WEXITSTATUS(st)==0,"self-exec preserves exclusive owner");
    // A hard-killed process cannot leave an unrecoverable record lock.
    int ready[2]; if(pipe(ready)) return 2;
    p=fork();
    if(p==0) {close(ready[0]);int fd=socket_owner_acquire(path,-1); if(fd<0)_exit(2); if(write(ready[1],"Y",1)!=1)_exit(3); for(;;)pause();}
    close(ready[1]); char y=0; int rc=read(ready[0],&y,1);close(ready[0]);
    check(rc==1 && y=='Y' && child_tries(path,0),"live owner protected");
    if(p>0){kill(p,SIGKILL);waitpid(p,&st,0);}
    check(child_tries(path,1),"hard-killed owner releases lock");
    unlink(sl);
    check(symlink(lock,sl)==0 && socket_owner_acquire(second,-1)<0,"symlink lock rejected");
    unlink(sl);unlink(lock);rmdir(tmp);
    printf("%d/%d checks passed\n",checks-failures,checks);
    return failures?1:0;
}
