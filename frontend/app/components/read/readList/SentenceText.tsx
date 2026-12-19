import type { MouseEvent, ReactNode } from "react";
import styles from "./readList.module.css";

export type SentenceLang = "en" | "ko";

/** 한 문장의 한쪽 언어를 그리는 데 필요한 값 */
export interface SentenceSide {
  lang: SentenceLang;
  content: ReactNode;
  /** 형광펜 배경색. 칠하지 않았으면 undefined */
  highlightBackground?: string;
  onToggleHighlight: () => void;
  onContextMenu: (e: MouseEvent) => void;
}

interface SentenceTextProps {
  side: SentenceSide;
  className: string;
  onClick?: () => void;
}

export default function SentenceText({
  side,
  className,
  onClick,
}: SentenceTextProps) {
  return (
    <p
      lang={side.lang}
      className={[
        className,
        onClick ? styles.interactiveSentence : "",
        side.highlightBackground ? styles.highlightedSentence : "",
      ]
        .filter(Boolean)
        .join(" ")}
      onClick={onClick}
      onContextMenu={side.onContextMenu}
      style={
        side.highlightBackground
          ? { backgroundColor: side.highlightBackground }
          : undefined
      }>
      {side.content}
    </p>
  );
}
