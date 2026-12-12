import { useEffect } from "react";
import { useSearchParams } from "react-router-dom";

// Componentes
import AdminHeader from "../../../shared/components/AdminHeader";
import { ErrorModal } from "../../../shared/components/feedback/ErrorModal";
import { SalesHistoryTable } from "../components/SalesHistoryTable";

// Hooks y utils
import { useGetSalesHistory } from "../hooks/useGetSalesHistory";
import { getTodayKey, isValidDateKey } from "../utils/salesHistoryFormatters";

const STORAGE_KEY = "zapi_sales_history_date";

// sessionStorage puede fallar (modo privado, bloqueado): nunca rompemos la pantalla por eso.
const readSavedDate = () => {
    try {
        return sessionStorage.getItem(STORAGE_KEY);
    } catch {
        return null;
    }
};

const saveDate = (date: string | null) => {
    try {
        if (date) sessionStorage.setItem(STORAGE_KEY, date);
        else sessionStorage.removeItem(STORAGE_KEY);
    } catch {
        // Sin storage, la fecha solo vive en la URL.
    }
};

// Fecha con formato válido, que exista y que no sea futura.
const isUsable = (value: string | null, today: string): value is string =>
    !!value && isValidDateKey(value) && value <= today;

export function SalesHistory() {
    const [searchParams, setSearchParams] = useSearchParams();

    const today = getTodayKey();
    const dateParam = searchParams.get("date");

    // Prioridad: fecha de la URL -> última fecha guardada (si la URL no trae ninguna) -> hoy.
    const savedDate = readSavedDate();
    const date = isUsable(dateParam, today)
        ? dateParam
        : !dateParam && isUsable(savedDate, today)
            ? savedDate
            : today;

    // Si restauramos una fecha guardada, la reflejamos en la URL (para recargar o copiar el link).
    useEffect(() => {
        if (!dateParam && date !== today) {
            setSearchParams({ date }, { replace: true });
        }
    }, [dateParam, date, today, setSearchParams]);

    const { day, loading, error } = useGetSalesHistory(date);

    const handleDateChange = (next: string) => {
        const isToday = next === getTodayKey();

        // Guardar ANTES de tocar la URL; si no, "Hoy" restauraría la fecha vieja.
        saveDate(isToday ? null : next);
        setSearchParams(isToday ? {} : { date: next }, { replace: true });
    };

    return (
        <>
            <ErrorModal
                error={error ? "No pudimos cargar el historial de ventas." : null}
            />

            {/* Contenedor principal */}
            <div className="relative flex h-full min-h-0 flex-col overflow-hidden bg-white md:bg-gray-50">

                {/* Encabezado */}
                <div className="shrink-0">
                    <AdminHeader title="Historial de Ventas" />
                </div>

                {/* Ruta: desktop */}
                <div className="mx-auto hidden w-full max-w-7xl shrink-0 px-6 pt-5 pb-4 md:block">
                    <h1 className="text-xl font-semibold text-gray-400">
                        Panel Administrador / <span className="text-gray-800">Historial de Ventas</span>
                    </h1>
                </div>

                {/* Tabla de ventas */}
                <main className="mx-auto min-h-0 w-full max-w-7xl flex-1 md:px-6 md:pb-6">
                    <SalesHistoryTable
                        date={date}
                        onDateChange={handleDateChange}
                        day={day}
                        loading={loading}
                        hasError={!!error}
                    />
                </main>

            </div>
        </>
    );
}