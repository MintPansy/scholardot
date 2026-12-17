package swyp.scholardot.document.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import swyp.scholardot.document.dto.DocumentStructureAnalysisResponse;
import swyp.scholardot.document.exception.DocumentAccessDeniedException;
import swyp.scholardot.document.security.DocumentAccessGuard;
import swyp.scholardot.document.service.DocumentAssetService;
import swyp.scholardot.document.service.DocumentContentSummaryService;
import swyp.scholardot.document.service.DocumentHistoryService;
import swyp.scholardot.document.service.DocumentPipelineService;
import swyp.scholardot.document.service.DocumentService;
import swyp.scholardot.document.service.DocumentStructureAnalysisService;

import java.util.Map;

@Slf4j
@Tag(name = "문서 처리 파이프라인", description = "문서의 전체 처리 과정을 관리하는 API")
@RestController
@RequestMapping("/api/v1/documents")
@RequiredArgsConstructor
public class DocumentPipelineController {

    private final DocumentPipelineService documentPipelineService;
    private final DocumentHistoryService documentHistoryService;
    private final DocumentService documentService;
    private final DocumentStructureAnalysisService documentStructureAnalysisService;
    private final DocumentContentSummaryService documentContentSummaryService;
    private final DocumentAssetService documentAssetService;
    private final DocumentAccessGuard documentAccessGuard;

