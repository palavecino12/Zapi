import { AnimatePresence, motion } from "framer-motion";
import { SOFT } from "./transitions";

// Cuando cambia el texto, el anterior sale hacia arriba y el nuevo entra desde abajo.
export function SlideText({ text, className = "" }: { text: string; className?: string }) {
    return (
        <span className={`relative inline-flex overflow-hidden align-bottom ${className}`}>
            <AnimatePresence mode="popLayout" initial={false}>
                <motion.span
                    key={text}
                    className="inline-block whitespace-nowrap"
                    initial={{ y: "100%", opacity: 0 }}
                    animate={{ y: 0, opacity: 1 }}
                    exit={{ y: "-100%", opacity: 0 }}
                    transition={SOFT}
                >
                    {text}
                </motion.span>
            </AnimatePresence>
        </span>
    );
}
