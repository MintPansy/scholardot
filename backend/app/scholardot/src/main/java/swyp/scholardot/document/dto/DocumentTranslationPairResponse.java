package swyp.scholardot.document.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentTranslationPairResponse {
    private Long docUnitId;
    private String sourceText;
    private String translatedText;
    /** 원본 PDF 페이지(1-based). 파이프라인이 페이지 단위 추출 시 설정 */
    private Integer sourcePage;
    /** 문서 전체 기준 0-based 문단 번호. 같은 값이면 같은 문단. 이전에 처리한 문서는 null */
    private Integer paragraphIndex;
}
