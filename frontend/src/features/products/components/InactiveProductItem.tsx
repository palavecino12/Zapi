
import { RotateCcw } from "lucide-react";
import type { Product } from "../types/productType";

interface InactiveProductItemProps {
    product: Product;
    onActivate: (code: string) => void;
}

export function InactiveProductItem({ product, onActivate }: InactiveProductItemProps) {
    return (
        <div className="px-2 py-1 md:h-full md:px-0 md:py-0">
            <div className="flex flex-row items-center gap-2 rounded-xl border border-gray-200 bg-white p-2 shadow-md transition-all duration-200 md:h-full md:min-h-32 md:items-stretch md:gap-3 md:p-4 md:shadow-sm md:hover:-translate-y-0.5 md:hover:shadow-lg">

                {/* Información del producto */}
                <div className="flex min-w-0 flex-1 items-center md:flex-col md:items-stretch md:justify-between md:gap-3">

                    {/* Nombre */}
                    <h2 className="min-w-0 flex-1 truncate text-base font-semibold text-gray-800 md:flex-none md:whitespace-normal md:break-words md:text-lg">
                        {product.name}
                    </h2>

                    {/* Precio */}
                    <div className="w-16 shrink-0 text-left md:w-full md:rounded-lg md:bg-violet-600 md:px-3 md:py-2">
                        <p className="text-base font-bold text-violet-600 md:text-xl md:text-white">
                            ${product.price.toLocaleString()}
                        </p>
                    </div>
                </div>

                {/* Acción: restaurar */}
                <div className="flex shrink-0 gap-1 md:flex-col md:justify-center md:gap-2 md:border-l md:border-gray-100 md:pl-3">

                    <button
                        type="button"
                        onClick={() => onActivate(product.code)}
                        title="Restaurar producto"
                        aria-label={`Restaurar ${product.name}`}
                        className="rounded-xl bg-violet-100 p-2 text-violet-700 shadow-sm transition-all duration-200 hover:bg-violet-200 hover:shadow-md md:hover:scale-105 active:scale-95 active:bg-violet-600 active:text-white md:p-2.5 md:cursor-pointer"
                    >
                        <RotateCcw size={22} strokeWidth={1.8} />
                    </button>

                </div>
            </div>
        </div>
    );
}
