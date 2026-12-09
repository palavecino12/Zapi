
import type { Product } from "../../../features/products/types/productType";

type ReviewStockItemProps = {
    product: Product;
    amount: string;
    onAmountChange: (value: string) => void;
};

export function ReviewStockItem({
    product,
    amount,
    onAmountChange,
}: ReviewStockItemProps) {
    const isOutOfStock = product.stock === 0;

    return (
        <li className="list-none px-2 py-1 md:px-0 md:py-0">
            <div className="flex flex-row items-center gap-2 rounded-xl border border-gray-200 bg-white p-2 shadow-md transition-all duration-200 md:flex-col md:items-stretch md:gap-3 md:p-4 md:shadow-sm md:hover:-translate-y-0.5 md:hover:shadow-lg">

                {/* Nombre */}
                <h2 className="min-w-0 flex-1 truncate text-base font-semibold text-gray-800 md:flex-none md:whitespace-normal md:break-words md:text-lg">
                    {product.name}
                </h2>

                {/* MOBILE */}
                <div className="flex shrink-0 items-center gap-2 md:hidden">

                    {/* Stock actual */}
                    <div className="w-24 shrink-0">
                        <p className={`text-sm font-bold ${
                            isOutOfStock ? "text-red-600" : "text-violet-600"
                        }`}>
                            Stock: {product.stock}
                        </p>
                    </div>

                    {/* Input */}
                    <input
                        type="number"
                        inputMode="numeric"
                        min={0}
                        placeholder="Cant."
                        value={amount}
                        onChange={(e) => onAmountChange(e.target.value)}
                        aria-label={`Stock revisado de ${product.name}`}
                        className="h-10 w-20 shrink-0 rounded-xl border border-violet-600 bg-violet-50 px-2 text-center text-base font-semibold text-violet-700 outline-none focus:border-violet-600"
                    />
                </div>

                {/* DESKTOP */}
                <div className="hidden md:flex md:flex-col md:gap-2">

                    {/* Stock actual */}
                    <div className={`w-full rounded-lg px-3 py-2 ${
                        isOutOfStock ? "bg-red-600" : "bg-violet-600"
                    }`}>
                        <p className="text-lg font-bold text-white">
                            Stock actual: {product.stock}
                        </p>
                    </div>

                    {/* Stock revisado */}
                    <div className="flex w-full flex-col gap-1 border-t border-gray-100 pt-3">
                        <label className="text-xs font-semibold uppercase tracking-wide text-gray-500">
                            Stock físico
                        </label>

                        <input
                            type="number"
                            inputMode="numeric"
                            min={0}
                            placeholder="Ingresar cantidad"
                            value={amount}
                            onChange={(e) => onAmountChange(e.target.value)}
                            aria-label={`Stock revisado de ${product.name}`}
                            className="h-11 w-full rounded-xl border border-violet-200 bg-violet-50 px-3 text-center text-base font-semibold text-violet-700 outline-none transition-colors focus:border-violet-600 focus:bg-white"
                        />
                    </div>
                </div>

            </div>
        </li>
    );
}
