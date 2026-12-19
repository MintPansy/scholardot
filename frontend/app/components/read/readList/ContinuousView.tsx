import SentenceText, { type SentenceSide } from "./SentenceText";
import styles from "./readList.module.css";

interface ContinuousViewProps {
  docUnitId: number;
  /** 이어 읽는 언어 */
  main: SentenceSide;
  /** 펼쳤을 때만 보이는 언어 */
  alt: SentenceSide;
  isAltOpen: boolean;
  onToggleAlt: () => void;
}

/** 번역·원문 중심 모드: 한 언어로 이어 읽고, 문장을 클릭하면 다른 언어를 펼친다. */
export default function ContinuousView({
  docUnitId,
  main,
  alt,
  isAltOpen,
  onToggleAlt,
}: ContinuousViewProps) {
  const altId = `read-alt-${docUnitId}`;
  const altName = alt.lang === "en" ? "원문" : "번역";
  const mainName = main.lang === "en" ? "원문" : "번역";
  const toggleLabel = `${altName} ${isAltOpen ? "접기" : "보기"}`;

  const handleMainClick = () => {
    // 드래그로 텍스트를 선택한 직후의 click은 펼치기로 보지 않는다
    if (window.getSelection()?.toString().trim()) return;
    onToggleAlt();
  };

  return (
    <>
      <div className={styles.continuousRow}>
        <SentenceText
          side={main}
          className={styles.continuousText}
          onClick={handleMainClick}
        />
        <button
          type="button"
          className={styles.altToggle}
          onClick={onToggleAlt}
          aria-expanded={isAltOpen}
          aria-controls={isAltOpen ? altId : undefined}
          aria-label={toggleLabel}
          title={toggleLabel}>
          {alt.lang === "en" ? "EN" : "KO"}
        </button>
      </div>
      {isAltOpen && (
        <div id={altId} className={styles.altPanel}>
          <SentenceText side={alt} className={styles.altText} />
          <button
            type="button"
            className={styles.altHighlightBtn}
            onClick={main.onToggleHighlight}>
            {`${mainName} 형광펜 ${main.highlightBackground ? "지우기" : "칠하기"}`}
          </button>
        </div>
      )}
    </>
  );
}
