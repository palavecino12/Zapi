import { useCallback, useEffect, useState } from "react";
import {
    getCategories,
    getRevenue,
    getSaleStatus,
    getStockOverview,
    getSummary,
    getTopProducts,
} from "../services/statisticsService";
import type {
    CategoryData,
    Period,
    RevenueResponse,
    SaleStatus,
    StockData,
    SummaryData,
    TopProduct,
} from "../types/statisticsTypes";

export interface StatisticsData {
    summary: SummaryData;
    revenue: RevenueResponse;
    topProducts: TopProduct[];
    saleStatus: SaleStatus[];
    categories: CategoryData[];
    stock: StockData[];
}

const EMPTY_STATISTICS = (period: Period): StatisticsData => ({
    summary: { period, totalRevenue: 0, totalSales: 0, averageTicket: 0, totalUnitsSold: 0 },
    revenue: { period, data: [] },
    topProducts: [],
    saleStatus: [],
    categories: [],
    stock: [],
});

// Carga todos los datos del tablero de estadísticas para el período elegido.
// Las peticiones se hacen en paralelo (Promise.all) y, si el período cambia antes de que terminen,
// se cancelan con AbortController para no mostrar datos de un período anterior.
export const useStatistics = (period: Period) => {
    const [data, setData] = useState<StatisticsData>(() => EMPTY_STATISTICS(period));
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState<string | null>(null);
    const [refresh, setRefresh] = useState(false);

    const refreshStatistics = useCallback(() => {
        setRefresh(prev => !prev);
    }, []);

    useEffect(() => {
        const controller = new AbortController();

        const fetchStatistics = async () => {
            setLoading(true);
            setError(null);

            try {
                const [summary, revenue, topProducts, saleStatus, categories, stock] = await Promise.all([
                    getSummary(period, controller.signal),
                    getRevenue(period, controller.signal),
                    getTopProducts(period, controller.signal),
                    getSaleStatus(period, controller.signal),
                    getCategories(period, controller.signal),
                    getStockOverview(controller.signal),
                ]);

                setData({ summary, revenue, topProducts, saleStatus, categories, stock });

            } catch (error) {
                if (controller.signal.aborted) return;

                const message = error instanceof Error
                    ? error.message
                    : "Error al obtener las estadísticas";

                setError(message);
                setData(EMPTY_STATISTICS(period));

            } finally {
                if (!controller.signal.aborted) {
                    setLoading(false);
                }
            }
        };

        fetchStatistics();

        return () => controller.abort();
    }, [period, refresh]);

    return { data, loading, error, refreshStatistics };
};
