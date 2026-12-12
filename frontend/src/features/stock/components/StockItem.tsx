import { Check, Plus } from "lucide-react";
import type { Product } from "../../../features/products/types/productType";

type StockItemProps = {
    product: Product;
    isEditing: boolean;
    amount: string;
    onAmountChange: (value: string) => void;
    onAdd: () => void;
    onConfirm: () => void;
};

// Fila de stock en mobile (en desktop se usa la tabla).
export function StockItem({
    product,
    isEditing,
    amount,
    onAmountChange,
    onAdd,
    onConfirm,
}: StockItemProps) {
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

            {isEditing ? (
                <div className="flex shrink-0 items-center gap-2">
                    <input
                        type="number"
                        inputMode="numeric"
                        autoFocus
                        min={1}
                        placeholder="Cant."
                        value={amount}
                        onChange={(e) => onAmountChange(e.target.value)}
                        aria-label={`Cantidad a agregar a ${product.name}`}
                        className="h-10 w-20 rounded-lg border border-violet-600 bg-violet-50 px-2 text-center text-base font-semibold text-violet-700 outline-none"
                    />

                    <button
                        type="button"
                        onClick={onConfirm}
                        aria-label="Confirmar"
                        className="flex h-10 w-10 items-center justify-center rounded-lg bg-violet-600 text-white active:scale-95"
                    >
                        <Check size={21} />
                    </button>
                </div>
            ) : (
                <button
                    type="button"
                    onClick={onAdd}
                    aria-label={`Agregar stock a ${product.name}`}
                    className="flex h-10 w-10 shrink-0 items-center justify-center rounded-lg bg-violet-100 text-violet-600 active:scale-95 active:bg-violet-600 active:text-white"
                >
                    <Plus size={21} />
                </button>
            )}

        </li>
    );
}
