package swyp.scholardot.document.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class DocumentRenameResponse {
    private Long documentId;
    /** 변경 후 표시 이름 */
    private String title;
    /** 업로드 당시 원본 PDF 파일명 (되돌리기 안내용) */
    private String originalFilename;
}
