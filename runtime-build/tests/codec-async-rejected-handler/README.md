# Async codec callback handler rejection

A Handler can reject a post when its Looper is quitting. ATL previously ignored
the false return and drained additional input/output buffers even when no callbacks
could be delivered. The patch stops the pump as soon as the handler refuses a
callback, restores the just-polled free input buffer or releases the just-dequeued
output non-rendering, and increments the existing pause generation so already
queued callbacks are stale. A fresh handler/codec lifecycle is still needed
before playback can resume; this is not silent codec recovery.

The JVM test compiles the actual MediaCodecAsync class from the patch set against
small codec/handler fixtures. Five rejection failures were reproduced; seven
checks (including successful callback delivery) pass with the patch. No hardware
or native-code changes; device integration testing still pending.
