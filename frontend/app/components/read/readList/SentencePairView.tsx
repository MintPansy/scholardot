import SentenceText, { type SentenceSide } from "./SentenceText";
import styles from "./readList.module.css";

interface SentencePairViewProps {
  source: SentenceSide;
  translation: SentenceSide;
}

/** 문장 쌍 모드: 원문과 번역을 함께 표시하고, 클릭하면 형광펜을 칠한다. */
export default function SentencePairView({
  source,
  translation,
}: SentencePairViewProps) {
  return (
    <>
      <SentenceText
        side={source}
        className={styles.sourceText}
        onClick={source.onToggleHighlight}
      />
      <SentenceText
        side={translation}
        className={styles.translatedText}
        onClick={translation.onToggleHighlight}
      />
    </>
  );
}
