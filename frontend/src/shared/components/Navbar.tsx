
import { NavLink } from "react-router-dom";
import {
    ChartNoAxesCombined,
    Package,
    Boxes,
    Receipt,
    type LucideIcon,
} from "lucide-react";
import { motion } from "framer-motion";
import AdminUserMenu from "./AdminUserMenu";

type Tab = "Estadisticas" | "Productos" | "Stocks" | "Historial";

const TABS: {
    key: Tab;
    label: string;
    icon: LucideIcon;
    path: string;
}[] = [
    {
        key: "Estadisticas",
        label: "Estadísticas",
        icon: ChartNoAxesCombined,
        path: "/admin/statistics",
    },
    {
        key: "Productos",
        label: "Productos",
        icon: Package,
        path: "/admin/products",
    },
    {
        key: "Stocks",
        label: "Stocks",
        icon: Boxes,
        path: "/admin/stock",
    },
    {
        key: "Historial",
        label: "Historial",
        icon: Receipt,
        path: "/admin/sales-history",
    },
];

export default function Navbar() {
    return (
        <div className="
            md:fixed md:top-5 md:left-1/2
            md:z-50 md:w-[calc(100%-80px)]
            md:max-w-[1600px] md:-translate-x-1/2
        ">

            <nav className="
                fixed bottom-0 left-0 z-50 flex w-full
                items-center justify-around border-t border-gray-200
                bg-white px-2 pb-[env(safe-area-inset-bottom)]

                md:static md:grid md:w-full
                md:grid-cols-[1fr_auto_1fr]
                md:items-center md:gap-4
                md:rounded-2xl md:border md:border-gray-200
                md:px-8 md:py-3 md:pb-3 md:shadow-lg
            ">

                {/* Logo y título */}
                <div className="
                    hidden md:flex md:items-center
                    md:gap-2 md:justify-self-start
                ">
                    <img
                        src="/logo.png"
                        alt="Logo Zapi"
                        className="h-12 w-12 object-contain"
                    />

                    <span className="whitespace-nowrap text-lg font-bold text-gray-800">
                        Panel Administrador
                    </span>
                </div>

                {/* Navegación centrada */}
                <div className="
                    flex w-full items-center justify-around
                    md:w-auto md:justify-center md:gap-3
                    md:justify-self-center
                ">
                    {TABS.map((tab) => (
                        <NavLink
                            key={tab.key}
                            to={tab.path}
                            className={({ isActive }) => `
                                relative z-0 flex flex-1 flex-col
                                items-center justify-center gap-1
                                rounded-xl py-2.5 mx-1 my-1
                                transition-all duration-200

                                md:flex-none md:flex-row md:gap-2
                                md:px-5 md:py-3

                                ${isActive
                                    ? "text-white"
                                    : "bg-transparent text-gray-400 hover:bg-gray-100"
                                }
                            `}
                        >
                            {({ isActive }) => (
                                <>
                                    {isActive && (
                                        <motion.div
                                            layoutId="navbar-indicator"
                                            className="absolute inset-0 -z-10 rounded-xl bg-violet-600"
                                            transition={{
                                                type: "spring",
                                                stiffness: 400,
                                                damping: 30,
                                            }}
                                        />
                                    )}

                                    <tab.icon size={22} strokeWidth={1.8} />

                                    <span className="text-xs font-semibold md:text-sm">
                                        {tab.label}
                                    </span>
                                </>
                            )}
                        </NavLink>
                    ))}
                </div>

                {/* Usuario */}
                <div className="
                    hidden md:block md:justify-self-end
                ">
                    <AdminUserMenu desktop />
                </div>

            </nav>
        </div>
    );
}
