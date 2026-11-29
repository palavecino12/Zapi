import { AlertCircle, RotateCcw, Sparkles } from "lucide-react"

import type { Period } from "../../statistics/types/statisticsTypes"
import { useAiInsights } from "../hooks/useAiInsights"

interface AiInsightsCardProps {
    period: Period
}

const PERIOD_LABELS: Record<Period, string> = {
    day: "Hoy",
    week: "Últimos 7 días",
    month: "Este mes",
    year: "Este año",
}

// "2026-11-20" -> "20/11/2026"
const formatDate = (isoDate: string) => {
    const [year, month, day] = isoDate.split("-")
    return `${day}/${month}/${year}`
}

// Separa el texto de la IA en párrafos y viñetas ("- ", "* " o "• "), sin interpretar HTML.
const toBlocks = (text: string) =>
    text
        .split("\n")
        .map((line) => line.trim())
        .filter(Boolean)
        .map((line) => {
            const bullet = /^([-*•]|\d+[.)])\s+/.test(line)
            const clean = line.replace(/^([-*•]|\d+[.)])\s+/, "").replace(/\*\*/g, "")
            return { bullet, text: clean }
        })

// Botón "Consultar a la IA" + resultado. Usa el período elegido en el filtro de la pantalla.
const AiInsightsCard = ({ period }: AiInsightsCardProps) => {
    const { insight, loading, error, askAi } = useAiInsights(period)

    return (
        <section className="rounded-xl border border-violet-100 bg-white p-5 shadow-sm">
            <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
                <div>
                    <h3 className="flex items-center gap-2 text-base font-semibold text-gray-900">
                        <Sparkles size={18} className="text-violet-600" />
                        Análisis con IA
                    </h3>

                    <p className="mt-1 text-sm text-gray-500">
                        Resumen y consejos para el período "{PERIOD_LABELS[period]}".
                    </p>
                </div>

                <button
                    type="button"
                    onClick={askAi}
                    disabled={loading}
                    className="inline-flex items-center justify-center gap-2 rounded-lg bg-violet-600 px-4 py-2 text-sm font-semibold text-white transition hover:bg-violet-700 disabled:cursor-not-allowed disabled:opacity-60"
                >
                    <Sparkles size={16} />
                    {loading ? "Consultando..." : "Consultar a la IA"}
                </button>
            </div>

            {loading && (
                <div className="mt-5 space-y-2" aria-live="polite">
                    <p className="text-sm text-gray-500">Analizando las estadísticas del período...</p>
                    <div className="h-4 w-full animate-pulse rounded bg-gray-100" />
                    <div className="h-4 w-5/6 animate-pulse rounded bg-gray-100" />
                    <div className="h-4 w-2/3 animate-pulse rounded bg-gray-100" />
                </div>
            )}

            {!loading && error && (
                <div
                    role="alert"
                    className="mt-5 flex flex-col gap-3 rounded-lg border border-red-100 bg-red-50 p-4 sm:flex-row sm:items-center sm:justify-between"
                >
                    <p className="flex items-start gap-2 text-sm text-red-700">
                        <AlertCircle size={18} className="mt-0.5 shrink-0" />
                        {error}
                    </p>

                    <button
                        type="button"
                        onClick={askAi}
                        className="inline-flex items-center justify-center gap-2 rounded-lg border border-red-200 bg-white px-3 py-1.5 text-sm font-medium text-red-700 transition hover:bg-red-100"
                    >
                        <RotateCcw size={14} />
                        Reintentar
                    </button>
                </div>
            )}

            {!loading && !error && insight && (
                <div className="mt-5 rounded-lg bg-violet-50 p-4" aria-live="polite">
                    <p className="mb-3 text-xs font-medium text-violet-700">
                        {PERIOD_LABELS[insight.period]} · del {formatDate(insight.from)} al {formatDate(insight.to)}
                    </p>

                    <div className="space-y-2 text-sm leading-relaxed text-gray-800">
                        {toBlocks(insight.summary).map((block, index) =>
                            block.bullet ? (
                                <p key={index} className="flex gap-2">
                                    <span className="text-violet-600">•</span>
                                    <span>{block.text}</span>
                                </p>
                            ) : (
                                <p key={index}>{block.text}</p>
                            )
                        )}
                    </div>

                    <p className="mt-3 text-xs text-gray-400">
                        Generado por IA a partir de las estadísticas del sistema. Revisalo antes de tomar decisiones.
                    </p>
                </div>
            )}
        </section>
    )
}

export default AiInsightsCard
