import { useState } from "react";
import { useLocation, useOutlet } from "react-router-dom";
import { motion } from "framer-motion";

import Navbar from "../components/Navbar";
import AdminHeader from "../components/AdminHeader";
import { SlideText } from "../animations/SlideText";
import { NavDirectionContext } from "../animations/navMotion";
import { SOFT } from "../animations/transitions";
import { PageTitleContext } from "./pageTitle";

// En el mismo orden que el navbar.
const PAGES = [
    { path: "/admin/statistics", title: "Estadísticas", mobileTitle: "Estadísticas" },
    { path: "/admin/products", title: "Productos", mobileTitle: "Mis Productos" },
    { path: "/admin/stock", title: "Stock", mobileTitle: "Stocks" },
    { path: "/admin/sales-history", title: "Historial de Ventas", mobileTitle: "Historial de Ventas" },
];

export default function AppLayout() {
    const { pathname } = useLocation();
    const outlet = useOutlet();

    const [customTitle, setCustomTitle] = useState<string | null>(null);

    const index = PAGES.findIndex((page) => pathname.startsWith(page.path));

    // Guardamos el índice anterior para saber si vamos hacia la derecha o la izquierda.
    const [nav, setNav] = useState({ index, direction: 1 });
    if (nav.index !== index) {
        setNav({ index, direction: index > nav.index ? 1 : -1 });
    }

    return (
        <PageTitleContext.Provider value={setCustomTitle}>
            <div className="flex h-dvh flex-col overflow-hidden md:bg-gray-50">

                <motion.main
                    className="flex min-h-0 flex-1 flex-col overflow-hidden pb-20 md:pb-6 md:pt-24"
                    initial={{ opacity: 0 }}
                    animate={{ opacity: 1 }}
                    transition={SOFT}
                >
                    {/* Encabezado mobile: queda fijo, solo cambia el título. */}
                    <AdminHeader title={customTitle ?? PAGES[index]?.mobileTitle} />

                    {/* Ruta desktop: queda fija, solo cambia la última parte. */}
                    <div className="mx-auto hidden w-full max-w-7xl shrink-0 px-6 pt-5 pb-4 md:block">
                        <h1 className="flex gap-1.5 text-xl font-semibold text-gray-400">
                            <span>Panel Administrador /</span>
                            <SlideText text={customTitle ?? PAGES[index]?.title ?? ""} className="text-gray-800" />
                        </h1>
                    </div>

                    {/* La pantalla se reemplaza al instante; lo que cambia se anima adentro. */}
                    <NavDirectionContext.Provider value={nav.direction}>
                        <div key={pathname} className="min-h-0 flex-1 overflow-y-auto overflow-x-hidden">
                            {outlet}
                        </div>
                    </NavDirectionContext.Provider>
                </motion.main>

                <Navbar />

            </div>
        </PageTitleContext.Provider>
    );
}
