"use client";

import type { ReadMode } from "@/app/hooks/useReadMode";
import styles from "../readHeader.module.css";

interface ReadModeToggleProps {
  readMode: ReadMode;
  onReadModeChange: (mode: ReadMode) => void;
}

const MODE_OPTIONS: { mode: ReadMode; text: string; description: string }[] = [
  {
    mode: "pair",
    text: "문장 쌍",
    description: "문장 쌍: 원문과 번역을 문장마다 함께 보기",
  },
  {
    mode: "translation",
    text: "번역",
    description: "번역 중심: 한국어 번역만 이어서 읽기",
  },
  {
    mode: "source",
    text: "원문",
    description: "원문 중심: 영어 원문만 이어서 읽기",
  },
];

export default function ReadModeToggle({
  readMode,
  onReadModeChange,
}: ReadModeToggleProps) {
  return (
    <div className={styles.readModeToggle} role="group" aria-label="읽기 모드">
      {MODE_OPTIONS.map(({ mode, text, description }) => {
        const isActive = readMode === mode;
        return (
          <button
            key={mode}
            type="button"
            className={`${styles.readModeButton} ${
              isActive ? styles.readModeButtonActive : ""
            }`}
            aria-pressed={isActive}
            title={description}
            onClick={() => onReadModeChange(mode)}>
            {text}
          </button>
        );
      })}
    </div>
  );
}
