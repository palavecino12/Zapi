import { useContext, type ReactNode } from "react";
import { motion } from "framer-motion";

import { useIsDesktop } from "../hooks/useIsDesktop";
import { NavDirectionContext } from "./navMotion";
import { SOFT } from "./transitions";

type Props = {
    children: ReactNode;
    className?: string;
    // Para zonas que en mobile tienen botones flotantes: ahí no conviene moverlas.
    desktopOnly?: boolean;
};

// El contenido entra con un fundido y un desplazamiento corto.
export function Reveal({ children, className, desktopOnly = false }: Props) {
    const isDesktop = useIsDesktop();
    const direction = useContext(NavDirectionContext);
    const skip = desktopOnly && !isDesktop;

    return (
        <motion.div
            className={className}
            initial={skip ? false : { opacity: 0, x: isDesktop ? 12 : direction * 24 }}
            animate={{ opacity: 1, x: 0 }}
            transition={SOFT}
        >
            {children}
        </motion.div>
    );
}
