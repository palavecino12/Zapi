import type { Product } from "../../../features/products/types/productType";

type ReviewStockItemProps = {
    product: Product;
    amount: string;
    onAmountChange: (value: string) => void;
    onEnter: (input: HTMLInputElement) => void;
};

export function ReviewStockItem({ product, amount, onAmountChange, onEnter }: ReviewStockItemProps) {
    return (
        <li className="list-none px-2 py-1">
            <div className="flex flex-row items-center gap-2 rounded-xl border border-gray-200 bg-white p-2 shadow-md">

                <h2 className="min-w-0 flex-1 truncate text-base font-semibold text-gray-800">
                    {product.name}
                </h2>

                <p className={`w-24 shrink-0 text-base font-bold ${product.stock <= 3 ? "text-red-600" : "text-violet-600"}`}>
                    Stock: {product.stock}
                </p>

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
                    className="h-10 w-20 shrink-0 rounded-xl border border-violet-600 bg-violet-50 px-2 text-center text-base font-semibold text-violet-700 outline-none"
                />

            </div>
        </li>
    );
}
