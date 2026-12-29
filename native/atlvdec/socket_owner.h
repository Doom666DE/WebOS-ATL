#ifndef ATL_SOCKET_OWNER_H
#define ATL_SOCKET_OWNER_H
#include <errno.h>
#include <fcntl.h>
#include <stdio.h>
#include <sys/stat.h>
#include <sys/un.h>
#include <unistd.h>

/* Process-owned POSIX lock: inherited FDs in the screensaver child do not
 * inherit the parent's record lock. Keep the inode; never unlink the lock.
 * Across our own exec, keep the same FD and confirm it names the same file. */
static int socket_owner_acquire(const char *socket_path, int inherited)
{
    char path[sizeof(((struct sockaddr_un *)0)->sun_path) + 6];
    int n = snprintf(path, sizeof(path), "%s.lock", socket_path);
    if (n < 0 || (size_t)n >= sizeof(path)) {
        errno = ENAMETOOLONG;
        return -1;
    }
    int fd = inherited >= 0 ? inherited : open(path, O_RDWR | O_CREAT | O_NOFOLLOW | O_CLOEXEC, 0600);
    if (fd < 0)
        return -1;
    struct stat st, named;
    if (fstat(fd, &st) || lstat(path, &named) || !S_ISREG(st.st_mode) ||
        st.st_dev != named.st_dev || st.st_ino != named.st_ino) {
        close(fd);
        errno = EINVAL;
        return -1;
    }
    struct flock lock = {.l_type = F_WRLCK, .l_whence = SEEK_SET};
    if (fcntl(fd, F_SETLK, &lock) < 0 || fcntl(fd, F_SETFD, FD_CLOEXEC) < 0) {
        int saved = errno;
        close(fd);
        errno = saved;
        return -1;
    }
    return fd;
}
#endif
