"use client";

import { useId, useState } from "react";
import styles from "./DocumentAnalysisSummary.module.css";
import type {
  DocumentStructureAnalysis,
} from "@/app/services/document";
import { track } from "@/lib/analytics";

function formatInt(n: number): string {
  return new Intl.NumberFormat("ko-KR").format(Math.round(n));
}

function formatFixed(n: number, digits = 1): string {
  return new Intl.NumberFormat("ko-KR", {
    minimumFractionDigits: digits,
    maximumFractionDigits: digits,
  }).format(n);
}

/** 35 → "약 35분", 95 → "약 1시간 35분" */
export function formatReadingTime(minutes: number): string {
  const m = Math.max(1, Math.round(minutes));
  if (m < 60) return `약 ${m}분`;
  const h = Math.floor(m / 60);
  const rest = m % 60;
  return rest === 0 ? `약 ${h}시간` : `약 ${h}시간 ${rest}분`;
}

type Props = {
  data: DocumentStructureAnalysis | null;
  loading: boolean;
  error: string | null;
  documentId?: string | number;
};

export default function DocumentAnalysisSummary({
  data,
  loading,
  error,
  documentId,
}: Props) {
  const [open, setOpen] = useState(false);
  const detailId = useId();

  if (loading) {
    return (
      <section className={styles.section} aria-busy="true">
        <div className={styles.loadingRow}>
          <span className={styles.spinner} aria-hidden />
          <span className={styles.loadingText}>예상 읽기 시간을 계산하는 중…</span>
        </div>
      </section>
    );
  }

  if (error) {
    return (
      <section className={styles.section}>
        <p className={styles.errorText} role="status">
          {error}
        </p>
      </section>
    );
  }

  if (!data) {
    return null;
  }

  const c = data.complexity;
  const minutes = data.estimatedReadingMinutes;
  const hasMinutes = typeof minutes === "number" && minutes > 0;

  const handleToggle = () => {
    const next = !open;
    setOpen(next);
    track({ name: "analysis_summary_toggle", open: next, documentId });
  };

  return (
    <section className={styles.section} aria-label="문서 분석 요약">
      <div className={styles.summaryBar}>
        <p className={styles.summaryLine}>
          {hasMinutes ? (
            <>
              <span className={styles.summaryLabel}>예상 읽기 시간</span>{" "}
              <strong className={styles.summaryValue}>
                {formatReadingTime(minutes)}
              </strong>
              <span className={styles.summaryDot} aria-hidden>
                ·
              </span>
            </>
          ) : null}
          <span>{formatInt(data.pageCount)}쪽</span>
        </p>
        <button
          type="button"
          className={styles.toggleButton}
          aria-expanded={open}
          aria-controls={detailId}
          onClick={handleToggle}>
          {open ? "상세 분석 접기" : "상세 분석 보기"}
          <span
            className={`${styles.toggleChevron} ${open ? styles.toggleChevronOpen : ""}`}
            aria-hidden>
            ▾
          </span>
        </button>
      </div>

      <div id={detailId} hidden={!open} className={styles.detail}>
        <p className={styles.sectionHint}>
          PDF 구조와 문장 단위 파이프라인 기준 집계입니다. 예상 읽기 시간은
          영어 원문을 읽는 속도를 기준으로, 원문 분량에 수식·이미지 수를 더해
          계산한 대략적인 값입니다.
        </p>

        <div className={styles.statGrid}>
          <div className={styles.statCard}>
            <span className={styles.statLabel}>페이지</span>
            <span className={styles.statValue}>{formatInt(data.pageCount)}</span>
          </div>
          <div className={styles.statCard}>
            <span className={styles.statLabel}>문장</span>
            <span className={styles.statValue}>
              {formatInt(Number(data.sentenceCount))}
            </span>
          </div>
          <div className={styles.statCard}>
            <span className={styles.statLabel}>문단</span>
            <span className={styles.statValue}>
              {formatInt(data.paragraphCount)}
            </span>
          </div>
          <div className={styles.statCard}>
            <span className={styles.statLabel}>수식 구간</span>
            <span className={styles.statValue}>{formatInt(Number(data.mathCount))}</span>
          </div>
          <div className={styles.statCard}>
            <span className={styles.statLabel}>이미지</span>
            <span className={styles.statValue}>{formatInt(data.imageCount)}</span>
          </div>
        </div>

        {data.pages.length > 0 && (
          <div className={styles.pageTableWrap}>
            <h3 className={styles.tableTitle}>페이지별 분포</h3>
            <div className={styles.tableScroll}>
              <table className={styles.table}>
                <thead>
                  <tr>
                    <th scope="col">페이지</th>
                    <th scope="col">문장</th>
                    <th scope="col">문단</th>
                    <th scope="col">수식</th>
                    <th scope="col">이미지</th>
                  </tr>
                </thead>
                <tbody>
                  {data.pages.map((p) => (
                    <tr key={p.pageNumber}>
                      <td>{p.pageNumber}</td>
                      <td>{formatInt(p.sentenceCount)}</td>
                      <td>{formatInt(p.paragraphCount)}</td>
                      <td>{formatInt(p.mathCount)}</td>
                      <td>{formatInt(p.imageCount)}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        )}

        {c != null && (
          <div className={styles.complexityCard}>
            <div className={styles.complexityMain}>
              <span className={styles.complexityLabel}>
                복잡도 점수 (v1){" "}
                <span className={styles.referenceTag}>참고용</span>
              </span>
              <span className={styles.complexityScore}>{formatFixed(c.score, 2)}</span>
            </div>
            <div className={styles.complexityMeta}>
              <span>
                수식·이미지 수와 평균 문단 길이({formatFixed(c.averageParagraphLength, 1)}자)의
                가중 합입니다. 난이도 판정이 아닙니다.
              </span>
            </div>
            <div className={styles.complexityBreakdown}>
              <div className={styles.breakdownItem}>
                <span className={styles.breakdownLabel}>수식 항</span>
                <span className={styles.breakdownVal}>
                  {formatFixed(c.mathContribution, 2)}
                </span>
              </div>
              <div className={styles.breakdownItem}>
                <span className={styles.breakdownLabel}>이미지 항</span>
                <span className={styles.breakdownVal}>
                  {formatFixed(c.imageContribution, 2)}
                </span>
              </div>
              <div className={styles.breakdownItem}>
                <span className={styles.breakdownLabel}>길이 항</span>
                <span className={styles.breakdownVal}>
                  {formatFixed(c.lengthContribution, 2)}
                </span>
              </div>
            </div>
          </div>
        )}
      </div>
    </section>
  );
}
