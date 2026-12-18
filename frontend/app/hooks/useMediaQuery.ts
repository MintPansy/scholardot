"use client";

import { useCallback, useSyncExternalStore } from "react";

/** 태블릿 이하 폭. readList.module.css·readHeader.module.css의 미디어 쿼리와 같은 값이어야 한다. */
export const TABLET_QUERY = "(max-width: 1024px)";

/** 서버 렌더링과 hydration 중에는 false(넓은 화면)로 본다. */
export function useMediaQuery(query: string): boolean {
  const subscribe = useCallback(
    (listener: () => void) => {
      const mediaQueryList = window.matchMedia(query);
      mediaQueryList.addEventListener("change", listener);
      return () => mediaQueryList.removeEventListener("change", listener);
    },
    [query]
  );

  return useSyncExternalStore(
    subscribe,
    () => window.matchMedia(query).matches,
    () => false
  );
}
