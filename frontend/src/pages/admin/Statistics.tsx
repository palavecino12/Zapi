import { useState } from "react"

import SummaryCards from "../../features/statistics/components/SummaryCards"
import RevenueChart from "../../features/statistics/components/RevenueChart"
import PeriodFilter, { type Period } from "../../features/statistics/components/PeriodFilter"
import TopProductsChart from "../../features/statistics/components/TopProductsChart"
import CategoriesChart from "../../features/statistics/components/CategoriesChart"
import SaleStatusChart from "../../features/statistics/components/SaleStatusChart"
import StockChart from "../../features/statistics/components/StockOverview"
import DateAnalysis from "../../features/statistics/components/DateAnalysis"

import AdminHeader from "../../components/AdminHeader"
import { ErrorModal } from "../../components/feedback/ErrorModal"

import { useStatistics } from "../../features/statistics/hooks/useStatistics"

export const Statistics = () => {
    const [period, setPeriod] = useState<Period>("week")

    // Datos reales del backend para el período elegido.
    const { data, loading, error } = useStatistics(period)

    const showDateAnalysis = period === "month"

    return (
        <div className="min-h-screen bg-gray-50">
            <ErrorModal
                error={error ? "No pudimos cargar las estadísticas." : null}
            />

            <AdminHeader title="Estadísticas" />

            <main className="px-4 py-6 sm:px-6 space-y-6">

                {/* Encabezado */}
                <div>
                    <h2 className="text-xl font-semibold text-gray-900">
                        Resumen general
                    </h2>

                    <p className="mt-1 text-sm text-gray-500">
                        Conocé el rendimiento de tu kiosco.
                    </p>
                </div>

                {/* Filtro de período */}
                <PeriodFilter
                    value={period}
                    onChange={setPeriod}
                />

                {/* Indicadores principales */}
                <SummaryCards data={data.summary} loading={loading} />

                {/* Productos más vendidos */}
                <TopProductsChart data={data.topProducts} loading={loading} />

                {/* Evolución de ingresos */}
                <RevenueChart
                    data={data.revenue.data}
                    period={loading ? period : data.revenue.period}
                    loading={loading}
                />

                {/* Ingresos por categoría */}
                <CategoriesChart data={data.categories} loading={loading} />

                {/* Estado de las ventas */}
                <SaleStatusChart data={data.saleStatus} loading={loading} />

                {/* Estado del inventario actual */}
                <StockChart data={data.stock} loading={loading} />

                {/* Análisis mensual por fecha */}
                {showDateAnalysis && (
                    <DateAnalysis />
                )}

            </main>
        </div>
    )
}
