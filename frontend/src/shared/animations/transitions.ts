import type { Transition } from "framer-motion";

// Curva y duraciones compartidas: cambiar acá ajusta todas las animaciones.
export const EASE: [number, number, number, number] = [0.22, 1, 0.36, 1];

export const SOFT: Transition = { duration: 0.32, ease: EASE };
export const QUICK: Transition = { duration: 0.18, ease: EASE };
