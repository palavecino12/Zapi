import { useState } from "react";
import { useLocation, useOutlet } from "react-router-dom";
import { AnimatePresence, motion, type Variants } from "framer-motion";

import Navbar from "../components/Navbar";
import { SlideText } from "../animations/SlideText";
import { QUICK, SOFT } from "../animations/transitions";
import { useIsDesktop } from "../hooks/useIsDesktop";
import { PageTitleContext } from "./pageTitle";

// En el mismo orden que el navbar: define hacia qué lado se desliza en mobile.
const PAGES = [
    { path: "/admin/statistics", title: "Estadísticas" },
    { path: "/admin/products", title: "Productos" },
    { path: "/admin/stock", title: "Stock" },
    { path: "/admin/sales-history", title: "Historial de Ventas" },
];

type Motion = { isDesktop: boolean; direction: number };

const pageVariants: Variants = {
    enter: ({ isDesktop, direction }: Motion) =>
        isDesktop ? { opacity: 0, y: 10 } : { x: `${direction * 100}%` },
    center: ({ isDesktop }: Motion) => ({
        opacity: 1,
        x: 0,
        y: 0,
        transition: isDesktop ? { ...SOFT, delay: 0.08 } : SOFT,
    }),
    exit: ({ isDesktop, direction }: Motion) =>
        isDesktop
            ? { opacity: 0, transition: QUICK, pointerEvents: "none" }
            : { x: `${direction * -100}%`, transition: SOFT, pointerEvents: "none" },
};

export default function AppLayout() {
    const { pathname } = useLocation();
    const outlet = useOutlet();
    const isDesktop = useIsDesktop();

    const [customTitle, setCustomTitle] = useState<string | null>(null);

    const index = PAGES.findIndex((page) => pathname.startsWith(page.path));

    // Guardamos el índice anterior para saber si vamos hacia la derecha o la izquierda.
    const [nav, setNav] = useState({ index, direction: 1 });
    if (nav.index !== index) {
        setNav({ index, direction: index > nav.index ? 1 : -1 });
    }

    const motionData: Motion = { isDesktop, direction: nav.direction };

    return (
        <PageTitleContext.Provider value={setCustomTitle}>
            <div className="flex h-dvh flex-col overflow-hidden md:bg-gray-50">

                <motion.main
                    className="flex min-h-0 flex-1 flex-col overflow-hidden pb-20 md:pb-6 md:pt-24"
                    initial={{ opacity: 0 }}
                    animate={{ opacity: 1 }}
                    transition={SOFT}
                >
                    {/* Ruta: desktop. Queda fija, solo cambia la última parte. */}
                    <div className="mx-auto hidden w-full max-w-7xl shrink-0 px-6 pt-5 pb-4 md:block">
                        <h1 className="flex gap-1.5 text-xl font-semibold text-gray-400">
                            <span>Panel Administrador /</span>
                            <SlideText text={customTitle ?? PAGES[index]?.title ?? ""} className="text-gray-800" />
                        </h1>
                    </div>

                    <div className="relative min-h-0 flex-1 overflow-hidden">
                        <AnimatePresence initial={false} custom={motionData}>
                            <motion.div
                                key={pathname}
                                className="absolute inset-0 overflow-y-auto"
                                custom={motionData}
                                variants={pageVariants}
                                initial="enter"
                                animate="center"
                                exit="exit"
                            >
                                {outlet}
                            </motion.div>
                        </AnimatePresence>
                    </div>
                </motion.main>

                <Navbar />

            </div>
        </PageTitleContext.Provider>
    );
}
