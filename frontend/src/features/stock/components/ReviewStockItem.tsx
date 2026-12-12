import type { Product } from "../../../features/products/types/productType";

type ReviewStockItemProps = {
    product: Product;
    amount: string;
    onAmountChange: (value: string) => void;
    onEnter: (input: HTMLInputElement) => void;
};

export function ReviewStockItem({ product, amount, onAmountChange, onEnter }: ReviewStockItemProps) {
    return (
        <li className="flex list-none items-center gap-3 px-4 py-3">

            <div className="min-w-0 flex-1">
                <h2 className="line-clamp-2 break-words text-base font-medium text-gray-800">
                    {product.name}
                </h2>
                <p className={`text-sm font-semibold ${product.stock <= 3 ? "text-red-600" : "text-gray-500"}`}>
                    {product.stock} unidades
                </p>
            </div>

            <input
                type="number"
                inputMode="numeric"
                enterKeyHint="next"
                min={0}
                data-review-input
                placeholder="Cant."
                value={amount}
                onChange={(e) => onAmountChange(e.target.value)}
                onKeyDown={(e) => {
                    if (e.key === "Enter") onEnter(e.currentTarget);
                }}
                aria-label={`Stock físico de ${product.name}`}
                className="h-10 w-20 shrink-0 rounded-lg border border-violet-200 bg-violet-50 px-2 text-center text-base font-semibold text-violet-700 outline-none focus:border-violet-600 focus:bg-white"
            />

        </li>
    );
}
