"use client";

import { useCallback, useSyncExternalStore } from "react";
import { getJSON, setJSON } from "@/lib/localStorage";

/**
 * 읽기 모드 (저장된 선택이 없으면 문장 쌍으로 시작)
 * - translation: 번역 중심 (한국어 번역만 이어서 표시)
 * - source: 원문 중심 (영어 원문만 이어서 표시)
 * - pair: 문장 쌍 (원문·번역을 문장마다 함께 표시)
 */
export const READ_MODES = ["translation", "source", "pair"] as const;
export type ReadMode = (typeof READ_MODES)[number];

export const DEFAULT_READ_MODE: ReadMode = "pair";

/** 문서별이 아니라 사용자 취향이므로 모든 문서가 공유하는 키를 쓴다. */
const STORAGE_KEY = "scholardot-read:mode";

function isReadMode(value: unknown): value is ReadMode {
  return READ_MODES.some((mode) => mode === value);
}

/** 저장이 막힌 환경(시크릿 모드, 용량 초과)에서도 전환은 되도록 메모리 값을 우선한다. */
let currentMode: ReadMode | null = null;
const listeners = new Set<() => void>();

function getSnapshot(): ReadMode {
  if (currentMode === null) {
    const stored = getJSON<unknown>(STORAGE_KEY, null);
    currentMode = isReadMode(stored) ? stored : DEFAULT_READ_MODE;
  }
  return currentMode;
}

/** 서버 렌더링과 hydration 중에는 기본 모드를 써서 마크업 불일치를 막는다. */
function getServerSnapshot(): ReadMode {
  return DEFAULT_READ_MODE;
}

function subscribe(listener: () => void): () => void {
  listeners.add(listener);
  return () => {
    listeners.delete(listener);
  };
}

export function useReadMode(): [ReadMode, (next: ReadMode) => void] {
  const mode = useSyncExternalStore(subscribe, getSnapshot, getServerSnapshot);

  const setMode = useCallback((next: ReadMode) => {
    currentMode = next;
    setJSON(STORAGE_KEY, next);
    listeners.forEach((listener) => listener());
  }, []);

  return [mode, setMode];
}
