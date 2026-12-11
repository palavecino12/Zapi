import { useEffect, useState } from "react";
import { getSalesHistory } from "../services/saleServices";
import type { SaleHistoryDay } from "../types/salesType";

type State = {
    date: string;
    day: SaleHistoryDay | null;
    error: string | null;
};

export const useGetSalesHistory = (date: string) => {
    const [state, setState] = useState<State | null>(null);

    useEffect(() => {
        const controller = new AbortController();

        getSalesHistory(date, controller.signal)
            .then((day) => setState({ date, day, error: null }))
            .catch((err) => {
                if (controller.signal.aborted) return;

                const message = err instanceof Error
                    ? err.message
                    : "Error al obtener el historial de ventas";

                setState({ date, day: null, error: message });
            });

        return () => controller.abort();
    }, [date]);

    // Si el resultado guardado es de otra fecha, todavía estamos cargando.
    const current = state?.date === date ? state : null;

    return {
        day: current?.day ?? null,
        error: current?.error ?? null,
        loading: current === null,
    };
};