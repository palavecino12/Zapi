import { useEffect, useState } from "react";
import { AnimatePresence, motion } from "framer-motion";
import { SOFT } from "./transitions";

// Último texto mostrado por cada "id": permite animar entre pantallas distintas.
const lastTexts = new Map<string, string>();

type Props = {
    text: string;
    id?: string;
    className?: string;
};

// Cuando cambia el texto, el anterior sale hacia arriba y el nuevo entra desde abajo.
export function SlideText({ text, id, className = "" }: Props) {
    const [shown, setShown] = useState(() => (id && lastTexts.get(id)) || text);

    useEffect(() => {
        if (id) lastTexts.set(id, text);
        const frame = requestAnimationFrame(() => setShown(text));
        return () => cancelAnimationFrame(frame);
    }, [id, text]);

    return (
        <span className={`relative inline-flex overflow-hidden align-bottom ${className}`}>
            <AnimatePresence mode="popLayout" initial={false}>
                <motion.span
                    key={shown}
                    className="inline-block whitespace-nowrap"
                    initial={{ y: "100%", opacity: 0 }}
                    animate={{ y: 0, opacity: 1 }}
                    exit={{ y: "-100%", opacity: 0 }}
                    transition={SOFT}
                >
                    {shown}
                </motion.span>
            </AnimatePresence>
        </span>
    );
}
