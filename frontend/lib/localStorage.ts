export function getJSON<T>(key: string, fallback: T): T {
  if (typeof window === "undefined") return fallback;
  try {
    const raw = window.localStorage.getItem(key);
    if (!raw) return fallback;
    return JSON.parse(raw) as T;
  } catch {
    return fallback;
  }
}

export function setJSON<T>(key: string, value: T): void {
  if (typeof window === "undefined") return;
  try {
    window.localStorage.setItem(key, JSON.stringify(value));
  } catch {
    // ignore storage failures in private mode / quota limits
  }
}

export function getNumber(key: string, fallback: number): number {
  if (typeof window === "undefined") return fallback;
  try {
    const raw = window.localStorage.getItem(key);
    if (!raw) return fallback;
    const parsed = Number(raw);
    return Number.isFinite(parsed) ? parsed : fallback;
  } catch {
    return fallback;
  }
}

export function setNumber(key: string, value: number): void {
  if (typeof window === "undefined") return;
  try {
    window.localStorage.setItem(key, String(value));
  } catch {
    // ignore storage failures in private mode / quota limits
  }
}

export interface ReadingProgress {
  pageIndex: number;
  scrollTop: number;
  updatedAt: number;
  /** 본문 스크롤 기준 읽기 진행률 0~1 (maxScroll 대비 scrollTop) */
  scrollFraction?: number;
  /** 번역 문장 블록 인덱스(0-based), 뷰포트 상단에 가장 가까운 문장 */
  lastDataIndex?: number;
}

export function getReadingProgress(
  pdfName: string,
  documentId?: string | null
): ReadingProgress | null {
  if (documentId && String(documentId).trim() !== "") {
    const byDoc = getJSON<ReadingProgress | null>(
      `readingProgress-doc:${documentId}`,
      null
    );
    if (byDoc) return byDoc;
  }
  return getJSON<ReadingProgress | null>(`readingProgress-${pdfName}`, null);
}

export function setReadingProgress(
  pdfName: string,
  progress: ReadingProgress,
  documentId?: string | null
): void {
  if (documentId && String(documentId).trim() !== "") {
    setJSON(`readingProgress-doc:${documentId}`, progress);
  }
  setJSON(`readingProgress-${pdfName}`, progress);
}

/**
 * 문서 표시 이름 캐시 (documentId 기준).
 * 읽기 화면은 sessionStorage의 fileName을 진행률 저장 키로도 쓰므로, 사용자가 바꾼 표시 이름은 별도 키에 둔다.
 * 서버(documents.title)가 원본이며, 이 값은 새로고침 시 바로 보여 주기 위한 캐시다.
 */
export function getDocumentTitle(documentId?: string | null): string | null {
  if (!documentId || String(documentId).trim() === "") return null;
  if (typeof window === "undefined") return null;
  try {
    const v = window.localStorage.getItem(`documentTitle:${documentId}`);
    return v && v.trim() !== "" ? v : null;
  } catch {
    return null;
  }
}

export function setDocumentTitle(
  documentId: string | number | null | undefined,
  title: string
): void {
  if (documentId == null || String(documentId).trim() === "") return;
  if (typeof window === "undefined") return;
  try {
    window.localStorage.setItem(`documentTitle:${documentId}`, title);
  } catch {
    // ignore storage failures
  }
}
