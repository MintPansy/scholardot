package swyp.scholardot.document.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;

@Getter
@AllArgsConstructor
public class DocumentTranslationHistoryItemResponse {
    private Long documentId;
    private String title;
    private String languageSrc;
    private String languageTgt;
    /** 조회 시 비어 있으면 서비스에서 백필한다 */
    @lombok.Setter
    private Integer totalPages;
    private Instant lastTranslatedAt;
}
