import { createContext, useContext, useEffect } from "react";

// Permite que una pantalla cambie el título de la ruta (ej: "Revisión de stock").
export const PageTitleContext = createContext<(title: string | null) => void>(() => {});

export const usePageTitle = (title: string | null) => {
    const setTitle = useContext(PageTitleContext);

    useEffect(() => {
        setTitle(title);
        return () => setTitle(null);
    }, [title, setTitle]);
};
