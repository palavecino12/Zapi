// Tipos de las respuestas de los endpoints /statistics del backend Java.
import type { Period } from "../components/PeriodFilter";
import type { CategoryData } from "../components/CategoriesChart";
import type { SaleStatus } from "../components/SaleStatusChart";
import type { StockData } from "../components/StockOverview";
import type { TopProduct } from "../components/TopProductsChart";

export type { Period, CategoryData, SaleStatus, StockData, TopProduct };

// GET /statistics/summary?period=
export interface SummaryData {
    period: Period;
    totalRevenue: number;
    totalSales: number;
    averageTicket: number;
    totalUnitsSold: number;
}

// GET /statistics/revenue?period=
export interface RevenuePoint {
    date: string;
    revenue: number;
}

export interface RevenueResponse {
    period: Period;
    data: RevenuePoint[];
}

// Totales de un día (fecha YYYY-MM-DD de Argentina).
export interface DailySales {
    date: string;
    revenue: number;
    sales: number;
    units: number;
}

// GET /statistics/by-date?from=&to=
export interface DateRangeAnalysis {
    from: string;
    to: string;
    revenue: number;
    sales: number;
    units: number;
    days: DailySales[];
}

// GET /statistics/weekday-average?month=&year=
export interface WeekdayAverage {
    weekday: string;
    revenue: number;
    sales: number;
    units: number;
}

// GET /statistics/best-day?month=&year=  (los tres campos son null si el mes no tuvo ventas)
export interface BestDays {
    revenue: DailySales | null;
    sales: DailySales | null;
    units: DailySales | null;
}
