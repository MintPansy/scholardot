package swyp.scholardot.document.util;

import org.junit.jupiter.api.Test;
import swyp.scholardot.document.util.SentenceSplitter.SourceSentence;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SentenceSplitterTest {

    private static final String M = SentenceSplitter.PARAGRAPH_MARK;

    private static List<SourceSentence> split(String... pages) {
        return SentenceSplitter.split(Arrays.asList(pages));
    }

    @Test
    void assignsParagraphIndexFromMarks() {
        assertEquals(List.of(
                new SourceSentence("First one.", 1, 0),
                new SourceSentence("Second one.", 1, 0),
                new SourceSentence("New paragraph here.", 1, 1)
        ), split(M + "First one. Second\none.\n" + M + "New paragraph\nhere.\n"));
    }

    @Test
    void ignoresMarkInsideSentence() {
        assertEquals(List.of(
                new SourceSentence("The score is x + y here.", 1, 0),
                new SourceSentence("Next.", 1, 0)
        ), split(M + "The score is\n" + M + "x + y\n" + M + "here. Next.\n"));
    }

    @Test
    void joinsHyphenatedLineEvenWhenNextLineIsMarked() {
        assertEquals(List.of(new SourceSentence("An example works.", 1, 0)),
                split(M + "An exam-\n" + M + "ple works.\n"));
    }

    @Test
    void continuesParagraphAcrossPagesWhenNextPageStartsLowercase() {
        assertEquals(List.of(
                new SourceSentence("It was cut", 1, 0),
                new SourceSentence("in the middle.", 2, 0),
                new SourceSentence("Then more.", 2, 0),
                new SourceSentence("Fresh start.", 3, 1)
        ), split(M + "It was cut\n", M + "in the middle. Then more.\n", M + "Fresh start.\n"));
    }

    @Test
    void handlesEmptyPagesAndUnmarkedText() {
        assertTrue(split("", null, " \n" + M + "\n").isEmpty());
        assertEquals(List.of(
                new SourceSentence("One.", 2, 0),
                new SourceSentence("Two.", 2, 0)
        ), split("", "One. Two."));
    }
}
