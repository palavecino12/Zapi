import { Reveal } from "../../../shared/animations/Reveal";
import { SlideText } from "../../../shared/animations/SlideText";
import { EyeOff, Pencil, Plus, RotateCcw } from "lucide-react";
import { motion } from "framer-motion";
import { SOFT } from "../../../shared/animations/transitions";
import { ProductSearch } from "./ProductSearch";
import type { Product, updateProductDTO } from "../types/productType";
import { ProductTableSkeleton } from "./ProductTableSkeleton";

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
            <div className="flex shrink-0 items-center justify-between px-3 py-3 md:gap-4 md:border-b md:border-divider md:px-12 md:py-4 md:h-20">
                <div className="min-w-0 flex-1 md:max-w-md">
                    <ProductSearch setProductSearch={onSearch} />
                </div>

                <Reveal desktopOnly className="flex shrink-0 md:gap-3">
                    <button
                        type="button"
                        onClick={onToggleInactive}
                        aria-label={showInactive ? "Ver visibles" : "Ver ocultos"}
                        aria-pressed={showInactive}
                        className={`hidden h-12 min-w-12 cursor-pointer items-center justify-center md:flex gap-2 rounded-xl shadow-sm transition-all duration-200 hover:shadow-md md:px-4 md:text-sm md:font-medium ${showInactive ? "bg-violet-600 text-white" : "bg-violet-100 text-violet-600"
                            }`}
                    >
                        <EyeOff size={21} />
                        <span className="hidden md:inline">
                            <SlideText text={showInactive ? "Ver visibles" : "Ver ocultos"} />
                        </span>
                    </button>

                    {/* En mobile es un botón flotante */}
                    <button
                        type="button"
                        onClick={onAdd}
                        aria-label="Agregar producto"
                        className="absolute bottom-2 right-6 z-50 flex cursor-pointer items-center justify-center gap-2 rounded-full bg-violet-600 p-4 text-white shadow-lg transition-all hover:bg-violet-700 active:scale-95 md:static md:h-12 md:rounded-xl md:px-5 md:py-0 md:text-sm md:font-medium md:shadow-md"
                    >
                        <Plus size={22} />
                        <span className="hidden md:inline">Agregar producto</span>
                    </button>
                </Reveal>
            </div>

            {/* Mobile: selector de productos visibles u ocultos */}
            <div className="mx-3 mb-3 grid shrink-0 grid-cols-2 rounded-xl bg-gray-200/70 p-1 md:hidden">
                {[false, true].map((hidden) => {
                    const active = showInactive === hidden;

                    return (
                        <button
                            key={String(hidden)}
                            type="button"
                            aria-pressed={active}
                            onClick={() => !active && onToggleInactive()}
                            className={`relative h-9 text-sm font-semibold transition-colors ${active ? "text-violet-700" : "text-gray-500"}`}
                        >
                            {active && (
                                <motion.span
                                    layoutId="visibility-pill"
                                    transition={SOFT}
                                    className="absolute inset-0 rounded-lg bg-white shadow-sm"
                                />
                            )}
                            <span className="relative">{hidden ? "Ocultos" : "Visibles"}</span>
                        </button>
                    );
                })}
            </div>

            {/* Nombres de columnas (solo desktop) */}
            <div className={`${COLUMNS} hidden shrink-0 overflow-hidden border-b border-divider py-3 text-sm font-medium text-gray-500 [scrollbar-gutter:stable]`}>
                <span><SlideText id="col-1" text="Producto" /></span>
                <span><SlideText id="col-2" text="Precio" /></span>
                <span><SlideText id="col-3" text="Acciones" /></span>
            </div>

            {/* Productos: lo único que se desplaza */}
            <div className="min-h-0 flex-1 overflow-y-auto overscroll-contain px-3 pb-24 md:px-0 md:pb-0 md:[scrollbar-gutter:stable]">
                <div className="max-md:overflow-hidden max-md:rounded-2xl max-md:border max-md:border-divider max-md:bg-white">
                {loading ? (
                    <ProductTableSkeleton count={8} />
                ) : message ? (
                    <p className="py-12 text-center text-sm text-gray-500">{message}</p>
                ) : (
                    <Reveal key={showInactive ? "hidden" : "visible"}>
                    {products.map((product) => (
                        <div
                            key={product.id}
                            className={`${COLUMNS} flex items-center gap-3 border-b border-divider bg-white px-4 py-3 last:border-b-0 md:hover:bg-gray-50`}
                        >
                            {/* En mobile el precio va debajo del nombre */}
                            <div className="min-w-0 flex-1 md:contents">
                            <span className="block min-w-0 break-words text-base font-medium text-gray-800">
                                {product.name}
                            </span>
                            <span className="block shrink-0 text-sm font-semibold text-violet-600 md:text-base md:text-gray-800">
                                ${product.price.toLocaleString()}
                            </span>
                            </div>

                            <div className="flex shrink-0 gap-2 md:gap-3">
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
                    ))}
                    </Reveal>
                )}
                </div>
            </div>
        </div>
    );
};