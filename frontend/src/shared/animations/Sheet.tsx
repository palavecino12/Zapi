import { useState, type ReactNode } from "react";
import { AnimatePresence, motion } from "framer-motion";

import { useIsDesktop } from "../hooks/useIsDesktop";
import { SOFT } from "./transitions";

type Props = {
    // Recibe "close": anima la salida y después llama a onClosed.
    children: (close: () => void) => ReactNode;
    onClosed: () => void;
    className?: string;
};

// Pantalla que aparece por encima: se acerca en desktop y sube desde abajo en mobile.
export function Sheet({ children, onClosed, className = "" }: Props) {
    const isDesktop = useIsDesktop();
    const [open, setOpen] = useState(true);
    const hidden = isDesktop ? { opacity: 0, y: 16, scale: 0.97 } : { opacity: 1, y: "100%" };

    return (
        <div className="h-dvh overflow-hidden md:bg-gray-50">
            <AnimatePresence onExitComplete={onClosed}>
                {open && (
                    <motion.div
                        className={`h-full ${className}`}
                        initial={hidden}
                        animate={{ opacity: 1, y: 0, scale: 1 }}
                        exit={hidden}
                        transition={SOFT}
                    >
                        {children(() => setOpen(false))}
                    </motion.div>
                )}
            </AnimatePresence>
        </div>
    );
}
