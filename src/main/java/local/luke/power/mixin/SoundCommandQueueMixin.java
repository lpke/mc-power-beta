package local.luke.power.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import local.luke.power.audio.SoundWorker;
import org.spongepowered.asm.mixin.*;
import paulscode.sound.*;

/**
 * Native callers share one lock with the sound thread, which holds it while decoding. The listener is updated every
 * frame, so starting a sound could stall rendering for a whole decode. Commands now wait in a separate queue instead.
 * The engine postpones Play until its batch ends, so a batch stops there and a waiting Pause or Stop still follows it.
 */
@Mixin(value = SoundSystem.class, remap = false)
public class SoundCommandQueueMixin {
  @Shadow protected List<CommandObject> commandQueue;
  @Unique private final ConcurrentLinkedQueue<CommandObject> power$incoming = new ConcurrentLinkedQueue<>();

  @WrapMethod(method = "CommandQueue")
  private boolean power$queue(CommandObject command, Operation<Boolean> original) {
    if (command != null) return commandQueue != null && power$incoming.add(command);
    SoundWorker.busy(true);
    try {
      boolean unfinished;
      do synchronized (SoundSystemConfig.THREAD_SYNC) {
        if (commandQueue != null) SoundWorker.batch(power$incoming, commandQueue);
        unfinished = original.call(command);
      } while (commandQueue != null && !power$incoming.isEmpty());
      return unfinished;
    } finally { SoundWorker.busy(false); }
  }
}
