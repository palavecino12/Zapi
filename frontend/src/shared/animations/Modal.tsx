import type { ReactNode } from "react";
import { createPortal } from "react-dom";
import { AnimatePresence, motion } from "framer-motion";
import { QUICK, SOFT } from "./transitions";

type Props = {
    open: boolean;
    children: ReactNode;
    onExited?: () => void; // se llama cuando terminó la animación de salida
};

export function Modal({ open, children, onExited }: Props) {
    const modalRoot = document.getElementById("modal");
    if (!modalRoot) return null;

    return createPortal(
        <AnimatePresence onExitComplete={onExited}>
            {open && (
                // Fondo: solo fundido
                <motion.div
                    className="fixed inset-0 z-50 flex h-dvh items-center justify-center bg-black/50 px-4 backdrop-blur-sm"
                    initial={{ opacity: 0 }}
                    animate={{ opacity: 1 }}
                    exit={{ opacity: 0, pointerEvents: "none" }}
                    transition={QUICK}
                >
                    {/* Tarjeta: fundido + leve zoom */}
                    <motion.div
                        className="w-full max-w-sm"
                        initial={{ opacity: 0, scale: 0.95, y: 8 }}
                        animate={{ opacity: 1, scale: 1, y: 0 }}
                        exit={{ opacity: 0, scale: 0.95, y: 8 }}
                        transition={SOFT}
                    >
                        {children}
                    </motion.div>
                </motion.div>
            )}
        </AnimatePresence>,
        modalRoot
    );
}