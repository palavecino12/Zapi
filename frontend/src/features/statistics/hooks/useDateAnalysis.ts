import { useEffect, useState } from "react";
import { getBestDays, getSalesByDate, getWeekdayAverage } from "../services/statisticsService";
import type { DailySales, DateRangeAnalysis, WeekdayAverage } from "../types/statisticsTypes";

// Mejores días de un mes que sí tuvo ventas (los tres valores existen).
export interface BestDaysFound {
    revenue: DailySales;
    sales: DailySales;
    units: DailySales;
}

const getErrorMessage = (error: unknown) =>
    error instanceof Error ? error.message : "Error al obtener el análisis por fecha";

// Análisis mensual: promedio por día de la semana y mejores días del mes ("YYYY-MM").
export const useMonthAnalysis = (month: string) => {
    const [weekdayAverage, setWeekdayAverage] = useState<WeekdayAverage[]>([]);
    const [bestDays, setBestDays] = useState<BestDaysFound | null>(null);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState<string | null>(null);

    useEffect(() => {
        const [year, monthNumber] = month.split("-").map(Number);
        const controller = new AbortController();

        const fetchMonth = async () => {
            if (!year || !monthNumber) {
                setWeekdayAverage([]);
                setBestDays(null);
                return;
            }

            setLoading(true);
            setError(null);

            try {
                const [average, best] = await Promise.all([
                    getWeekdayAverage(monthNumber, year, controller.signal),
                    getBestDays(monthNumber, year, controller.signal),
                ]);

                setWeekdayAverage(average);
                // Si el mes no tuvo ventas el backend devuelve los tres campos en null.
                setBestDays(best.revenue && best.sales && best.units
                    ? { revenue: best.revenue, sales: best.sales, units: best.units }
                    : null);

            } catch (error) {
                if (controller.signal.aborted) return;
                setError(getErrorMessage(error));
                setWeekdayAverage([]);
                setBestDays(null);

            } finally {
                if (!controller.signal.aborted) {
                    setLoading(false);
                }
            }
        };

        fetchMonth();

        return () => controller.abort();
    }, [month]);

    return { weekdayAverage, bestDays, loading, error };
};

// Análisis por rango: totales entre dos fechas "YYYY-MM-DD" (ambas inclusive).
export const useRangeAnalysis = (from: string, to: string) => {
    const [range, setRange] = useState<DateRangeAnalysis | null>(null);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState<string | null>(null);

    useEffect(() => {
        const controller = new AbortController();

        const fetchRange = async () => {
            // No consultamos con fechas vacías o invertidas.
            if (!from || !to || from > to) {
                setRange(null);
                return;
            }

            setLoading(true);
            setError(null);

            try {
                setRange(await getSalesByDate(from, to, controller.signal));

            } catch (error) {
                if (controller.signal.aborted) return;
                setError(getErrorMessage(error));
                setRange(null);

            } finally {
                if (!controller.signal.aborted) {
                    setLoading(false);
                }
            }
        };

        fetchRange();

        return () => controller.abort();
    }, [from, to]);

    return { range, loading, error };
};
