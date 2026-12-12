import { useState } from "react";
import { useLocation, useOutlet } from "react-router-dom";
import { motion } from "framer-motion";

import Header from "../components/Header";
import { SOFT } from "../animations/transitions";

// depth: el carrito es la base; "lista" y "escanear" están un paso más adentro.
const SCREENS: Record<string, { depth: number; title: string | null }> = {
    "/cart": { depth: 0, title: "Mi Carrito" },
    "/list": { depth: 1, title: "Productos" },
    "/scan": { depth: 1, title: null }, // sin encabezado: la cámara va arriba
};

export default function ClientLayout() {
    const { pathname } = useLocation();
    const outlet = useOutlet();

    const screen = SCREENS[pathname] ?? SCREENS["/cart"];

    // direction: 1 al avanzar, -1 al volver, 0 en la primera pantalla (sin animación).
    const [nav, setNav] = useState({ pathname, depth: screen.depth, direction: 0 });
    if (nav.pathname !== pathname) {
        setNav({ pathname, depth: screen.depth, direction: screen.depth >= nav.depth ? 1 : -1 });
    }

    // Mientras el encabezado se oculta, conserva el último título.
    const [title, setTitle] = useState(screen.title ?? "");
    if (screen.title && screen.title !== title) {
        setTitle(screen.title);
    }

    return (
        <div className="flex h-dvh flex-col overflow-hidden">

            {/* El encabezado queda fijo: solo cambia el título, o se pliega en el escáner. */}
            <motion.div
                className="shrink-0 overflow-hidden"
                initial={false}
                animate={{ height: screen.title ? "auto" : 0 }}
                transition={SOFT}
            >
                <Header title={title} />
            </motion.div>

            {/* La pantalla nueva entra con un desplazamiento corto y un fundido. */}
            <motion.div
                key={pathname}
                className="min-h-0 flex-1"
                initial={nav.direction === 0 ? false : { opacity: 0, x: nav.direction * 32 }}
                animate={{ opacity: 1, x: 0 }}
                transition={SOFT}
            >
                {outlet}
            </motion.div>

        </div>
    );
}
