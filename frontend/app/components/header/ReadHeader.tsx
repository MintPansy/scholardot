"use client";

import Link from "next/link";
import Image from "next/image";
import styles from "./readHeader.module.css";
import HeaderModal from "../modal/HeaderModal";
import ReadModeToggle from "./toggle/ReadModeToggle";
import EditableDocumentTitle from "./EditableDocumentTitle";
import type { ReadMode } from "@/app/hooks/useReadMode";

interface ReadHeaderProps {
  fileName: string;
  currentPage: number;
  totalPages: number;
  onPageChange: (page: number) => void;
  onToggleSidebar: () => void;
  isSidebarOpen: boolean;
  sidebarToggleRef?: React.Ref<HTMLButtonElement>;
  readMode: ReadMode;
  onReadModeChange: (mode: ReadMode) => void;
  /** 0~1, 본문 세로 스크롤 기준 현재 읽기 위치 */
  readingScrollFraction?: number;
  /** 화면 상단 기준 현재 문장 순번(1-based) · 전체 문장 수 */
  readingSentenceLabel?: string;
  /** 있으면 제목을 더블클릭해 이름을 바꿀 수 있다. 빈 문자열은 원래 파일명으로 되돌리기 */
  onRenameTitle?: (nextTitle: string) => Promise<void>;
}

export default function ReadHeader({
  fileName,
  currentPage,
  totalPages,
  onToggleSidebar,
  isSidebarOpen,
  sidebarToggleRef,
  readMode,
  onReadModeChange,
  readingScrollFraction = 0,
  readingSentenceLabel,
  onRenameTitle,
}: ReadHeaderProps) {
  const pct = Math.round(
    Math.min(100, Math.max(0, (readingScrollFraction ?? 0) * 100))
  );
  return (
    <header className={styles.header}>
      <div className={styles.container}>
        <Link href={"/"} className={styles.link}>
          <Image
            src="/svglogo.svg"
            alt="ScholarDot"
            width={180}
            height={60}
            className={styles.logoImage}
          />
        </Link>
        <div className={styles.readHeaderLeftControls}>
          <button
            ref={sidebarToggleRef}
            type="button"
            className={styles.readHeaderUserImageButton}
            onClick={onToggleSidebar}
            aria-label={isSidebarOpen ? "사이드바 닫기" : "사이드바 열기"}
            aria-expanded={isSidebarOpen}>
            <Image src="/slide.svg" alt="" width={24} height={24} />
          </button>
          <div
            className={styles.readHeaderPageNumber}
            role="status"
            aria-live="polite"
            aria-label={`현재 ${currentPage}페이지, 전체 ${totalPages}페이지`}>
            <span className={styles.readHeaderPageNumberCurrent}>
              {currentPage}
            </span>
            <span className={styles.readHeaderPageNumberSeparator}>/</span>
            <span className={styles.readHeaderPageNumberTotal}>
              {totalPages}
            </span>
            <span className={styles.readHeaderPageNumberUnit}>페이지</span>
          </div>
          <div
            className={styles.readProgressWrap}
            role="progressbar"
            aria-valuenow={pct}
            aria-valuemin={0}
            aria-valuemax={100}
            aria-label="문서 읽기 진행 위치"
            title={
              readingSentenceLabel
                ? `${readingSentenceLabel} · ${pct}%`
                : `읽기 진행 ${pct}%`
            }>
            <div className={styles.readProgressTrack}>
              <div
                className={styles.readProgressFill}
                style={{ width: `${pct}%` }}
              />
            </div>
            <div className={styles.readProgressMeta}>
              {readingSentenceLabel ? (
                <span className={styles.readProgressSentence}>
                  {readingSentenceLabel}
                </span>
              ) : null}
              <span className={styles.readProgressPercent}>{pct}%</span>
            </div>
          </div>
        </div>
        <EditableDocumentTitle title={fileName} onRename={onRenameTitle} />
        <div className={styles.readHeaderRightSection}>
          <ReadModeToggle
            readMode={readMode}
            onReadModeChange={onReadModeChange}
          />
          <HeaderModal isReadHeader={true} className={styles.readHeaderModal} />
        </div>
      </div>
    </header>
  );
}
