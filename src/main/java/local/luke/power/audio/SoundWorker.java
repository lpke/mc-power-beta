package local.luke.power.audio;

import java.util.List;
import java.util.Queue;
import paulscode.sound.CommandObject;

/** Whether the native sound thread is running commands, which can decode a whole file while it holds the engine lock. */
public final class SoundWorker {
  private static volatile boolean busy;
  private SoundWorker() {}

  public static void busy(boolean value) { busy = value; }
  /** Engine queries such as {@code playing} would make the caller wait until the current commands finish. */
  public static boolean busy() { return busy; }

  /**
   * Moves the commands that may run together. The engine postpones Play and raw audio to the end of a batch, so nothing
   * issued after one may join it: a waiting Pause or Stop would otherwise run first.
   */
  public static void batch(Queue<CommandObject> incoming, List<CommandObject> commands) {
    boolean postponed = false;
    for (CommandObject next; (next = incoming.peek()) != null; incoming.poll()) {
      boolean postpones = next.Command == CommandObject.PLAY || next.Command == CommandObject.FEED_RAW_AUDIO_DATA;
      if (postponed && !postpones) return;
      postponed = postpones;
      commands.add(next);
    }
  }
}
