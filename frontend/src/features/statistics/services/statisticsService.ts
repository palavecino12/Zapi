//Servicios de estadísticas encargados de comunicarse con la API del backend (solo ADMIN).
import { authFetch } from "../../../shared/services/authFetch";
import type {
    BestDays,
    CategoryData,
    DateRangeAnalysis,
    Period,
    RevenueResponse,
    SaleStatus,
    StockData,
    SummaryData,
    TopProduct,
    WeekdayAverage,
} from "../types/statisticsTypes";

const apiUrl = import.meta.env.VITE_API_URL;
if (!apiUrl) {
    throw new Error("La variable de entorno VITE_API_URL no está definida");
}

const statisticsUrl = `${apiUrl.replace(/\/$/, "")}/statistics`;

// Hace un GET autenticado a /statistics/<path> con los parámetros de consulta indicados.
const getStatistics = async <T>(
    path: string,
    params: Record<string, string | number> = {},
    signal?: AbortSignal
): Promise<T> => {

    const query = new URLSearchParams(
        Object.entries(params).map(([key, value]) => [key, String(value)])
    ).toString();

    const url = `${statisticsUrl}/${path}${query ? `?${query}` : ""}`;

    const response = await authFetch(url, { signal });

    if (!response.ok) {
        const errorResponse = await response.json().catch(() => ({}));
        throw new Error(errorResponse.message || "Error al obtener las estadísticas");
    }

    return response.json() as Promise<T>;
};

//Indicadores principales (SummaryCards)
export const getSummary = (period: Period, signal?: AbortSignal) =>
    getStatistics<SummaryData>("summary", { period }, signal);

//Evolución de ingresos (RevenueChart)
export const getRevenue = (period: Period, signal?: AbortSignal) =>
    getStatistics<RevenueResponse>("revenue", { period }, signal);

//Productos más vendidos (TopProductsChart)
export const getTopProducts = (period: Period, signal?: AbortSignal) =>
    getStatistics<TopProduct[]>("top-products", { period }, signal);

//Ventas por estado (SaleStatusChart)
export const getSaleStatus = (period: Period, signal?: AbortSignal) =>
    getStatistics<SaleStatus[]>("sale-status", { period }, signal);

//Ingresos por categoría (CategoriesChart)
export const getCategories = (period: Period, signal?: AbortSignal) =>
    getStatistics<CategoryData[]>("categories", { period }, signal);

//Estado actual del inventario (StockOverview)
export const getStockOverview = (signal?: AbortSignal) =>
    getStatistics<StockData[]>("stock", {}, signal);

//Totales entre dos fechas YYYY-MM-DD, ambas inclusive (DateAnalysis)
export const getSalesByDate = (from: string, to: string, signal?: AbortSignal) =>
    getStatistics<DateRangeAnalysis>("by-date", { from, to }, signal);

//Promedio por día de la semana de un mes (DateAnalysis)
export const getWeekdayAverage = (month: number, year: number, signal?: AbortSignal) =>
    getStatistics<WeekdayAverage[]>("weekday-average", { month, year }, signal);

//Mejores días de un mes (DateAnalysis)
export const getBestDays = (month: number, year: number, signal?: AbortSignal) =>
    getStatistics<BestDays>("best-day", { month, year }, signal);
