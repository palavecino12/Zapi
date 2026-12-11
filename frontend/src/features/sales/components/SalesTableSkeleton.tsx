export const COLUMNS =
    "md:grid md:grid-cols-[6rem_minmax(0,1fr)_11rem_9rem] md:gap-4 md:px-12";

// Anchos distintos para que no se vea como un bloque repetido.
const PRODUCT_WIDTHS = ["w-3/4", "w-1/2", "w-2/3", "w-5/6"];

type Props = {
    count?: number;
};

export function SalesTableSkeleton({ count = 8 }: Props) {
    const rows = Array.from({ length: count }, (_, i) => i);

    return (
        <div role="status" aria-label="Cargando ventas" className="animate-pulse">

            {/* MOBILE: tarjetas */}
            <div className="flex flex-col gap-3 pt-1 md:hidden">
                {rows.map((i) => (
                    <div
                        key={i}
                        className="rounded-xl border border-gray-200 bg-white p-4 shadow-sm"
                    >
                        <div className="flex items-center justify-between gap-2">
                            <div className="space-y-2">
                                <div className="h-4 w-36 rounded bg-gray-200" />
                                <div className="h-3 w-16 rounded bg-gray-200" />
                            </div>
                            <div className="h-6 w-20 rounded bg-gray-200" />
                        </div>

                        <div className="my-3 border-t border-gray-100" />

                        <div className="flex flex-col gap-2">
                            {[0, 1].map((line) => (
                                <div key={line} className="flex items-center justify-between gap-3">
                                    <div className={`h-4 rounded bg-gray-200 ${PRODUCT_WIDTHS[(i + line) % PRODUCT_WIDTHS.length]}`} />
                                    <div className="h-4 w-20 shrink-0 rounded bg-gray-200" />
                                </div>
                            ))}
                        </div>
                    </div>
                ))}
            </div>

            {/* DESKTOP: filas de tabla (misma altura de línea que las reales) */}
            <div className="hidden md:block">
                {rows.map((i) => (
                    <div
                        key={i}
                        className={`${COLUMNS} grid items-start border-b border-divider py-3 last:border-b-0`}
                    >
                        {/* Hora */}
                        <div className="flex h-6 items-center">
                            <div className="h-4 w-14 rounded bg-gray-200" />
                        </div>

                        {/* Productos: 1 o 2 líneas */}
                        <div>
                            {Array.from({ length: (i % 2) + 1 }, (_, line) => (
                                <div key={line} className="flex h-6 items-center">
                                    <div className={`h-4 rounded bg-gray-200 ${PRODUCT_WIDTHS[(i + line) % PRODUCT_WIDTHS.length]}`} />
                                </div>
                            ))}
                        </div>

                        {/* Método de pago */}
                        <div className="flex h-6 items-center">
                            <div className="h-4 w-28 rounded bg-gray-200" />
                        </div>

                        {/* Total */}
                        <div className="flex h-6 items-center justify-end">
                            <div className="h-4 w-20 rounded bg-gray-200" />
                        </div>
                    </div>
                ))}
            </div>

        </div>
    );
}