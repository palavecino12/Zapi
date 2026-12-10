import { EyeOff, Pencil, Plus, RotateCcw } from "lucide-react";
import { ProductSearch } from "./ProductSearch";
import { Spinner } from "../../../shared/components/feedback/Spinner";
import type { Product, updateProductDTO } from "../types/productType";

// Columnas en desktop: las comparten los títulos y las filas.
const COLUMNS = "md:grid md:grid-cols-[minmax(0,1fr)_10rem_16rem] md:gap-4 md:px-12";
// En mobile los botones muestran solo el icono; en desktop, icono y texto.
const BUTTON = "flex cursor-pointer items-center gap-2 rounded-xl p-2 shadow-sm transition-all duration-200 hover:shadow-md active:scale-95 active:text-white md:rounded-lg md:px-3 md:text-sm md:font-medium";
const VIOLET = "bg-violet-100 text-violet-600 hover:bg-violet-200 active:bg-violet-600";
const RED = "bg-red-100 text-red-600 hover:bg-red-200 active:bg-red-600";

interface ProductTableProps {
    products: Product[];
    loading: boolean;
    hasError: boolean;
    showInactive: boolean;
    onSearch: React.Dispatch<React.SetStateAction<string>>;
    onToggleInactive: () => void;
    onAdd: () => void;
    onEdit: (code: string, product: updateProductDTO) => void;
    onHide: (code: string) => void;
    onActivate: (code: string) => void;
}

export const ProductTable = ({
    products,
    loading,
    hasError,
    showInactive,
    onSearch,
    onToggleInactive,
    onAdd,
    onEdit,
    onHide,
    onActivate
}: ProductTableProps) => {

    const message = hasError
        ? "No se pudieron cargar los productos."
        : products.length === 0
            ? "No se encontraron productos."
            : null;

    return (
        <div className="flex h-full min-h-0 flex-col md:overflow-hidden md:rounded-2xl md:border md:border-divider md:bg-white md:shadow-sm">

            {/* Buscador y botones */}
            <div className="flex shrink-0 items-center justify-between gap-2 p-2 md:gap-4 md:border-b md:border-divider md:px-12 md:py-4">
                <div className="min-w-0 flex-1 md:max-w-md">
                    <ProductSearch setProductSearch={onSearch} />
                </div>

                <div className="flex shrink-0 gap-3">
                    <button
                        type="button"
                        onClick={onToggleInactive}
                        aria-label={showInactive ? "Ver visibles" : "Ver ocultos"}
                        aria-pressed={showInactive}
                        className={`flex h-12 min-w-12 cursor-pointer items-center justify-center gap-2 rounded-xl shadow-sm transition-all duration-200 hover:shadow-md md:px-4 md:text-sm md:font-medium ${
                            showInactive ? "bg-violet-600 text-white" : "bg-violet-100 text-violet-600"
                        }`}
                    >
                        <EyeOff size={21} />
                        <span className="hidden md:inline">
                            {showInactive ? "Ver visibles" : "Ver ocultos"}
                        </span>
                    </button>

                    {/* En mobile es un botón flotante */}
                    <button
                        type="button"
                        onClick={onAdd}
                        aria-label="Agregar producto"
                        className="fixed bottom-20 right-6 z-50 flex cursor-pointer items-center justify-center gap-2 rounded-full bg-violet-600 p-4 text-white shadow-lg transition-all hover:bg-violet-700 active:scale-95 md:static md:h-12 md:rounded-xl md:px-5 md:py-0 md:text-sm md:font-medium md:shadow-md"
                    >
                        <Plus size={22} />
                        <span className="hidden md:inline">Agregar producto</span>
                    </button>
                </div>
            </div>

            {/* Aviso informativo */}
            {!showInactive && !loading && !hasError && (
                <p className="mx-2 mb-2 shrink-0 rounded-xl bg-gray-100 px-3 py-2 text-center text-sm text-gray-500 md:m-0 md:rounded-none md:border-b md:border-divider md:px-12">
                    Estos son los productos que ven tus clientes. Los ocultos y los que no tienen stock no aparecen.
                </p>
            )}

            {/* Nombres de columnas (solo desktop) */}
            <div className={`${COLUMNS} hidden shrink-0 overflow-hidden border-b border-divider py-3 text-sm font-medium text-gray-500 [scrollbar-gutter:stable]`}>
                <span>Producto</span>
                <span>Precio</span>
                <span>Acciones</span>
            </div>

            {/* Productos: lo único que se desplaza */}
            <div className="min-h-0 flex-1 overflow-y-auto overscroll-contain px-2 pb-35 [scrollbar-gutter:stable] md:px-0 md:pb-0">
                {loading ? (
                    <div className="flex justify-center py-12">
                        <Spinner />
                    </div>
                ) : message ? (
                    <p className="py-12 text-center text-sm text-gray-500">{message}</p>
                ) : (
                    products.map((product) => (
                        <div
                            key={product.id}
                            className={`${COLUMNS} mb-2 flex items-center gap-2 rounded-xl border border-divider bg-white p-2 shadow-md md:mb-0 md:rounded-none md:border-x-0 md:border-t-0 md:py-3 md:shadow-none md:last:border-b-0 md:hover:bg-gray-50`}
                        >
                            <span className="min-w-0 flex-1 break-words text-base font-semibold text-gray-800 md:font-medium">
                                {product.name}
                            </span>
                            <span className="shrink-0 text-base font-bold text-violet-600 md:font-semibold md:text-gray-800">
                                ${product.price.toLocaleString()}
                            </span>

                            <div className="flex shrink-0 gap-1 md:gap-3">
                                {showInactive ? (
                                    <button
                                        type="button"
                                        onClick={() => onActivate(product.code)}
                                        aria-label={`Restaurar ${product.name}`}
                                        className={`${BUTTON} ${VIOLET}`}
                                    >
                                        <RotateCcw size={20} />
                                        <span className="hidden md:inline">Restaurar</span>
                                    </button>
                                ) : (
                                    <>
                                        <button
                                            type="button"
                                            onClick={() => onEdit(product.code, {
                                                name: product.name,
                                                price: product.price
                                            })}
                                            aria-label={`Editar ${product.name}`}
                                            className={`${BUTTON} ${VIOLET}`}
                                        >
                                            <Pencil size={20} />
                                            <span className="hidden md:inline">Editar</span>
                                        </button>
                                        <button
                                            type="button"
                                            onClick={() => onHide(product.code)}
                                            aria-label={`Ocultar ${product.name}`}
                                            className={`${BUTTON} ${RED}`}
                                        >
                                            <EyeOff size={20} />
                                            <span className="hidden md:inline">Ocultar</span>
                                        </button>
                                    </>
                                )}
                            </div>
                        </div>
                    ))
                )}
            </div>
        </div>
    );
};