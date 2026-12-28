package local.luke.power.fastplace;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class SlabRestrictionTest {
  @Test
  void doubleSlabsUseExactlyTheSameFaceRulesAsFullBlocks() {
    for (int first = 0; first < 6; first++)
      for (int face = 0; face < 6; face++)
        for (int dy = -2; dy <= 2; dy++) {
          assertEquals(face, SlabPolicy.restrictionFace(SlabMode.DOUBLE, first, 70, 70 + dy, face));
        }
  }

  @Test
  void halfSlabSideContinuationNeverEscapesItsStartingLayerOrHorizontalFace() {
    for (var mode : new SlabMode[] {SlabMode.CONTINUOUS, SlabMode.MATCH_FIRST}) {
      for (int first = 0; first < 6; first++)
        for (int face = 0; face < 6; face++)
          for (int dy = -1; dy <= 1; dy++) {
            int effective = SlabPolicy.restrictionFace(mode, first, 70, 70 + dy, face);
            assertEquals(first < 2 && face >= 2 && dy == 0 ? first : face, effective);
          }
    }
  }

}
