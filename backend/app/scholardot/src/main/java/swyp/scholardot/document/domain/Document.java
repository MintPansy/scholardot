package swyp.scholardot.document.domain;

import swyp.scholardot.document.enums.DocumentFileType;
import swyp.scholardot.document.enums.DocumentStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "documents")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 문서 소유자 (User.id)
    @Column(nullable = false)
    private Long ownerId;

    @Column(nullable = false)
    private String title;

    // 원본 / 번역 언어
    @Column(length = 2, nullable = false)
    private String languageSrc;

    @Column(length = 2, nullable = false)
    private String languageTgt;

    // PDF 페이지 수
    private Integer totalPages;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DocumentStatus status;

    private Instant lastOpenedAt;

    // 문서에 딸린 파일들
    @OneToMany(
            mappedBy = "document",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<DocumentFile> files = new ArrayList<>();

    /* ===== 생성자 ===== */
    public Document(
            Long ownerId,
            String title,
            String languageSrc,
            String languageTgt,
            Integer totalPages
    ) {
        this.ownerId = ownerId;
        this.title = title;
        this.languageSrc = languageSrc;
        this.languageTgt = languageTgt;
        this.totalPages = totalPages;
        this.status = DocumentStatus.UPLOADED;
    }

    /* ===== 상태 변경 ===== */

    /** 사용자가 지정한 표시 이름으로 바꾼다. 검증은 서비스 계층에서 수행한다. */
    public void rename(String newTitle) {
        this.title = newTitle;
    }

    /** PDF 페이지 수를 기록한다. 0 이하 값은 무시한다. */
    public void updateTotalPages(int pages) {
        if (pages > 0) {
            this.totalPages = pages;
        }
    }

    /** 원본 PDF의 업로드 당시 파일명. 없으면 null */
    public String getOriginalFilename() {
        return files.stream()
                .filter(f -> f.getFileType() == DocumentFileType.ORIGINAL_PDF)
                .map(DocumentFile::getOriginalFilename)
                .findFirst()
                .orElse(null);
    }

    /* ===== 연관관계 편의 메서드 ===== */
    public void addFile(DocumentFile file) {
        files.add(file);
        file.setDocument(this);
    }
}
