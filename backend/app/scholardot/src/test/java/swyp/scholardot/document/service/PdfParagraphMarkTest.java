package swyp.scholardot.document.service;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.junit.jupiter.api.Test;
import swyp.scholardot.document.util.SentenceSplitter;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PdfParagraphMarkTest {

    /** 빈 줄 없이 첫 줄 들여쓰기로만 구분된 문단도 나눈다. */
    @Test
    void detectsIndentedParagraphs() throws Exception {
        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage();
            doc.addPage(page);
            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
                writeLine(cs, 72, 700, "The first paragraph starts here and it");
                writeLine(cs, 72, 686, "continues on this line. It has two sentences.");
                writeLine(cs, 100, 672, "The second paragraph is indented and");
                writeLine(cs, 72, 658, "ends here.");
            }

            var pages = PdfTextExtractService.extractMarkedPages(doc);
            var sentences = SentenceSplitter.split(pages);

            assertEquals(3, sentences.size());
            assertEquals(0, sentences.get(0).paragraphIndex());
            assertEquals(0, sentences.get(1).paragraphIndex());
            assertEquals("The second paragraph is indented and ends here.", sentences.get(2).text());
            assertEquals(1, sentences.get(2).paragraphIndex());
            assertEquals(List.of(2), PdfTextExtractService.countParagraphsByPage(pages));
        }
    }

    private static void writeLine(PDPageContentStream cs, float x, float y, String text) throws Exception {
        cs.beginText();
        cs.newLineAtOffset(x, y);
        cs.showText(text);
        cs.endText();
    }
}
