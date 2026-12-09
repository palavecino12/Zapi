
import { useEffect, useRef, useState } from "react";
import { useNavigate } from "react-router-dom";
import { LogOut } from "lucide-react";
import { useAuth } from "../../features/auth/hooks/useAuth";

type Props = {
    desktop?: boolean;
};

export default function AdminUserMenu({ desktop = false }: Props) {
    const [menuOpen, setMenuOpen] = useState(false);
    const menuRef = useRef<HTMLDivElement>(null);

    const { user, logout } = useAuth();
    const navigate = useNavigate();

    const initial = user?.username?.charAt(0).toUpperCase() ?? "U";

    useEffect(() => {
        const handleClickOutside = (event: MouseEvent) => {
            if (
                menuRef.current &&
                !menuRef.current.contains(event.target as Node)
            ) {
                setMenuOpen(false);
            }
        };

        document.addEventListener("mousedown", handleClickOutside);

        return () => {
            document.removeEventListener("mousedown", handleClickOutside);
        };
    }, []);

    const handleLogout = () => {
        logout();
        navigate("/admin/login", { replace: true });
    };

    return (
        <div ref={menuRef} className="relative flex shrink-0 justify-end">
            <button
                type="button"
                onClick={() => setMenuOpen(!menuOpen)}
                className={`
                    flex items-center justify-center rounded-full
                    bg-violet-100 font-bold text-violet-700
                    transition hover:bg-violet-200
                    ${desktop
                        ? "h-12 w-12 border border-violet-200 bg-white text-xl shadow-lg hover:bg-violet-50"
                        : "h-10 w-10 text-xl"
                    }
                `}
                aria-label="Opciones de usuario"
                aria-expanded={menuOpen}
            >
                {initial}
            </button>

            {menuOpen && (
                <div className="absolute right-0 top-14 z-[70] w-56 overflow-hidden rounded-xl border border-violet-100 bg-white shadow-lg">
                    <div className="border-b border-gray-200 px-5 py-4">
                        <p className="text-base font-semibold text-gray-800">
                            {user?.username}
                        </p>
                        <p className="mt-1 text-sm text-gray-500">
                            Administrador
                        </p>
                    </div>

                    <button
                        type="button"
                        onClick={handleLogout}
                        className="flex w-full items-center gap-2 px-5 py-4 text-base font-medium text-red-600 transition hover:bg-red-50"
                    >
                        <LogOut size={20} />
                        Cerrar sesión
                    </button>
                </div>
            )}
        </div>
    );
}
