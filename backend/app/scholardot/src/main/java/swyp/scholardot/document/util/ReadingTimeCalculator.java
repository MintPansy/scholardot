package swyp.scholardot.document.util;

/**
 * 구조 분석 수치로부터 예상 읽기 시간(분)을 계산합니다.
 * <p>
 * {@code minutes = totalSourceChars / charsPerMinute + mathCount * minutesPerMath + imageCount * minutesPerImage}
 * <p>
 * 기준 독자는 <b>영어 원문을 읽는 사람</b>입니다(2026-12-17 결정). 번역문(한국어) 글자 수가 아니라
 * doc_unit 원문(sourceText) 글자 수와 영어 학술 문서 읽기 속도로 계산합니다.
 * 결과는 분 단위 정수로 올림하며, 읽을 내용이 있으면 최소 1분입니다.
 */
public final class ReadingTimeCalculator {

    private ReadingTimeCalculator() {
    }

    public static int estimateMinutes(
            long totalSourceChars,
            long mathCount,
            int imageCount,
            double charsPerMinute,
            double minutesPerMath,
            double minutesPerImage
    ) {
        double textMinutes = charsPerMinute > 0 ? Math.max(0L, totalSourceChars) / charsPerMinute : 0.0;
        double mathMinutes = Math.max(0L, mathCount) * Math.max(0.0, minutesPerMath);
        double imageMinutes = Math.max(0, imageCount) * Math.max(0.0, minutesPerImage);
        double total = textMinutes + mathMinutes + imageMinutes;
        if (total <= 0.0) {
            return 0;
        }
        return Math.max(1, (int) Math.ceil(total));
    }
}
