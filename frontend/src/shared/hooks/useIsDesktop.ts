import { useSyncExternalStore } from "react";

// Mismo corte que el prefijo "md:" de Tailwind.
const QUERY = "(min-width: 768px)";

const subscribe = (onChange: () => void) => {
    const media = window.matchMedia(QUERY);
    media.addEventListener("change", onChange);
    return () => media.removeEventListener("change", onChange);
};

export const useIsDesktop = () =>
    useSyncExternalStore(subscribe, () => window.matchMedia(QUERY).matches);
