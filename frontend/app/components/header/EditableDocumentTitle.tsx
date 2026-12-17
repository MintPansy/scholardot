"use client";

import { useEffect, useRef, useState } from "react";
import styles from "./readHeader.module.css";
import { DOCUMENT_TITLE_MAX_LENGTH } from "@/app/services/document";

interface EditableDocumentTitleProps {
  title: string;
  /**
   * 새 이름 저장. 실패하면 reject 해야 하며, 그 경우 편집 상태가 유지된다.
   * 빈 문자열은 "원래 PDF 파일명으로 되돌리기"를 뜻한다.
   * 없으면 편집할 수 없는 일반 제목으로 표시한다(체험 모드 등).
   */
  onRename?: (nextTitle: string) => Promise<void>;
}

/**
 * 읽기 화면 상단 문서 제목. 더블클릭(키보드는 Enter/F2)으로 이름을 바꾼다.
 * Enter·포커스 이탈 시 저장, Esc는 취소.
 */
export default function EditableDocumentTitle({
  title,
  onRename,
}: EditableDocumentTitleProps) {
  const [editing, setEditing] = useState(false);
  const [draft, setDraft] = useState(title);
  const [saving, setSaving] = useState(false);
  const inputRef = useRef<HTMLInputElement>(null);
  const displayRef = useRef<HTMLButtonElement>(null);
  /** Enter로 저장한 직후 blur가 한 번 더 저장하지 않도록 막는다 */
  const settledRef = useRef(false);

  useEffect(() => {
    if (editing) {
      inputRef.current?.focus();
      inputRef.current?.select();
    }
  }, [editing]);

  if (!onRename) {
    return title ? <p className={styles.readHeaderFileName}>{title}</p> : null;
  }

  const startEdit = () => {
    settledRef.current = false;
    setDraft(title);
    setEditing(true);
  };

  const finish = () => {
    setEditing(false);
    // 편집이 끝나면 키보드 사용자가 제목 위치를 잃지 않도록 포커스를 되돌린다
    requestAnimationFrame(() => displayRef.current?.focus());
  };

  const cancel = () => {
    settledRef.current = true;
    finish();
  };

  const commit = async () => {
    if (settledRef.current || saving) return;
    const next = draft.replace(/\s+/g, " ").trim();
    if (next === title) {
      cancel();
      return;
    }
    settledRef.current = true;
    setSaving(true);
    try {
      await onRename(next);
      finish();
    } catch {
      // 실패 시 입력값을 유지한 채 다시 편집할 수 있게 둔다 (오류 안내는 onRename 쪽에서)
      settledRef.current = false;
      requestAnimationFrame(() => inputRef.current?.focus());
    } finally {
      setSaving(false);
    }
  };

  if (editing) {
    return (
      <input
        ref={inputRef}
        className={styles.readHeaderFileNameInput}
        value={draft}
        maxLength={DOCUMENT_TITLE_MAX_LENGTH}
        disabled={saving}
        placeholder="비우면 원래 파일명으로 돌아가요"
        aria-label="문서 이름. Enter로 저장, Esc로 취소. 비우면 원래 파일명으로 돌아갑니다."
        onChange={(e) => setDraft(e.target.value)}
        onBlur={() => void commit()}
        onKeyDown={(e) => {
          if (e.nativeEvent.isComposing) return; // 한글 조합 중 Enter 무시
          if (e.key === "Enter") {
            e.preventDefault();
            void commit();
          } else if (e.key === "Escape") {
            e.preventDefault();
            cancel();
          }
        }}
      />
    );
  }

  return (
    <button
      ref={displayRef}
      type="button"
      className={`${styles.readHeaderFileName} ${styles.readHeaderFileNameEditable}`}
      title={`${title}\n더블클릭해서 이름 바꾸기`}
      aria-label={`문서 이름: ${title}. Enter 키나 더블클릭으로 이름을 바꿀 수 있습니다.`}
      onDoubleClick={startEdit}
      onKeyDown={(e) => {
        if (e.key === "Enter" || e.key === "F2") {
          e.preventDefault();
          startEdit();
        }
      }}>
      {title}
    </button>
  );
}
