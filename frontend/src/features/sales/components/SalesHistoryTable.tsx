import type { SaleHistoryDay } from "../types/salesType";
import { DateNavigator } from "./DateNavigator";
import { SaleCard } from "./SaleCard";
import { formatCurrency, formatPaymentMethod, formatTime } from "../utils/salesHistoryFormatters";
import { COLUMNS, SalesTableSkeleton } from "./SalesTableSkeleton";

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
            <div className="flex shrink-0 flex-col gap-1 p-2 md:flex-row md:items-center md:justify-between md:gap-4 md:border-b md:border-divider md:px-12 md:py-4">

                <DateNavigator date={date} onChange={onDateChange} />

                {day && !loading && !hasError && day.totalSales > 0 && (
                    <p className="text-center text-sm text-gray-500 md:text-right md:text-base">
                        <span className="font-semibold text-gray-800">
                            {day.totalSales} {day.totalSales === 1 ? "venta" : "ventas"}
                        </span>
                        {" · "}
                        <span className="font-semibold text-violet-700">
                            {formatCurrency(day.totalAmount)}
                        </span>
                    </p>
                )}

            </div>

            {/* Zona con scroll: el encabezado va adentro (sticky) para compartir ancho con las filas */}
            <div className="min-h-0 flex-1 overflow-y-auto overscroll-contain px-2 pb-35 [scrollbar-gutter:stable] md:px-0 md:pb-0">

                {/* Encabezados de columnas: desktop */}
                <div className={`${COLUMNS} sticky top-0 z-10 hidden border-b border-divider bg-white py-3 text-sm font-medium text-gray-500 md:grid`}>
                    <span>Hora</span>
                    <span>Productos</span>
                    <span>Método de pago</span>
                    <span className="text-right">Total</span>
                </div>

                {loading ? (
                    <SalesTableSkeleton count={8} />
                ) : message ? (
                    <p className="py-12 text-center text-sm text-gray-500">
                        {message}
                    </p>
                ) : day && (
                    <>
                        {/* MOBILE: tarjetas */}
                        <div className="flex flex-col gap-3 pt-1 md:hidden">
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
                                    <span className="font-medium text-gray-800">
                                        {formatTime(sale.payment.createdAt)} hs
                                    </span>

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

                                    <span className="text-gray-600">
                                        {formatPaymentMethod(sale.payment.paymentMethod)}
                                    </span>

                                    <span className="text-right font-semibold text-violet-700">
                                        {formatCurrency(sale.total)}
                                    </span>
                                </div>
                            ))}
                        </div>
                    </>
                )}

            </div>
        </div>
    );
}