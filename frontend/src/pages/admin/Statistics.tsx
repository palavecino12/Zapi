import { Reveal } from "../../shared/animations/Reveal"
import { useState, useEffect } from "react"

import SummaryCards from "../../features/statistics/components/SummaryCards"
import RevenueChart from "../../features/statistics/components/RevenueChart"
import PeriodFilter, { type Period } from "../../features/statistics/components/PeriodFilter"
import TopProductsChart from "../../features/statistics/components/TopProductsChart"
import CategoriesChart from "../../features/statistics/components/CategoriesChart"
import SaleStatusChart from "../../features/statistics/components/SaleStatusChart"
import StockChart from "../../features/statistics/components/StockOverview"
import DateAnalysis from "../../features/statistics/components/DateAnalysis"
import AiInsightsCard from "../../features/ai/components/AiInsightsCard"

import { ErrorModal } from "../../shared/components/feedback/ErrorModal"

import { useStatistics } from "../../features/statistics/hooks/useStatistics"

export const Statistics = () => {
    const [period, setPeriod] = useState<Period>(() => {
        const savedPeriod = localStorage.getItem("statistics-period")
        if (
            savedPeriod === "day" ||
            savedPeriod === "week" ||
            savedPeriod === "month" ||
            savedPeriod === "year"
        ) {
            return savedPeriod
        }

        return "week"
    })
    const [month, setMonth] = useState(() => {
        return localStorage.getItem("statistics-month") || new Date().toISOString().slice(0, 7)
    })


    useEffect(() => {
        localStorage.setItem("statistics-period", period)
    }, [period])
    useEffect(() => {
        localStorage.setItem("statistics-month", month)
    }, [month])

    // Datos reales del backend para el período elegido.
    const { data, loading, error } = useStatistics(period)

    const showDateAnalysis = period === "month"

    return (
        <div className="min-h-screen bg-gray-50">
            <ErrorModal
                error={error ? "No pudimos cargar las estadísticas." : null}
            />

            <main className="px-4 py-6 sm:px-6 md:mx-auto md:max-w-7xl md:pt-0">
            <Reveal className="space-y-6">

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
                    month={month}
                    onMonthChange={setMonth}
                />

                {/* Análisis con IA: solo se consulta al tocar el botón, con el período elegido */}
                <AiInsightsCard period={period} />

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
                    <DateAnalysis month={month} />
                )}

            </Reveal>
            </main>
        </div>
    )
}




/**tengo que corregir el periodo que aparece a la izquierda de seleccionar el mes, y que configura que el mes que seleccione sea las estadisticas que te muestra
 * 
 */
