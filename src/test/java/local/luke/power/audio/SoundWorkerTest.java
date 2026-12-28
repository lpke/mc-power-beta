package local.luke.power.audio;

import static org.junit.jupiter.api.Assertions.*;

import java.util.*;
import org.junit.jupiter.api.Test;
import paulscode.sound.CommandObject;

class SoundWorkerTest {
  private static List<List<Integer>> batches(int... commands) {
    var incoming = new ArrayDeque<CommandObject>(); for (int command : commands) incoming.add(new CommandObject(command, "BgMusic"));
    var result = new ArrayList<List<Integer>>();
    while (!incoming.isEmpty()) {
      var batch = new ArrayList<CommandObject>(); SoundWorker.batch(incoming, batch);
      assertFalse(batch.isEmpty()); result.add(batch.stream().map(command -> command.Command).toList());
    }
    return result;
  }

  @Test void commandsIssuedAfterPlayNeverRunBeforeIt() {
    assertEquals(List.of(List.of(CommandObject.SET_VOLUME, CommandObject.PLAY), List.of(CommandObject.PAUSE)),
        batches(CommandObject.SET_VOLUME, CommandObject.PLAY, CommandObject.PAUSE));
    assertEquals(List.of(List.of(CommandObject.STOP, CommandObject.PLAY, CommandObject.PLAY), List.of(CommandObject.STOP, CommandObject.PLAY)),
        batches(CommandObject.STOP, CommandObject.PLAY, CommandObject.PLAY, CommandObject.STOP, CommandObject.PLAY));
  }
  @Test void everythingElseRunsTogetherInOrder() {
    assertEquals(List.of(List.of(CommandObject.PAUSE, CommandObject.SET_VOLUME, CommandObject.STOP)),
        batches(CommandObject.PAUSE, CommandObject.SET_VOLUME, CommandObject.STOP));
  }
}
