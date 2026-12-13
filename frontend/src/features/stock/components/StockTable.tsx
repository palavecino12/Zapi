
import { Check, Plus, ClipboardCheck } from "lucide-react";
import { useState } from "react";
import { AnimatePresence, motion } from "framer-motion";

import { Reveal } from "../../../shared/animations/Reveal";
import { SlideText } from "../../../shared/animations/SlideText";
import { QUICK, SOFT } from "../../../shared/animations/transitions";

import { ProductSearch } from "../../products/components/ProductSearch";
import { StockItem } from "./StockItem";
import { ReviewStockItem } from "./ReviewStockItem";
import type { Product } from "../../products/types/productType";
import { StockTableSkeleton } from "./StockTableSkeleton";
import { Button } from "../../../shared/components/Button";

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
    isReviewing: boolean;
    reviewAmounts: Record<number, string>;
    reviewCount: number;
    onReviewAmountChange: (id: number, value: string) => void;
    onStartReview: () => void;
    onCancelReview: () => void;
    onSubmitReview: () => void;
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
    isReviewing,
    reviewAmounts,
    reviewCount,
    onReviewAmountChange,
    onStartReview,
    onCancelReview,
    onSubmitReview,
}: StockTableProps) {

    // Pide confirmación antes de descartar cantidades ya cargadas.
    const [confirmingCancel, setConfirmingCancel] = useState(false);

    const handleCancel = () => {
        if (reviewCount > 0) {
            setConfirmingCancel(true);
            return;
        }
        onCancelReview();
    };

    const handleDiscard = () => {
        setConfirmingCancel(false);
        onCancelReview();
    };

    // Enter pasa al campo del producto siguiente.
    const focusNext = (input: HTMLInputElement) => {
        const inputs = Array.from(
            document.querySelectorAll<HTMLInputElement>("[data-review-input]")
        );
        inputs[inputs.indexOf(input) + 1]?.focus();
    };

    const mode = !isReviewing ? "idle" : confirmingCancel ? "confirm" : "review";

    const message = hasError
        ? "No se pudieron cargar los productos."
        : products.length === 0
            ? "No se encontraron productos."
            : null;

    return (
        <div className="flex h-full min-h-0 flex-col md:overflow-hidden md:rounded-2xl md:border md:border-divider md:bg-white md:shadow-sm">

            {/* Buscador y botón */}
            <div className="flex shrink-0 items-center justify-between gap-2 px-3 py-3 md:gap-4 md:border-b md:border-divider md:px-12 md:py-4 md:h-20">

                <div className="min-w-0 flex-1 md:max-w-md">
                    <ProductSearch setProductSearch={onSearch} />
                </div>

                {/* Mobile: el botón va junto al buscador, como en desktop */}
                {!isReviewing && (
                    <Button
                        onClick={onStartReview}
                        disabled={loading || hasError}
                        variant="primario"
                        size="none"
                        className="h-11 shrink-0 justify-center rounded-xl px-3.5 text-sm font-semibold shadow-sm md:hidden"
                    >
                        <ClipboardCheck size={19} />
                        Revisar
                    </Button>
                )}

                {/* Acciones: desktop */}
                <Reveal className="hidden shrink-0 items-center md:flex">
                    <AnimatePresence mode="wait" initial={false}>
                    <motion.div
                        key={mode}
                        className="flex items-center gap-3"
                        initial={{ opacity: 0, x: 12 }}
                        animate={{ opacity: 1, x: 0 }}
                        exit={{ opacity: 0, x: -8 }}
                        transition={QUICK}
                    >

                    {!isReviewing ? (
                        <Button
                            onClick={onStartReview}
                            disabled={loading || hasError}
                            variant="primario"
                            size="md"
                            className="shadow-md"
                        >
                            <ClipboardCheck size={21} />
                            Revisar Stock
                        </Button>
                    ) : confirmingCancel ? (
                        <>
                            <span className="text-sm font-medium text-gray-800">
                                ¿Descartar lo cargado?
                            </span>
                            <Button
                                onClick={() => setConfirmingCancel(false)}
                                variant="secundario"
                                size="md"
                            >
                                Seguir revisando
                            </Button>
                            <Button
                                onClick={handleDiscard}
                                variant="peligro"
                                size="md"
                            >
                                Descartar
                            </Button>
                        </>
                    ) : (
                        <>
                            <span className="text-sm text-gray-500">
                                {reviewCount} {reviewCount === 1 ? "producto cargado" : "productos cargados"}
                            </span>
                            <Button
                                onClick={handleCancel}
                                variant="secundario"
                                size="md"
                            >
                                Cancelar
                            </Button>
                            <Button
                                onClick={onSubmitReview}
                                disabled={reviewCount === 0}
                                variant="primario"
                                size="md"
                                className="shadow-md"
                            >
                                <Check size={18} />
                                Aceptar revisión
                            </Button>
                        </>
                    )}

                    </motion.div>
                    </AnimatePresence>
                </Reveal>

            </div>

            {/* Barra de la revisión: mobile (flota sobre el menú) */}
            {!loading && !hasError && (
                <div className="absolute bottom-2 left-0 z-40 w-full px-3 md:hidden">
                    <AnimatePresence initial={false}>
                    {isReviewing && (
                    <motion.div
                        initial={{ opacity: 0, y: 24 }}
                        animate={{ opacity: 1, y: 0 }}
                        exit={{ opacity: 0, y: 24 }}
                        transition={QUICK}
                    >
                        <div className="mx-auto w-full max-w-md rounded-2xl border border-gray-200 bg-white p-3 shadow-lg">
                            <p className="mb-2 text-center text-sm text-gray-500">
                                {confirmingCancel
                                    ? "¿Descartar lo cargado?"
                                    : `${reviewCount} ${reviewCount === 1 ? "producto cargado" : "productos cargados"}`}
                            </p>

                            {confirmingCancel ? (
                                <div className="flex gap-3">
                                    <Button
                                        onClick={() => setConfirmingCancel(false)}
                                        variant="secundario"
                                        size="mitad"
                                    >
                                        Seguir revisando
                                    </Button>
                                    <Button
                                        onClick={handleDiscard}
                                        variant="peligro"
                                        size="mitad"
                                    >
                                        Descartar
                                    </Button>
                                </div>
                            ) : (
                                <div className="flex gap-3">
                                    <Button
                                        onClick={handleCancel}
                                        variant="secundario"
                                        size="mitad"
                                    >
                                        Cancelar
                                    </Button>
                                    <Button
                                        onClick={onSubmitReview}
                                        disabled={reviewCount === 0}
                                        variant="primario"
                                        size="mitad"
                                    >
                                        Aceptar
                                    </Button>
                                </div>
                            )}
                        </div>
                    </motion.div>
                    )}
                    </AnimatePresence>
                </div>
            )}

            {/* Encabezados de columnas: desktop */}
            <div className={`${COLUMNS} hidden shrink-0 border-b border-divider py-3 text-sm font-medium text-gray-500 md:grid`}>
                <span><SlideText id="col-1" text="Producto" /></span>
                <span><SlideText id="col-2" text="Stock actual" /></span>
                <span><SlideText id="col-3" text={isReviewing ? "Stock físico" : "Acciones"} /></span>
            </div>

            {/* Productos */}
            <div className={`min-h-0 flex-1 overflow-y-auto overscroll-contain px-3 md:px-0 md:pb-0 md:[scrollbar-gutter:stable] ${isReviewing ? "pb-36" : "pb-3"}`}>
                <div className="max-md:overflow-hidden max-md:rounded-2xl max-md:border max-md:border-divider max-md:bg-white">

                {loading ? (
                    <StockTableSkeleton count={8} />
                ) : message ? (
                    <p className="py-12 text-center text-sm text-gray-500">
                        {message}
                    </p>
                ) : (
                    <Reveal>
                        {/* MOBILE */}
                        <AnimatePresence mode="wait" initial={false}>
                        <motion.ul
                            key={isReviewing ? "review" : "stock"}
                            className="divide-y divide-divider md:hidden"
                            initial={{ opacity: 0, y: 10 }}
                            animate={{ opacity: 1, y: 0 }}
                            exit={{ opacity: 0 }}
                            transition={QUICK}
                        >
                            {products.map((product) =>
                                isReviewing ? (
                                    <ReviewStockItem
                                        key={product.id}
                                        product={product}
                                        amount={reviewAmounts[product.id] ?? ""}
                                        onAmountChange={(value) => onReviewAmountChange(product.id, value)}
                                        onEnter={focusNext}
                                    />
                                ) : (
                                    <StockItem
                                        key={product.id}
                                        product={product}
                                        isEditing={editingCode === product.code}
                                        amount={amount}
                                        onAmountChange={onAmountChange}
                                        onAdd={() => onAdd(product.code)}
                                        onConfirm={() => onConfirm(product.code)}
                                    />
                                )
                            )}
                        </motion.ul>
                        </AnimatePresence>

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
                                        <AnimatePresence mode="wait" initial={false}>
                                        <motion.div
                                            key={isReviewing ? "review" : "stock"}
                                            className="flex items-center gap-3"
                                            initial={{ opacity: 0, x: 14 }}
                                            animate={{ opacity: 1, x: 0 }}
                                            exit={{ opacity: 0, transition: QUICK }}
                                            transition={SOFT}
                                        >

                                            {isReviewing ? (
                                                <input
                                                    type="number"
                                                    inputMode="numeric"
                                                    min={0}
                                                    data-review-input
                                                    placeholder="Cantidad contada"
                                                    value={reviewAmounts[product.id] ?? ""}
                                                    onChange={(e) =>
                                                        onReviewAmountChange(product.id, e.target.value)
                                                    }
                                                    onKeyDown={(e) => {
                                                        if (e.key === "Enter") focusNext(e.currentTarget);
                                                    }}
                                                    aria-label={`Stock físico de ${product.name}`}
                                                    className="h-10 w-full rounded-lg border border-violet-200 bg-violet-50 px-3 text-center font-semibold text-violet-700 outline-none transition-colors focus:border-violet-600 focus:bg-white"
                                                />
                                            ) : isEditing ? (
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

                                                    <Button
                                                        onClick={() => onConfirm(product.code)}
                                                        variant="primario"
                                                        size="sm"
                                                        className="h-10"
                                                    >
                                                        <Check size={18} />
                                                        Confirmar
                                                    </Button>
                                                </>
                                            ) : (
                                                <Button
                                                    onClick={() => onAdd(product.code)}
                                                    variant="suave"
                                                    size="sm"
                                                >
                                                    <Plus size={18} />
                                                    Agregar stock
                                                </Button>
                                            )}

                                        </motion.div>
                                        </AnimatePresence>
                                    </div>
                                );
                            })}
                        </div>
                    </Reveal>
                )}
                </div>

            </div>
        </div>
    );
}
