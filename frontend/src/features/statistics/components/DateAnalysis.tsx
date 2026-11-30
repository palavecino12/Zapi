
import { useEffect, useState } from "react";
import {
    BarChart,
    Bar,
    XAxis,
    YAxis,
    CartesianGrid,
    Tooltip,
    ResponsiveContainer,
} from "recharts";

import {
    getBestDays,
    getSalesByDate,
    getWeekdayAverage,
} from "../services/statisticsService";

import type {
    BestDays,
    DateRangeAnalysis,
    WeekdayAverage,
} from "../types/statisticsTypes";

const TIME_ZONE = "America/Argentina/Mendoza";

const formatCurrency = (value: number) =>
    new Intl.NumberFormat("es-AR", {
        style: "currency",
        currency: "ARS",
        maximumFractionDigits: 0,
    }).format(value);

const parseDate = (date: string) => {
    const [year, month, day] = date.split("-").map(Number);
    return new Date(year, month - 1, day);
};

const getToday = () =>
    new Intl.DateTimeFormat("en-CA", {
        timeZone: TIME_ZONE,
        year: "numeric",
        month: "2-digit",
        day: "2-digit",
    }).format(new Date());

interface DateAnalysisProps {
    month: string;
}

const DateAnalysis = ({ month }: DateAnalysisProps) => {
    const [today] = useState(getToday);

    const [from, setFrom] = useState(() => `${today.slice(0, 7)}-01`);
    const [to, setTo] = useState(today);

    // Estados del análisis mensual.
    const [weekdayAverage, setWeekdayAverage] = useState<WeekdayAverage[]>([]);
    const [bestDays, setBestDays] = useState<BestDays | null>(null);
    const [loadingMonth, setLoadingMonth] = useState(false);
    const [monthError, setMonthError] = useState(false);

    // Estados del análisis por rango.
    const [range, setRange] = useState<DateRangeAnalysis | null>(null);
    const [loadingRange, setLoadingRange] = useState(false);
    const [rangeError, setRangeError] = useState(false);

    // Consulta del análisis mensual.
    useEffect(() => {
        const [year, monthNumber] = month.split("-").map(Number);
        const controller = new AbortController();

        const fetchMonth = async () => {
            if (!year || !monthNumber || monthNumber < 1 || monthNumber > 12) {
                setWeekdayAverage([]);
                setBestDays(null);
                setLoadingMonth(false);
                setMonthError(false);
                return;
            }

            setLoadingMonth(true);
            setMonthError(false);

            try {
                const [average, best] = await Promise.all([
                    getWeekdayAverage(monthNumber, year, controller.signal),
                    getBestDays(monthNumber, year, controller.signal),
                ]);

                if (controller.signal.aborted) return;

                setWeekdayAverage(average);

                setBestDays(
                    best.revenue && best.sales && best.units
                        ? best
                        : null
                );

            } catch (error) {
                if (controller.signal.aborted) return;

                console.error("Error al cargar el análisis mensual:", error);

                setMonthError(true);
                setWeekdayAverage([]);
                setBestDays(null);

            } finally {
                if (!controller.signal.aborted) {
                    setLoadingMonth(false);
                }
            }
        };

        fetchMonth();

        return () => controller.abort();
    }, [month]);

    // Consulta del análisis por rango de fechas.
    useEffect(() => {
        const controller = new AbortController();

        const fetchRange = async () => {
            if (!from || !to || from > to) {
                setRange(null);
                setLoadingRange(false);
                setRangeError(false);
                return;
            }

            setLoadingRange(true);
            setRangeError(false);

            try {
                const result = await getSalesByDate(
                    from,
                    to,
                    controller.signal
                );

                if (controller.signal.aborted) return;

                setRange(result);

            } catch (error) {
                if (controller.signal.aborted) return;

                console.error("Error al cargar el análisis por rango:", error);

                setRangeError(true);
                setRange(null);

            } finally {
                if (!controller.signal.aborted) {
                    setLoadingRange(false);
                }
            }
        };

        fetchRange();

        return () => controller.abort();
    }, [from, to]);

    const formatDate = (date: string) =>
        parseDate(date).toLocaleDateString("es-AR", {
            day: "2-digit",
            month: "long",
        });

    const monthLabel = month
        ? parseDate(`${month}-01`).toLocaleDateString("es-AR", {
            month: "long",
            year: "numeric",
        })
        : "";

    return (
        <section className="mt-8 space-y-6">
            <div>
                <h2 className="text-xl font-bold text-gray-800">
                    Análisis de ventas por fecha
                </h2>
                <p className="mt-1 text-sm text-gray-500">
                    Descubrí cuáles son los días con mayor actividad de ventas.
                </p>
            </div>

            {/* Análisis mensual */}
            <div className="rounded-xl border border-gray-200 bg-white p-5 shadow-sm">
                <div className="mb-5">
                    <h3 className="font-semibold text-gray-800">
                        Análisis mensual
                    </h3>
                    <p className="text-sm text-gray-500">
                        Mejor día y promedio por día de la semana.
                    </p>
                </div>

                {loadingMonth ? (
                    <div className="h-80 w-full animate-pulse rounded-lg bg-gray-100" />
                ) : monthError ? (
                    <p className="py-8 text-center text-sm text-gray-500">
                        No pudimos cargar el análisis mensual.
                    </p>
                ) : bestDays ? (
                    <>
                        <h4 className="mb-3 text-sm font-semibold text-gray-700">
                            Mejores días de {monthLabel}
                        </h4>

                        <div className="grid grid-cols-1 gap-3 sm:grid-cols-3">
                            <BestDay
                                title="Mejor día en ingresos"
                                date={bestDays.revenue?.date ?? "Sin datos"}
                                value={
                                    bestDays.revenue
                                        ? formatCurrency(bestDays.revenue.revenue)
                                        : "Sin datos"
                                }
                            />

                            <BestDay
                                title="Mejor día en ventas"
                                date={bestDays.sales?.date ?? "Sin datos"}
                                value={
                                    bestDays.sales
                                        ? String(bestDays.sales.sales)
                                        : "Sin datos"
                                }
                            />

                            <BestDay
                                title="Mejor día en unidades vendidas"
                                date={bestDays.units?.date ?? "Sin datos"}
                                value={
                                    bestDays.units
                                        ? String(bestDays.units.units)
                                        : "Sin datos"
                                }
                            />
                        </div>

                        <div className="mt-7">
                            <h4 className="mb-1 font-semibold text-gray-800">
                                Promedio de ingresos por día de la semana
                            </h4>

                            <p className="mb-4 text-sm text-gray-500">
                                Promedio de ingresos de cada lunes, martes, etc.
                            </p>

                            <div className="mt-6">
                                <div className="h-80 w-full sm:h-96">
                                    <ResponsiveContainer width="100%" height="100%">
                                        <BarChart
                                            data={weekdayAverage}
                                            margin={{
                                                top: 20,
                                                right: 12,
                                                left: 8,
                                                bottom: 12,
                                            }}
                                            barCategoryGap="25%"
                                        >
                                            <CartesianGrid
                                                strokeDasharray="3 3"
                                                vertical={false}
                                                stroke="#e5e7eb"
                                            />

                                            <XAxis
                                                dataKey="weekday"
                                                tick={{
                                                    fontSize: 12,
                                                    fill: "#6b7280",
                                                }}
                                                tickLine={false}
                                                axisLine={false}
                                                tickMargin={12}
                                                interval={0}
                                            />

                                            <YAxis
                                                width={58}
                                                tickFormatter={(value) =>
                                                    `$${(value / 1000).toFixed(0)}k`
                                                }
                                                tick={{
                                                    fontSize: 11,
                                                    fill: "#6b7280",
                                                }}
                                                tickLine={false}
                                                axisLine={false}
                                            />

                                            <Tooltip
                                                formatter={(value) => [
                                                    formatCurrency(Number(value)),
                                                    "Ingresos promedio",
                                                ]}
                                                labelFormatter={(label) =>
                                                    `Día: ${label}`
                                                }
                                                contentStyle={{
                                                    borderRadius: "12px",
                                                    border: "1px solid #e5e7eb",
                                                    boxShadow:
                                                        "0 4px 12px rgba(0,0,0,0.08)",
                                                }}
                                            />

                                            <Bar
                                                dataKey="revenue"
                                                name="Ingresos promedio"
                                                fill="#7c3aed"
                                                radius={[6, 6, 0, 0]}
                                                maxBarSize={42}
                                            />
                                        </BarChart>
                                    </ResponsiveContainer>
                                </div>
                            </div>

                            <div className="mt-5 overflow-x-auto">
                                <table className="w-full text-sm">
                                    <thead>
                                        <tr className="border-b text-left text-gray-500">
                                            <th className="py-3">Día</th>
                                            <th className="py-3 text-right">
                                                Ingresos promedio
                                            </th>
                                            <th className="py-3 text-right">
                                                Ventas promedio
                                            </th>
                                            <th className="py-3 text-right">
                                                Unidades promedio
                                            </th>
                                        </tr>
                                    </thead>

                                    <tbody>
                                        {weekdayAverage.map((item) => (
                                            <tr
                                                key={item.weekday}
                                                className="border-b border-gray-100"
                                            >
                                                <td className="py-3 font-medium capitalize text-gray-700">
                                                    {item.weekday}
                                                </td>
                                                <td className="py-3 text-right">
                                                    {formatCurrency(item.revenue)}
                                                </td>
                                                <td className="py-3 text-right">
                                                    {item.sales}
                                                </td>
                                                <td className="py-3 text-right">
                                                    {item.units}
                                                </td>
                                            </tr>
                                        ))}
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </>
                ) : (
                    <p className="py-8 text-center text-sm text-gray-500">
                        No hay datos disponibles para este mes.
                    </p>
                )}
            </div>

            {/* Análisis por rango de fechas */}
            <div className="rounded-xl border border-gray-200 bg-white p-5 shadow-sm">
                <div className="mb-5">
                    <h3 className="font-semibold text-gray-800">
                        Análisis por rango de fechas
                    </h3>
                    <p className="text-sm text-gray-500">
                        Elegí un período específico para consultar sus resultados.
                    </p>
                </div>

                <div className="mb-6 grid grid-cols-1 gap-4 sm:grid-cols-2">
                    <label className="text-sm text-gray-600">
                        Desde
                        <input
                            type="date"
                            value={from}
                            max={to}
                            onChange={(e) => setFrom(e.target.value)}
                            className="mt-1 w-full rounded-lg border border-gray-200 px-3 py-2 outline-none focus:border-violet-500"
                        />
                    </label>

                    <label className="text-sm text-gray-600">
                        Hasta
                        <input
                            type="date"
                            value={to}
                            min={from}
                            onChange={(e) => setTo(e.target.value)}
                            className="mt-1 w-full rounded-lg border border-gray-200 px-3 py-2 outline-none focus:border-violet-500"
                        />
                    </label>
                </div>

                {loadingRange ? (
                    <div className="grid grid-cols-1 gap-3 sm:grid-cols-3">
                        {[0, 1, 2].map((item) => (
                            <div
                                key={item}
                                className="h-[88px] animate-pulse rounded-lg bg-gray-100"
                            />
                        ))}
                    </div>
                ) : rangeError ? (
                    <p className="py-6 text-center text-sm text-gray-500">
                        No pudimos cargar el análisis del rango de fechas.
                    </p>
                ) : range && range.sales > 0 ? (
                    <div className="grid grid-cols-1 gap-3 sm:grid-cols-3">
                        <MetricCard
                            title="Ingresos del período"
                            value={formatCurrency(range.revenue)}
                        />
                        <MetricCard
                            title="Ventas del período"
                            value={String(range.sales)}
                        />
                        <MetricCard
                            title="Unidades vendidas"
                            value={String(range.units)}
                        />
                    </div>
                ) : (
                    <p className="py-6 text-center text-sm text-gray-500">
                        No hay ventas registradas en ese rango de fechas.
                    </p>
                )}
            </div>
        </section>
    );
};

const BestDay = ({
    title,
    date,
    value,
}: {
    title: string;
    date: string;
    value: string;
}) => (
    <div className="rounded-lg bg-violet-50 p-4">
        <p className="text-sm text-violet-700">{title}</p>
        <p className="mt-2 text-xl font-bold text-gray-800">{value}</p>
        <p className="mt-1 text-xs capitalize text-gray-500">{date}</p>
    </div>
);

const MetricCard = ({
    title,
    value,
}: {
    title: string;
    value: string;
}) => (
    <div className="rounded-lg border border-gray-100 bg-violet-50 p-4">
        <p className="text-sm text-violet-700">{title}</p>
        <p className="mt-2 text-xl font-bold text-gray-800">{value}</p>
    </div>
);

export default DateAnalysis;
