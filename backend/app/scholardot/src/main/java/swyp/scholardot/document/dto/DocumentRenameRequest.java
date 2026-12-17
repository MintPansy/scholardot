package swyp.scholardot.document.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 문서 표시 이름 변경 요청. title이 비어 있으면 원본 PDF 파일명으로 되돌린다.
 */
@Getter
@Setter
@NoArgsConstructor
public class DocumentRenameRequest {
    private String title;
}
