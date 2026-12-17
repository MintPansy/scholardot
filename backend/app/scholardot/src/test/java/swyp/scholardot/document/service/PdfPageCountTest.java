package swyp.scholardot.document.service;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PdfPageCountTest {

    @Test
    void countsPagesOfValidPdf() throws Exception {
        byte[] bytes;
        try (PDDocument doc = new PDDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            for (int i = 0; i < 3; i++) {
                doc.addPage(new PDPage());
            }
            doc.save(out);
            bytes = out.toByteArray();
        }
        assertEquals(3, PdfTextExtractService.countPagesInBytes(bytes));
    }

    @Test
    void returnsZeroForEmptyOrBrokenInput() {
        assertEquals(0, PdfTextExtractService.countPagesInBytes(null));
        assertEquals(0, PdfTextExtractService.countPagesInBytes(new byte[0]));
        assertEquals(0, PdfTextExtractService.countPagesInBytes("not a pdf".getBytes()));
    }
}
