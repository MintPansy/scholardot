package swyp.scholardot.document.util;

import java.util.ArrayList;
import java.util.List;

/**
 * 페이지별 PDF 텍스트를 문장으로 나누고, 문장마다 페이지와 문단 번호를 붙입니다.
 * <p>
 * 문단 시작 위치는 입력 텍스트의 {@link #PARAGRAPH_MARK}로 전달받습니다. 문장 분할 자체는 표시의 영향을 받지 않으며,
 * 문장 중간에 있는 표시(수식·단 나눔으로 인한 오탐)는 무시합니다.
 */
public final class SentenceSplitter {

    /** 문단 시작 표시 (유니코드 PARAGRAPH SEPARATOR) */
    public static final String PARAGRAPH_MARK = "\u2029";

    /**
     * @param page           1-based 페이지 번호
     * @param paragraphIndex 문서 전체 기준 0-based 문단 번호
     */
    public record SourceSentence(String text, int page, int paragraphIndex) {
    }

    private SentenceSplitter() {
    }

    public static String removeMarks(String text) {
        return text == null ? null : text.replace(PARAGRAPH_MARK, "");
    }

    public static List<SourceSentence> split(List<String> markedPages) {
        List<SourceSentence> result = new ArrayList<>();
        int paragraphIndex = -1;
        for (int p = 0; p < markedPages.size(); p++) {
            boolean firstOnPage = true;
            for (String part : splitPage(markedPages.get(p))) {
                String raw = removeMarks(part).trim();
                if (raw.isEmpty()) {
                    continue;
                }
                boolean startsParagraph = part.startsWith(PARAGRAPH_MARK);
                // 페이지 첫 줄은 항상 문단 시작으로 감지된다. 소문자로 시작하면 앞 페이지 문단의 연속으로 본다.
                if (firstOnPage && Character.isLowerCase(raw.codePointAt(0))) {
                    startsParagraph = false;
                }
                if (startsParagraph || paragraphIndex < 0) {
                    paragraphIndex++;
                }
                firstOnPage = false;
                result.add(new SourceSentence(PdfExtractTextNormalizer.normalize(raw), p + 1, paragraphIndex));
            }
        }
        return result;
    }

    /** 줄바꿈을 합친 뒤 문장으로 나눈다. 문단 표시는 줄 맨 앞에 남겨 둔다. */
    private static String[] splitPage(String rawText) {
        if (rawText == null || rawText.isBlank()) {
            return new String[0];
        }
        String[] lines = rawText.replace("\r\n", "\n").replace("\r", "\n").split("\n");

        // Merge hard line breaks inside paragraphs to avoid splitting mid-sentence.
        StringBuilder merged = new StringBuilder(rawText.length());
        boolean pendingMark = false;
        for (int i = 0; i < lines.length; i++) {
            pendingMark |= lines[i].contains(PARAGRAPH_MARK);
            String line = removeMarks(lines[i]).trim();
            if (line.isEmpty()) {
                continue;
            }
            if (pendingMark) {
                merged.append(PARAGRAPH_MARK);
                pendingMark = false;
            }

            // Handle hyphenated line breaks: "exam-" + "ple" -> "example"
            if (line.endsWith("-") && i + 1 < lines.length && !removeMarks(lines[i + 1]).trim().isEmpty()) {
                merged.append(line, 0, line.length() - 1);
                continue;
            }
            merged.append(line).append(' ');
        }

        // Simple sentence split for English text.
        return merged.toString().replaceAll("\\s+", " ").trim().split("(?<=[.!?])\\s+");
    }
}
