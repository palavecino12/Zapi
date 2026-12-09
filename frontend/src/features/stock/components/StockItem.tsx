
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

export function StockItem({
    product,
    isEditing,
    amount,
    onAmountChange,
    onAdd,
    onConfirm,
}: StockItemProps) {
    const isLowStock = product.stock <= 3;

    return (
        <li className="list-none px-2 py-1 md:px-0 md:py-0">
            <div className="flex flex-row items-center gap-2 rounded-xl border border-gray-200 bg-white p-2 shadow-md transition-all duration-200 md:flex md:min-h-32 md:flex-col md:items-stretch md:justify-start md:gap-3 md:p-4 md:shadow-sm md:hover:-translate-y-0.5 md:hover:shadow-lg">

                {/* Nombre */}
                <h2 className="min-w-0 flex-1 truncate text-base font-semibold text-gray-800 md:mb-3 md:flex-none md:whitespace-normal md:break-words md:text-lg">
                    {product.name}
                </h2>

                {/* MOBILE */}
                <div className="flex shrink-0 items-center gap-2 md:hidden">

                    {/* Stock */}
                    <div className="w-24 shrink-0 text-left">
                        <p className={`text-base font-bold ${
                            isLowStock ? "text-red-600" : "text-violet-600"
                        }`}>
                            Stock: {product.stock}
                        </p>
                    </div>

                    {/* Acciones */}
                    {isEditing ? (
                        <>
                            <input
                                type="number"
                                inputMode="numeric"
                                autoFocus
                                min={1}
                                placeholder="Cant."
                                value={amount}
                                onChange={(e) => onAmountChange(e.target.value)}
                                aria-label={`Cantidad a agregar a ${product.name}`}
                                className="h-10 w-16 rounded-xl border border-violet-600 bg-violet-50 px-2 text-center text-base font-semibold text-violet-700 outline-none focus:border-violet-600"
                            />

                            <button
                                type="button"
                                onClick={onConfirm}
                                aria-label="Confirmar"
                                className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-violet-600 text-white active:scale-95 active:bg-violet-700"
                            >
                                <Check size={22} strokeWidth={1.8} />
                            </button>
                        </>
                    ) : (
                        <button
                            type="button"
                            onClick={onAdd}
                            aria-label={`Agregar stock a ${product.name}`}
                            className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-violet-100 text-violet-600 shadow-sm active:scale-95 active:bg-violet-600 active:text-white"
                        >
                            <Plus size={22} strokeWidth={1.8} />
                        </button>
                    )}
                </div>

                {/* DESKTOP */}
                <div className="hidden md:flex md:flex-col md:gap-2">

                    {/* Stock + botón agregar */}
                    <div className={`flex w-full items-center justify-between rounded-lg px-3 py-2 ${
                        isLowStock ? "bg-red-600" : "bg-violet-600"
                    }`}>
                        <p className="text-lg font-bold text-white">
                            Stock: {product.stock}
                        </p>

                        {!isEditing && (
                            <button
                                type="button"
                                onClick={onAdd}
                                aria-label={`Agregar stock a ${product.name}`}
                                className="flex h-9 w-9 items-center justify-center rounded-lg bg-white/20 text-white shadow-sm transition-all duration-200 hover:scale-105 hover:bg-white hover:text-violet-600 active:scale-95"
                            >
                                <Plus size={21} strokeWidth={2} />
                            </button>
                        )}
                    </div>

                    {/* Formulario */}
                    {isEditing && (
                        <div className="flex w-full items-center gap-2 border-t border-gray-100 pt-3">

                            <input
                                type="number"
                                inputMode="numeric"
                                autoFocus
                                min={1}
                                placeholder="Cantidad a agregar"
                                value={amount}
                                onChange={(e) => onAmountChange(e.target.value)}
                                aria-label={`Cantidad a agregar a ${product.name}`}
                                className="h-11 min-w-0 flex-1 rounded-xl border border-violet-200 bg-violet-50 px-3 text-center font-semibold text-violet-700 outline-none transition-colors focus:border-violet-600 focus:bg-white"
                            />

                            <button
                                type="button"
                                onClick={onConfirm}
                                aria-label="Confirmar"
                                className="flex h-11 shrink-0 items-center justify-center gap-2 rounded-xl bg-violet-600 px-4 text-white shadow-sm transition-all duration-200 hover:bg-violet-700 hover:shadow-md active:scale-95"
                            >
                                <Check size={21} strokeWidth={2} />
                                <span className="text-sm font-semibold">
                                    Confirmar
                                </span>
                            </button>
                        </div>
                    )}
                </div>

            </div>
        </li>
    );
}
