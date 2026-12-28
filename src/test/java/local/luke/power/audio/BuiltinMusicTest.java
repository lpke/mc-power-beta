package local.luke.power.audio;

import java.security.MessageDigest;
import java.util.HexFormat;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BuiltinMusicTest {
  @Test void modesContainThePinnedSoundtrackGroups() {
    assertEquals(107, BuiltinMusic.TRACKS.size());
    assertEquals(12, BuiltinMusic.VANILLA.size());
    assertTrue(BuiltinMusic.VANILLA.stream().allMatch(id -> BuiltinMusic.find(id) != null));
    assertEquals(BuiltinMusic.TRACKS.stream().filter(t -> t.era().equals("Alpha") && t.usage().equals("Overworld"))
        .map(BuiltinMusic.Track::id).collect(java.util.stream.Collectors.toSet()), new java.util.HashSet<>(BuiltinMusic.VANILLA));
    assertEquals("creative4.ogg (Aria Math)", BuiltinMusic.label("creative4.ogg"));
    assertEquals("axolotl.ogg", BuiltinMusic.label("axolotl.ogg"));
    assertEquals("dragon_fish.ogg", BuiltinMusic.label("dragon_fish.ogg"));
    assertEquals("shuniji.ogg", BuiltinMusic.label("shuniji.ogg"));
  }
  @Test void tracksResolveByStemWithOrWithoutThePrefixAndExtension() {
    for (var track : BuiltinMusic.TRACKS) {
      String stem = track.file().substring(0, track.file().length() - ".ogg".length());
      for (String id : new String[]{track.id(), track.file(), stem, "music:" + stem, stem + ".mus"}) assertSame(track, BuiltinMusic.find(id), id);
      assertNull(BuiltinMusic.find("other:" + track.file())); assertNull(BuiltinMusic.find("folder/" + track.file()));
    }
    assertNull(BuiltinMusic.find("")); assertNull(BuiltinMusic.find("music:")); assertNull(BuiltinMusic.find("calm1."));
    assertEquals("calm1.mus", BuiltinMusic.filename("music:calm1.mus")); assertEquals("calm1.mus", BuiltinMusic.filename("calm1.mus"));
  }
  @Test void creativeTracksHaveASeparateGroupAndHistoricalIdsStayStable() {
    assertEquals(6, BuiltinMusic.TRACKS.stream().filter(BuiltinMusic.Track::creative).count());
    assertEquals("Beta / Creative", BuiltinMusic.find("music:creative4.ogg").group());
    assertEquals("Alpha", BuiltinMusic.find("music:calm1.mus").group());
    assertEquals(java.util.List.of("Alpha", "Beta / Creative", "Update Aquatic", "Caves & Cliffs",
        "The Wild Update", "Trails & Tales", "Tricky Trials", "Chase the Skies", "Chaos Cubed"),
        BuiltinMusic.TRACKS.stream().filter(BuiltinMusic.Track::background).map(BuiltinMusic.Track::group).distinct().toList());
    assertEquals("Chaos Cubed", BuiltinMusic.find("music:shores.ogg").group());
    assertEquals(56, BuiltinMusic.TRACKS.stream().filter(BuiltinMusic.Track::background).count());
    assertEquals(107, BuiltinMusic.TRACKS.stream().map(BuiltinMusic.Track::id).distinct().count());
    assertEquals("Beta / Menu", BuiltinMusic.find("music:mutation.ogg").group());
    assertEquals("Beta / Credits", BuiltinMusic.find("music:alpha.ogg").group());
    assertEquals("Tricky Trials / Records", BuiltinMusic.find("music:creator.ogg").group());
  }
  @Test void everyBundledFileMatchesTheOfficialAssetIndex() {
    BuiltinMusic.TRACKS.parallelStream().forEach(BuiltinMusicTest::assertOfficialFile);
  }
  private static void assertOfficialFile(BuiltinMusic.Track track) {
    try (var in = BuiltinMusicTest.class.getResourceAsStream("/assets/powerbeta/music/" + track.file())) {
      assertNotNull(in, track.file());
      var digest = MessageDigest.getInstance("SHA-1"); byte[] buffer = new byte[1 << 16]; long size = 0;
      for (int read; (read = in.read(buffer)) > 0; size += read) digest.update(buffer, 0, read);
      assertEquals(track.size(), size, track.file());
      assertEquals(track.sha1(), HexFormat.of().formatHex(digest.digest()), track.file());
    } catch (java.io.IOException | java.security.GeneralSecurityException failure) { throw new AssertionError(track.file(), failure); }
  }
  @Test void extraAndDimensionTracksRemainAvailableOutsideBeta() {
    assertEquals(15, BuiltinMusic.TRACKS.stream().filter(t -> t.usage().equals("Album extras")).count());
    var dimensions = BuiltinMusic.TRACKS.stream()
        .filter(t -> java.util.Set.of("Nether", "End").contains(t.usage())).toList();
    assertEquals(9, dimensions.size());
    for (var track : dimensions) assertFalse(BuiltinMusic.VANILLA.contains(track.id()));
  }
}
