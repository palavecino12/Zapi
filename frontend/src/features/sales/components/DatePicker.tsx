import { useState } from "react";
import { ChevronLeft, ChevronRight } from "lucide-react";
import { getTodayKey, toDateKey } from "../utils/salesHistoryFormatters";

const WEEKDAYS = ["L", "M", "M", "J", "V", "S", "D"];

type Props = {
    value: string;                     // YYYY-MM-DD seleccionada
    max: string;                       // última fecha permitida (hoy)
    onSelect: (date: string) => void;
};

export function DatePicker({ value, max, onSelect }: Props) {
    const [view, setView] = useState(() => ({
        year: Number(value.slice(0, 4)),
        month: Number(value.slice(5, 7)),
    }));

    const today = getTodayKey();
    const maxIndex = Number(max.slice(0, 4)) * 12 + Number(max.slice(5, 7));
    const isLastMonth = view.year * 12 + view.month >= maxIndex;

    const changeMonth = (delta: number) =>
        setView(({ year, month }) => {
            const index = year * 12 + (month - 1) + delta;
            return { year: Math.floor(index / 12), month: (index % 12) + 1 };
        });

    // Lunes = 0. Celdas vacías antes del día 1.
    const offset = (new Date(Date.UTC(view.year, view.month - 1, 1)).getUTCDay() + 6) % 7;
    const daysInMonth = new Date(Date.UTC(view.year, view.month, 0)).getUTCDate();

    const cells: (string | null)[] = [
        ...Array<null>(offset).fill(null),
        ...Array.from({ length: daysInMonth }, (_, i) => toDateKey(view.year, view.month, i + 1)),
    ];

    const monthLabel = new Intl.DateTimeFormat("es-AR", {
        month: "long",
        year: "numeric",
        timeZone: "UTC",
    }).format(new Date(Date.UTC(view.year, view.month - 1, 1)));

    return (
        <div>
            {/* Mes y flechas */}
            <div className="mb-2 flex items-center justify-between">
                <button
                    type="button"
                    aria-label="Mes anterior"
                    onClick={() => changeMonth(-1)}
                    className="flex h-9 w-9 cursor-pointer items-center justify-center rounded-lg text-violet-600 transition-colors hover:bg-violet-100"
                >
                    <ChevronLeft size={20} />
                </button>

                <span className="text-sm font-semibold capitalize text-gray-800">
                    {monthLabel}
                </span>

                <button
                    type="button"
                    aria-label="Mes siguiente"
                    disabled={isLastMonth}
                    onClick={() => changeMonth(1)}
                    className="flex h-9 w-9 cursor-pointer items-center justify-center rounded-lg text-violet-600 transition-colors hover:bg-violet-100 disabled:cursor-not-allowed disabled:opacity-30 disabled:hover:bg-transparent"
                >
                    <ChevronRight size={20} />
                </button>
            </div>

            {/* Días de la semana */}
            <div className="grid grid-cols-7 text-center text-xs font-medium text-gray-400">
                {WEEKDAYS.map((d, i) => (
                    <span key={i} className="py-1">{d}</span>
                ))}
            </div>

            {/* Días del mes */}
            <div className="grid grid-cols-7 gap-y-1">
                {cells.map((key, i) => {
                    if (!key) return <span key={`empty-${i}`} />;

                    const isSelected = key === value;
                    const isToday = key === today;
                    const isFuture = key > max;

                    return (
                        <button
                            key={key}
                            type="button"
                            disabled={isFuture}
                            onClick={() => onSelect(key)}
                            className={`mx-auto flex h-9 w-9 cursor-pointer items-center justify-center rounded-full text-sm transition-colors disabled:cursor-not-allowed disabled:text-gray-300 ${
                                isSelected
                                    ? "bg-violet-600 font-semibold text-white"
                                    : isToday
                                        ? "font-semibold text-violet-600 ring-1 ring-violet-300 hover:bg-violet-100"
                                        : "text-gray-700 hover:bg-violet-100 disabled:hover:bg-transparent"
                            }`}
                        >
                            {Number(key.slice(8))}
                        </button>
                    );
                })}
            </div>
        </div>
    );
}