
const COLUMNS =
    "md:grid md:grid-cols-[minmax(0,1fr)_10rem_16rem] md:gap-4 md:px-12";

export function SalesTableSkeleton({ count = 8 }: { count?: number }) {
    return (
        <div className="animate-pulse">

            {Array.from({ length: count }).map((_, index) => (
                <div
                    key={index}
                    className={`${COLUMNS} mb-2 rounded-xl border border-gray-200 bg-white p-4 shadow-sm md:mb-0 md:rounded-none md:border-x-0 md:border-t-0 md:py-3 md:shadow-none`}
                >
                    {/* MOBILE: estructura de SaleCard */}
                    <div className="md:hidden">

                        {/* Encabezado */}
                        <div className="flex items-center justify-between gap-2">

                            <div className="min-w-0 flex-1">
                                <div className="h-5 w-32 rounded-md bg-gray-200" />

                                <div className="mt-2 flex items-center gap-2">
                                    <div className="h-3.5 w-3.5 rounded-full bg-gray-200" />
                                    <div className="h-3 w-16 rounded-md bg-gray-200" />
                                </div>
                            </div>

                            <div className="h-6 w-20 shrink-0 rounded-md bg-gray-200" />

                        </div>

                        {/* Separador */}
                        <div className="my-3 border-t border-gray-100" />

                        {/* Productos */}
                        <div className="flex flex-col gap-3">

                            <div className="flex items-center justify-between gap-3">
                                <div className="h-4 w-2/3 max-w-48 rounded-md bg-gray-200" />
                                <div className="h-4 w-12 rounded-md bg-gray-200" />
                            </div>

                            <div className="flex items-center justify-between gap-3">
                                <div className="h-4 w-1/2 max-w-40 rounded-md bg-gray-200" />
                                <div className="h-4 w-12 rounded-md bg-gray-200" />
                            </div>

                        </div>
                    </div>

                    {/* DESKTOP: conservar estructura actual */}
                    <div className="hidden md:contents">

                        {/* Productos */}
                        <div className="my-1 h-4 w-3/4 max-w-64 rounded-md bg-gray-200" />

                        {/* Hora */}
                        <div className="my-1 h-4 w-14 rounded-md bg-gray-200" />

                        {/* Total */}
                        <div className="my-1 h-4 w-20 rounded-md bg-gray-200 md:justify-self-end" />

                    </div>
                </div>
            ))}
        </div>
    );
}
