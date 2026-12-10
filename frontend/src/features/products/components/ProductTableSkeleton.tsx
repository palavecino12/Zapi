
const COLUMNS = "md:grid md:grid-cols-[minmax(0,1fr)_10rem_16rem] md:gap-4 md:px-12";

export function ProductTableSkeleton({ count = 8 }: { count?: number }) {
    return (
        <div className="animate-pulse">
            {Array.from({ length: count }).map((_, index) => (
                <div
                    key={index}
                    className={`${COLUMNS} mb-2 flex items-center gap-2 rounded-xl border border-divider bg-white p-3 shadow-sm md:mb-0 md:rounded-none md:border-x-0 md:border-t-0 md:py-4 md:shadow-none`}
                >
                    {/* Nombre del producto */}
                    <div className="min-w-0 flex-1">
                        <div className="h-4 w-3/4 max-w-64 rounded-md bg-gray-200" />
                    </div>

                    {/* Precio */}
                    <div className="h-4 w-20 shrink-0 rounded-md bg-violet-100 md:w-24" />

                    {/* Acciones */}
                    <div className="flex shrink-0 gap-2 md:gap-3">
                        <div className="h-9 w-9 rounded-xl bg-violet-100 md:w-24" />
                        <div className="h-9 w-9 rounded-xl bg-red-100 md:w-24" />
                    </div>
                </div>
            ))}
        </div>
    );
}
