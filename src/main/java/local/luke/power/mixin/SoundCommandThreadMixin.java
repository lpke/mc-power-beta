package local.luke.power.mixin;

import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import org.spongepowered.asm.mixin.*;
import paulscode.sound.CommandThread;
import paulscode.sound.SimpleThread;

/**
 * Callers wake this thread with an interrupt after every command. They no longer wait for its current work, so a real
 * interrupt could land inside a decoder read and close its file. A permit wakes the same sleep without that risk.
 * Shutting down still interrupts, so a blocked read cannot hold up closing the game.
 */
@Mixin(value = CommandThread.class, remap = false)
public abstract class SoundCommandThreadMixin extends SimpleThread {
  @Unique private final Semaphore power$wake = new Semaphore(0);

  @Override public void interrupt() {
    if (power$wake.availablePermits() == 0) power$wake.release();
    if (dying()) super.interrupt();
  }

  @Override protected void snooze(long milliseconds) {
    try { power$wake.tryAcquire(milliseconds, TimeUnit.MILLISECONDS); }
    catch (InterruptedException stopped) { /* Native sleep also treats this as a wake-up. */ }
    power$wake.drainPermits();
  }
}
