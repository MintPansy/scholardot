package swyp.scholardot.document.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import swyp.scholardot.doc_units.docUnits.docUnitsEntity;
import swyp.scholardot.doc_units.docUnits.docUnitsRepository;
import swyp.scholardot.document.dto.DocumentComplexityScore;
import swyp.scholardot.document.dto.DocumentStructureAnalysisResponse;
import swyp.scholardot.document.dto.PageStructureStats;
import swyp.scholardot.document.util.ComplexityScoreCalculator;
import swyp.scholardot.document.util.MathExpressionCounter;
import swyp.scholardot.document.util.ReadingTimeCalculator;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
  
@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentStructureAnalysisService {

    private final docUnitsRepository docUnitsRepository;
    private final PdfTextExtractService pdfTextExtractService;

    @Value("${scholardot.complexity.weight-math:4.0}")
    private double complexityWeightMath;

    @Value("${scholardot.complexity.weight-image:2.0}")
    private double complexityWeightImage;

    @Value("${scholardot.complexity.weight-length:0.015}")
    private double complexityWeightLength;

    @Value("${scholardot.reading-time.chars-per-minute:900}")
    private double readingCharsPerMinute;

    @Value("${scholardot.reading-time.minutes-per-math:0.5}")
    private double readingMinutesPerMath;

    @Value("${scholardot.reading-time.minutes-per-image:0.3}")
    private double readingMinutesPerImage;

    @Transactional(readOnly = true)
    public DocumentStructureAnalysisResponse analyze(Long documentId) {
        PdfTextExtractService.PdfPageLayout layout = pdfTextExtractService.extractPageLayout(documentId);
        int pageCount = layout.getPageCount();
        List<docUnitsEntity> units = docUnitsRepository.findByDocumentIdOrderByOrderInDocAsc(documentId);

        Map<Integer, Integer> sentencesByPage = new HashMap<>();
        Map<Integer, Integer> mathByPage = new HashMap<>();
        long mathTotal = 0L;
        long totalSourceChars = 0L;

        for (docUnitsEntity u : units) {
            int p = u.getSourcePage() != null ? u.getSourcePage() : 1;
            if (pageCount > 0) {
                p = Math.max(1, Math.min(p, pageCount));
            }
            sentencesByPage.merge(p, 1, Integer::sum);
            String src = u.getSourceText();
            if (src != null) {
                totalSourceChars += src.length();
            }
            String text = src != null ? src : "";
            int latexOnly = MathExpressionCounter.countMathSpans(text);
            int m = MathExpressionCounter.countMathForStructureAnalysis(text);
            if (log.isDebugEnabled() && latexOnly == 0 && m > 0) {
                log.debug(
                        "[structure-analysis] plain-math heuristic docUnitId={} page={} len={} snippet={}",
                        u.getId(),
                        p,
                        text.length(),
                        text.length() > 200 ? text.substring(0, 200) + "…" : text
                );
            }
            mathByPage.merge(p, m, Integer::sum);
            mathTotal += m;
        }

        int paragraphTotal = 0;
        int imageTotal = 0;
        List<PageStructureStats> pages = new ArrayList<>(pageCount);
        for (int i = 0; i < pageCount; i++) {
            int pageNum = i + 1;
            int para = layout.getParagraphCountPerPage().get(i);
            int img = layout.getImageCountPerPage().get(i);
            paragraphTotal += para;
            imageTotal += img;
            pages.add(PageStructureStats.builder()
                    .pageNumber(pageNum)
                    .sentenceCount(sentencesByPage.getOrDefault(pageNum, 0))
                    .paragraphCount(para)
                    .mathCount(mathByPage.getOrDefault(pageNum, 0))
                    .imageCount(img)
                    .build());
        }

        DocumentComplexityScore complexity = ComplexityScoreCalculator.compute(
                mathTotal,
                imageTotal,
                paragraphTotal,
                units.size(),
                totalSourceChars,
                complexityWeightMath,
                complexityWeightImage,
                complexityWeightLength
        );

        int estimatedReadingMinutes = ReadingTimeCalculator.estimateMinutes(
                totalSourceChars,
                mathTotal,
                imageTotal,
                readingCharsPerMinute,
                readingMinutesPerMath,
                readingMinutesPerImage
        );

        return DocumentStructureAnalysisResponse.builder()
                .pageCount(pageCount)
                .sentenceCount(units.size())
                .paragraphCount(paragraphTotal)
                .mathCount(mathTotal)
                .imageCount(imageTotal)
                .pages(pages)
                .estimatedReadingMinutes(estimatedReadingMinutes)
                .complexity(complexity)
                .build();
    }
}
