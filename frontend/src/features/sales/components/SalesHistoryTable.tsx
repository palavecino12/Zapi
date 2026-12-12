import { Reveal } from "../../../shared/animations/Reveal";
import { SlideText } from "../../../shared/animations/SlideText";
import type { SaleHistoryDay } from "../types/salesType";
import { DateNavigator } from "./DateNavigator";
import { SaleCard } from "./SaleCard";
import { formatCurrency, formatTime } from "../utils/salesHistoryFormatters";
import { SalesTableSkeleton } from "./SalesTableSkeleton";

const COLUMNS =
    "md:grid md:grid-cols-[minmax(0,1fr)_10rem_16rem] md:gap-4 md:px-12";

interface SalesHistoryTableProps {
    date: string;
    onDateChange: (date: string) => void;
    day: SaleHistoryDay | null;
    loading: boolean;
    hasError: boolean;
}

export function SalesHistoryTable({
    date,
    onDateChange,
    day,
    loading,
    hasError,
}: SalesHistoryTableProps) {

    const message = hasError
        ? "No se pudo cargar el historial de ventas."
        : day && day.sales.length === 0
            ? "No hay ventas registradas este día."
            : null;

    return (
        <div className="flex h-full min-h-0 flex-col md:overflow-hidden md:rounded-2xl md:border md:border-divider md:bg-white md:shadow-sm">

            {/* Navegador de fecha y resumen del día */}
            <div className="flex shrink-0 flex-col gap-1 px-3 py-3 md:flex-row md:items-center md:justify-between md:gap-4 md:border-b md:border-divider md:px-12 md:py-4 md:h-20">

                <Reveal desktopOnly>
                    <DateNavigator date={date} onChange={onDateChange} />
                </Reveal>

                {day && !loading && !hasError && day.totalSales > 0 && (
                    <p className="text-center text-sm text-gray-500 md:text-right md:text-base">
                        <span className="font-semibold text-gray-800">
                            {day.totalSales} {day.totalSales === 1 ? "venta" : "ventas"}
                        </span>
                        {" | "}
                        <span className="font-semibold text-violet-700">
                            {formatCurrency(day.totalAmount)}
                        </span>
                    </p>
                )}

            </div>

            {/* Zona con scroll: el encabezado va adentro (sticky) para compartir ancho con las filas */}
            <div className="min-h-0 flex-1 overflow-y-auto overscroll-contain px-3 pb-3 md:px-0 md:pb-0 md:[scrollbar-gutter:stable]">
                <div className="max-md:overflow-hidden max-md:rounded-2xl max-md:border max-md:border-divider max-md:bg-white">

                {/* Encabezados de columnas: desktop */}
                <div className={`${COLUMNS} sticky top-0 z-10 hidden border-b border-divider bg-white py-3 text-sm font-medium text-gray-500 md:grid`}>
                    <span><SlideText id="col-1" text="Productos" /></span>
                    <span><SlideText id="col-2" text="Hora" /></span>
                    <span className="text-right"><SlideText id="col-3" text="Total" /></span>
                </div>

                {loading ? (
                    <SalesTableSkeleton count={8} />
                ) : message ? (
                    <p className="py-12 text-center text-sm text-gray-500">
                        {message}
                    </p>
                ) : day && (
                    <Reveal key={date}>
                        {/* MOBILE: tarjetas */}
                        <div className="divide-y divide-divider md:hidden">
                            {day.sales.map((sale) => (
                                <SaleCard key={sale.id} sale={sale} />
                            ))}
                        </div>

                        {/* DESKTOP: tabla */}
                        <div className="hidden md:block">
                            {day.sales.map((sale) => (
                                <div
                                    key={sale.id}
                                    className={`${COLUMNS} grid items-start border-b border-divider py-3 text-base leading-6 transition-colors last:border-b-0 hover:bg-gray-50`}
                                >
                                    {/* Productos */}
                                    <ul className="min-w-0">
                                        {sale.items.map((item) => (
                                            <li key={item.id} className="truncate text-gray-600">
                                                <span className="font-medium text-gray-800">
                                                    {item.quantity} x
                                                </span>{" "}
                                                {item.product.name}
                                            </li>
                                        ))}
                                    </ul>

                                    {/* Hora */}
                                    <span className="font-medium text-gray-800">
                                        {formatTime(sale.payment.createdAt)} hs
                                    </span>

                                    {/* Total */}
                                    <span className="text-right font-semibold text-violet-700">
                                        {formatCurrency(sale.total)}
                                    </span>
                                </div>
                            ))}
                        </div>
                    </Reveal>
                )}
                </div>

            </div>
        </div>
    );
}