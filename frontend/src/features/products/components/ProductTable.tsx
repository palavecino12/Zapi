import { Reveal } from "../../../shared/animations/Reveal";
import { SlideText } from "../../../shared/animations/SlideText";
import { EyeOff, Pencil, Plus, RotateCcw } from "lucide-react";
import { motion } from "framer-motion";
import { SOFT } from "../../../shared/animations/transitions";
import { ProductSearch } from "./ProductSearch";
import type { Product, updateProductDTO } from "../types/productType";
import { ProductTableSkeleton } from "./ProductTableSkeleton";
import { Button } from "../../../shared/components/Button";

// Columnas en desktop: las comparten los títulos y las filas.
const COLUMNS = "md:grid md:grid-cols-[minmax(0,1fr)_10rem_16rem] md:gap-4 md:px-12";
// En mobile los botones muestran solo el icono; en desktop, icono y texto.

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
                    <Button
                        onClick={onToggleInactive}
                        aria-label={showInactive ? "Ver visibles" : "Ver ocultos"}
                        aria-pressed={showInactive}
                        variant={showInactive ? "primario" : "suave"}
                        size="none"
                        className="h-12 min-w-12 justify-center rounded-xl shadow-sm hover:shadow-md max-md:hidden md:px-4 md:text-sm md:font-medium"
                    >
                        <EyeOff size={21} />
                        <span className="hidden md:inline">
                            <SlideText text={showInactive ? "Ver visibles" : "Ver ocultos"} />
                        </span>
                    </Button>

                    {/* En mobile es un botón flotante */}
                    <Button
                        onClick={onAdd}
                        aria-label="Agregar producto"
                        variant="primario"
                        size="none"
                        className="absolute bottom-2 right-6 z-50 justify-center rounded-full p-4 shadow-lg md:static md:h-12 md:rounded-xl md:px-5 md:py-0 md:text-sm md:font-medium md:shadow-md"
                    >
                        <Plus size={22} />
                        <span className="hidden md:inline">Agregar producto</span>
                    </Button>
                </Reveal>
            </div>

            {/* Mobile: selector de productos visibles u ocultos */}
            <div className="mx-3 mb-3 grid shrink-0 grid-cols-2 rounded-xl bg-gray-200/70 p-1 md:hidden">
                {[false, true].map((hidden) => {
                    const active = showInactive === hidden;

                    return (
                        <Button
                            key={String(hidden)}
                            aria-pressed={active}
                            onClick={() => !active && onToggleInactive()}
                            variant="libre"
                            size="none"
                            className={`relative h-9 justify-center text-sm font-semibold ${active ? "text-violet-700" : "text-gray-500"}`}
                        >
                            {active && (
                                <motion.span
                                    layoutId="visibility-pill"
                                    transition={SOFT}
                                    className="absolute inset-0 rounded-lg bg-white shadow-sm"
                                />
                            )}
                            <span className="relative">{hidden ? "Ocultos" : "Visibles"}</span>
                        </Button>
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
                                    <Button
                                        onClick={() => onActivate(product.code)}
                                        aria-label={`Restaurar ${product.name}`}
                                        variant="suave"
                                        size="accion"
                                    >
                                        <RotateCcw size={20} />
                                        <span className="hidden md:inline">Restaurar</span>
                                    </Button>
                                ) : (
                                    <>
                                        <Button
                                            onClick={() => onEdit(product.code, {
                                                name: product.name,
                                                price: product.price
                                            })}
                                            aria-label={`Editar ${product.name}`}
                                            variant="suave"
                                            size="accion"
                                        >
                                            <Pencil size={20} />
                                            <span className="hidden md:inline">Editar</span>
                                        </Button>
                                        <Button
                                            onClick={() => onHide(product.code)}
                                            aria-label={`Ocultar ${product.name}`}
                                            variant="peligroSuave"
                                            size="accion"
                                        >
                                            <EyeOff size={20} />
                                            <span className="hidden md:inline">Ocultar</span>
                                        </Button>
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