    @Operation(summary = "문서 처리 파이프라인 실행", description = "특정 문서 ID에 대해 텍스트 추출, 번역, 저장 파이프라인을 비동기로 실행합니다.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "202", description = "파이프라인 처리 시작"),
            @ApiResponse(responseCode = "404", description = "문서 ID가 존재하지 않음"),
            @ApiResponse(responseCode = "500", description = "파이프라인 실행 중 서버 오류")
    })
    @PostMapping("/{documentId}/process")
    public ResponseEntity<Map<String, String>> processDocument(
            @Parameter(description = "처리할 문서의 ID", required = true) @PathVariable Long documentId,
            @Parameter(description = "기존에 처리된 'doc_units'가 있을 경우 덮어쓸지 여부. 기본값은 false.")
            @RequestParam(defaultValue = "false") boolean overwrite
    ) {
        documentAccessGuard.requireOwner(documentId);
        log.info("API 요청: documentId {} 문서를 처리 요청 받음. Overwrite: {}", documentId, overwrite);
        documentPipelineService.processDocumentAsync(documentId, overwrite);
        return ResponseEntity.accepted().body(Map.of("message", "Document processing initiated for documentId: " + documentId));
    }

    @Operation(summary = "문서 번역 쌍 조회", description = "특정 문서의 원문-번역 문장 쌍을 1:1로 조회합니다.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "번역 쌍 조회 성공"),
            @ApiResponse(responseCode = "404", description = "문서 ID가 없거나 번역 데이터가 없음")
    })
    @GetMapping("/{documentId}/translation-pairs")
    public ResponseEntity<java.util.List<swyp.scholardot.document.dto.DocumentTranslationPairResponse>> getTranslationPairs(
            @Parameter(description = "번역 쌍을 조회할 문서 ID", required = true) @PathVariable Long documentId
    ) {
        documentAccessGuard.requireOwner(documentId);
        log.info("API 요청: documentId {} 번역 쌍 조회 요청 받음.", documentId);
        java.util.List<swyp.scholardot.document.dto.DocumentTranslationPairResponse> translationPairs =
                documentPipelineService.getTranslationPairsForDocument(documentId);

        if (translationPairs.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(translationPairs);
    }

    @Operation(summary = "번역 진행률 조회", description = "문서 번역 진행률(상태별 개수)을 조회합니다.")
    @GetMapping("/{documentId}/translation-progress")
    public ResponseEntity<swyp.scholardot.document.dto.DocumentTranslationProgressResponse> getTranslationProgress(
            @Parameter(description = "진행률을 조회할 문서 ID", required = true) @PathVariable Long documentId
    ) {
        documentAccessGuard.requireOwner(documentId);
        return ResponseEntity.ok(documentPipelineService.getTranslationProgress(documentId));
    }

    @Operation(
            summary = "문서 구조 분석",
            description = "PDF 페이지 수·문단·이미지(페이지별)와 doc_unit 기준 문장·수식(KaTeX 구분 규칙) 집계를 반환합니다."
    )
    @GetMapping("/{documentId}/structure-analysis")
    public ResponseEntity<DocumentStructureAnalysisResponse> getStructureAnalysis(
            @Parameter(description = "문서 ID", required = true) @PathVariable Long documentId
    ) {
        documentAccessGuard.requireOwner(documentId);
        return ResponseEntity.ok(documentStructureAnalysisService.analyze(documentId));
    }

    @Operation(
            summary = "논문 내용 요약",
            description = "번역 파이프라인 완료 후 생성된 논문 개요(주제·방법·결과·한계)를 반환합니다."
    )
    @GetMapping("/{documentId}/content-summary")
    public ResponseEntity<swyp.scholardot.document.dto.DocumentContentSummaryResponse> getContentSummary(
            @Parameter(description = "문서 ID", required = true) @PathVariable Long documentId
    ) {
        documentAccessGuard.requireOwner(documentId);
        return ResponseEntity.ok(documentContentSummaryService.getSummary(documentId));
    }

    @Operation(
            summary = "Figure/Table 자산 및 본문 참조",
            description = "PDF에서 추출한 Figure/Table 캡션·페이지와, doc_units 본문의 참조 표현을 자산에 연결한 결과를 반환합니다."
    )
    @GetMapping("/{documentId}/assets")
    public ResponseEntity<swyp.scholardot.document.dto.DocumentAssetsBundleResponse> getDocumentAssets(
            @Parameter(description = "문서 ID", required = true) @PathVariable Long documentId
    ) {
        documentAccessGuard.requireOwner(documentId);
        return ResponseEntity.ok(documentAssetService.getAssetsWithReferences(documentId));
    }

    @Operation(summary = "문서 삭제", description = "문서와 관련된 모든 데이터(번역, 메모, 파일)를 삭제합니다.")
    @DeleteMapping("/{documentId}")
    public ResponseEntity<Void> deleteDocument(@PathVariable Long documentId) {
        Long userId = documentAccessGuard.requireUserId();
        documentService.delete(documentId, userId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "문서 이름 변경", description = "문서의 표시 이름을 바꿉니다. 소유자만 가능하며, title이 비어 있으면 원본 PDF 파일명으로 되돌립니다.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "변경 성공"),
            @ApiResponse(responseCode = "400", description = "이름이 너무 김"),
            @ApiResponse(responseCode = "401", description = "로그인 필요"),
            @ApiResponse(responseCode = "403", description = "문서 소유자가 아님"),
            @ApiResponse(responseCode = "404", description = "문서 없음")
    })
    @PatchMapping("/{documentId}")
    public ResponseEntity<swyp.scholardot.document.dto.DocumentRenameResponse> renameDocument(
            @PathVariable Long documentId,
            @RequestBody swyp.scholardot.document.dto.DocumentRenameRequest request
    ) {
        Long userId = documentAccessGuard.requireUserId();
        return ResponseEntity.ok(documentService.rename(documentId, userId, request.getTitle()));
    }

    @Operation(
            summary = "번역 기록 목록 조회",
            description = "로그인한 사용자 본인의 번역 완료 문서 목록을 조회합니다. 소유자는 JWT에서 결정하며, "
                    + "ownerId 쿼리 파라미터는 구버전 호환용으로만 받고 로그인 사용자와 다르면 403을 반환합니다."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "번역 기록 목록 조회 성공"),
            @ApiResponse(responseCode = "401", description = "로그인 필요"),
            @ApiResponse(responseCode = "403", description = "ownerId가 로그인 사용자와 다름")
    })
    @GetMapping("/translation-histories")
    public ResponseEntity<java.util.List<swyp.scholardot.document.dto.DocumentTranslationHistoryItemResponse>> getTranslationHistories(
            @Parameter(description = "(구버전 호환) 문서 소유자 ID. 생략 권장") @RequestParam(required = false) Long ownerId
    ) {
        Long userId = documentAccessGuard.requireUserId();
        if (ownerId != null && !ownerId.equals(userId)) {
            throw new DocumentAccessDeniedException("다른 사용자의 문서 목록은 조회할 수 없습니다.");
        }
        return ResponseEntity.ok(documentHistoryService.getTranslationHistory(userId));
    }
}
