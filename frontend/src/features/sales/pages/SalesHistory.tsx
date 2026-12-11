import { useSearchParams } from "react-router-dom";

// Componentes
import AdminHeader from "../../../shared/components/AdminHeader";
import { ErrorModal } from "../../../shared/components/feedback/ErrorModal";
import { SalesHistoryTable } from "../components/SalesHistoryTable";

// Hooks y utils
import { useGetSalesHistory } from "../hooks/useGetSalesHistory";
import { getTodayKey, isValidDateKey } from "../utils/salesHistoryFormatters";

export function SalesHistory() {
    const [searchParams, setSearchParams] = useSearchParams();

    const today = getTodayKey();
    const dateParam = searchParams.get("date");

    // Fecha válida y no futura; si no, hoy.
    const date =
        dateParam && isValidDateKey(dateParam) && dateParam <= today
            ? dateParam
            : today;

    const { day, loading, error } = useGetSalesHistory(date);

    const handleDateChange = (next: string) => {
        setSearchParams(
            next === getTodayKey() ? {} : { date: next },
            { replace: true }
        );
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