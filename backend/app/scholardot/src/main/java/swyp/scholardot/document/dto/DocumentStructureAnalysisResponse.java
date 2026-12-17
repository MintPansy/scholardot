package swyp.scholardot.document.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 문서 구조 분석 v1: 전체 합계 + 페이지별 분포.
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentStructureAnalysisResponse {
    private int pageCount;
    private long sentenceCount;
    private int paragraphCount;
    private long mathCount;
    private int imageCount;
    private List<PageStructureStats> pages;
    /** 예상 읽기 시간(분). 원문 글자 수 + 수식·이미지 가산. 내용이 없으면 0 */
    private int estimatedReadingMinutes;
    /** 복잡도 점수 v1 (구조 지표 기반 가중 합). 호환·참고용으로 유지 */
    private DocumentComplexityScore complexity;
}
