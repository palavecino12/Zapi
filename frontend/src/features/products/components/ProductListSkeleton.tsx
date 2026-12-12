// Misma forma que ProductListItem, para que la lista no "salte" al cargar.
export function ProductListSkeleton({ count = 8 }: { count?: number }) {
    return (
        <div
            role="status"
            aria-label="Cargando productos"
            className="grid w-full animate-pulse grid-cols-1 gap-2 md:grid-cols-2 md:gap-4 lg:grid-cols-3 2xl:grid-cols-4"
        >
            {Array.from({ length: count }).map((_, index) => (
                <div key={index} className="px-2 py-1">
                    <div className="flex items-center gap-2 rounded-xl border border-gray-200 bg-white p-2 shadow-md">
                        <div className="min-w-0 flex-1">
                            <div className="h-4 w-3/4 max-w-48 rounded-md bg-gray-200" />
                        </div>
                        <div className="w-16 shrink-0">
                            <div className="h-4 w-12 rounded-md bg-violet-100" />
                        </div>
                        <div className="h-10 w-[76px] shrink-0 rounded-xl bg-violet-100" />
                    </div>
                </div>
            ))}
        </div>
    );
}
