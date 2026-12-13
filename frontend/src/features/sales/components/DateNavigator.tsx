import { useEffect, useRef, useState } from "react";
import { CalendarDays, ChevronLeft, ChevronRight } from "lucide-react";
import { DatePicker } from "./DatePicker";
import { formatDateShort, getTodayKey, shiftDateKey } from "../utils/salesHistoryFormatters";
import { Button } from "../../../shared/components/Button";

type Props = {
    date: string;
    onChange: (date: string) => void;
};

export function DateNavigator({ date, onChange }: Props) {
    const [pickerOpen, setPickerOpen] = useState(false);
    const wrapperRef = useRef<HTMLDivElement>(null);

    const today = getTodayKey();
    const isToday = date === today;

    // Cerrar el calendario al hacer clic fuera o con Escape.
    useEffect(() => {
        if (!pickerOpen) return;

        const handleMouseDown = (e: MouseEvent) => {
            if (wrapperRef.current && !wrapperRef.current.contains(e.target as Node)) {
                setPickerOpen(false);
            }
        };
        const handleKeyDown = (e: KeyboardEvent) => {
            if (e.key === "Escape") setPickerOpen(false);
        };

        document.addEventListener("mousedown", handleMouseDown);
        document.addEventListener("keydown", handleKeyDown);

        return () => {
            document.removeEventListener("mousedown", handleMouseDown);
            document.removeEventListener("keydown", handleKeyDown);
        };
    }, [pickerOpen]);

    const handleSelect = (selected: string) => {
        onChange(selected);
        setPickerOpen(false);
    };

    return (
        <div ref={wrapperRef} className="relative flex w-full items-center gap-1 md:w-auto">

            <Button
                aria-label="Día anterior"
                onClick={() => onChange(shiftDateKey(date, -1))}
                variant="texto"
                size="icono"
                className="md:h-12 md:w-12"
            >
                <ChevronLeft size={22} />
            </Button>

            <Button
                aria-haspopup="dialog"
                aria-expanded={pickerOpen}
                onClick={() => setPickerOpen((open) => !open)}
                variant="libre"
                size="none"
                className="h-10 min-w-0 flex-1 justify-center rounded-lg bg-violet-50 px-4 font-semibold text-violet-700 hover:bg-violet-100 md:h-12 md:w-56 md:flex-none"
            >
                <CalendarDays size={18} className="shrink-0" />
                <span className="truncate">{formatDateShort(date)}</span>
            </Button>

            <Button
                aria-label="Día siguiente"
                disabled={isToday}
                onClick={() => onChange(shiftDateKey(date, 1))}
                variant="texto"
                size="icono"
                className="md:h-12 md:w-12"
            >
                <ChevronRight size={22} />
            </Button>

            {!isToday && (
                <Button
                    onClick={() => onChange(today)}
                    variant="texto"
                    size="none"
                    className="h-10 shrink-0 rounded-lg px-3 text-sm font-medium md:h-12"
                >
                    Hoy
                </Button>
            )}

            {pickerOpen && (
                <div
                    role="dialog"
                    aria-label="Elegir fecha"
                    className="absolute left-0 top-full z-50 mt-2 w-[min(20rem,calc(100vw-1rem))] rounded-2xl border border-divider bg-white p-3 shadow-xl"
                >
                    <DatePicker value={date} max={today} onSelect={handleSelect} />
                </div>
            )}

        </div>
    );
}