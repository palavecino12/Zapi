
import { Check, Plus, ClipboardCheck } from "lucide-react";
import { useNavigate } from "react-router-dom";

import { ProductSearch } from "../../products/components/ProductSearch";
import { StockItem } from "../../stock/components/StockItem";
import type { Product } from "../../products/types/productType";
import { StockTableSkeleton } from "../../stock/components/StockTableSkeleton";

const COLUMNS =
    "md:grid md:grid-cols-[minmax(0,1fr)_10rem_16rem] md:gap-4 md:px-12";

interface StockTableProps {
    products: Product[];
    loading: boolean;
    hasError: boolean;
    onSearch: React.Dispatch<React.SetStateAction<string>>;
    editingCode: string | null;
    amount: string;
    onAmountChange: (value: string) => void;
    onAdd: (code: string) => void;
    onConfirm: (code: string) => void;
}

export function StockTable({
    products,
    loading,
    hasError,
    onSearch,
    editingCode,
    amount,
    onAmountChange,
    onAdd,
    onConfirm,
}: StockTableProps) {

    const navigate = useNavigate();

    const message = hasError
        ? "No se pudieron cargar los productos."
        : products.length === 0
            ? "No se encontraron productos."
            : null;

    return (
        <div className="flex h-full min-h-0 flex-col md:overflow-hidden md:rounded-2xl md:border md:border-divider md:bg-white md:shadow-sm">

            {/* Buscador y botón */}
            <div className="flex shrink-0 items-center justify-between gap-2 p-2 md:gap-4 md:border-b md:border-divider md:px-12 md:py-4">

                <div className="min-w-0 flex-1 md:max-w-md">
                    <ProductSearch setProductSearch={onSearch} />
                </div>

                <button
                    type="button"
                    onClick={() => navigate("/admin/review-stock")}
                    className="fixed bottom-20 left-1/2 z-50 flex -translate-x-1/2 cursor-pointer items-center justify-center gap-2 whitespace-nowrap rounded-xl bg-violet-600 px-16 py-3 text-white shadow-lg transition-all duration-200 active:scale-95 md:static md:h-12 md:translate-x-0 md:rounded-xl md:px-5 md:py-0 md:text-sm md:font-medium md:shadow-md md:hover:bg-violet-700 md:hover:shadow-lg"
                >
                    <ClipboardCheck size={21} />
                    <span>Revisar Stock</span>
                </button>

            </div>

            {/* Encabezados de columnas: desktop */}
            <div className={`${COLUMNS} hidden shrink-0 border-b border-divider py-3 text-sm font-medium text-gray-500 md:grid`}>
                <span>Producto</span>
                <span>Stock actual</span>
                <span>Acciones</span>
            </div>

            {/* Productos */}
            <div className="min-h-0 flex-1 overflow-y-auto overscroll-contain px-2 pb-35 [scrollbar-gutter:stable] md:px-0 md:pb-0">

                {loading ? (
                    <StockTableSkeleton count={8} />
                ) : message ? (
                    <p className="py-12 text-center text-sm text-gray-500">
                        {message}
                    </p>
                ) : (
                    <>
                        {/* MOBILE: diseño original */}
                        <ul className="md:hidden">
                            {products.map((product) => (
                                <StockItem
                                    key={product.id}
                                    product={product}
                                    isEditing={editingCode === product.code}
                                    amount={amount}
                                    onAmountChange={onAmountChange}
                                    onAdd={() => onAdd(product.code)}
                                    onConfirm={() => onConfirm(product.code)}
                                />
                            ))}
                        </ul>

                        {/* DESKTOP: tabla */}
                        <div className="hidden md:block">
                            {products.map((product) => {
                                const isEditing = editingCode === product.code;
                                const isLowStock = product.stock <= 3;

                                return (
                                    <div
                                        key={product.id}
                                        className={`${COLUMNS} grid items-center border-b border-divider py-3 transition-colors last:border-b-0 hover:bg-gray-50`}
                                    >

                                        {/* Producto */}
                                        <span className="min-w-0 break-words text-base font-medium text-gray-800">
                                            {product.name}
                                        </span>

                                        {/* Stock actual */}
                                        <span
                                            className={`text-base font-semibold ${isLowStock
                                                    ? "text-red-600"
                                                    : "text-gray-800"
                                                }`}
                                        >
                                            {product.stock} unidades
                                        </span>

                                        {/* Acciones */}
                                        <div className="flex items-center gap-3">

                                            {isEditing ? (
                                                <>
                                                    <input
                                                        type="number"
                                                        inputMode="numeric"
                                                        autoFocus
                                                        min={1}
                                                        placeholder="Cantidad"
                                                        value={amount}
                                                        onChange={(e) =>
                                                            onAmountChange(e.target.value)
                                                        }
                                                        aria-label={`Cantidad a agregar a ${product.name}`}
                                                        className="h-10 w-36 rounded-lg border border-violet-200 bg-violet-50 px-3 text-center font-semibold text-violet-700 outline-none transition-colors focus:border-violet-600 focus:bg-white"
                                                    />

                                                    <button
                                                        type="button"
                                                        onClick={() => onConfirm(product.code)}
                                                        className="flex h-10 cursor-pointer items-center justify-center gap-2 rounded-lg bg-violet-600 px-4 text-sm font-medium text-white shadow-sm transition-all hover:bg-violet-700 active:scale-95"
                                                    >
                                                        <Check size={18} />
                                                        Confirmar
                                                    </button>
                                                </>
                                            ) : (
                                                <button
                                                    type="button"
                                                    onClick={() => onAdd(product.code)}
                                                    className="flex cursor-pointer items-center gap-2 rounded-lg bg-violet-100 px-4 py-2 text-sm font-medium text-violet-600 shadow-sm transition-all hover:bg-violet-200 active:scale-95"
                                                >
                                                    <Plus size={18} />
                                                    Agregar stock
                                                </button>
                                            )}

                                        </div>
                                    </div>
                                );
                            })}
                        </div>
                    </>
                )}

            </div>
        </div>
    );
}
