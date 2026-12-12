
import { useState } from "react";

// Componentes
import { ErrorModal } from "../../../shared/components/feedback/ErrorModal";
import { Loading } from "../../../shared/components/feedback/Loading";
import AdminHeader from "../../../shared/components/AdminHeader";
import { StockTable } from "../components/StockTable";

// Hooks
import { useGetProducts } from "../../products/hooks/useGetProducts";
import { useAddStock } from "../hooks/useAddStock";
import { useStockReviewForm } from "../hooks/useStockReviewForm";
import { getActiveProducts } from "../../products/services/productServices";

export function Stock() {

    // Custom hooks
    const {
        products,
        error: productsError,
        loading: productsLoading,
        refreshProducts
    } = useGetProducts(getActiveProducts);

    const {
        addProductStock,
        error: addStockError,
        loading: addStockLoading
    } = useAddStock();

    // LISTA DE PRODUCTOS

    const [productSearch, setProductSearch] = useState("");

    const filtered = products
        .filter((product) =>
            product.name.toLowerCase().includes(productSearch.trim().toLowerCase())
        )
        .sort((a, b) => a.stock - b.stock);

    // REVISIÓN DE STOCK (se hace sobre la misma lista, en mobile y desktop)

    const review = useStockReviewForm(products);
    const [isReviewing, setIsReviewing] = useState(false);

    const handleStartReview = () => {
        setEditingCode(null);
        review.reset();
        setIsReviewing(true);
    };

    const handleCancelReview = () => {
        review.reset();
        setIsReviewing(false);
    };

    // SUMA DE STOCK

    const [editingCode, setEditingCode] = useState<string | null>(null);
    const [amount, setAmount] = useState("");

    const handleAdd = (code: string) => {
        setEditingCode(code);
        setAmount("");
    };

    const handleConfirmAdd = async (code: string) => {
        const quantity = Number(amount);

        if (!Number.isInteger(quantity) || quantity <= 0) return;

        try {
            const response = await addProductStock(code, quantity);

            if (response) {
                setEditingCode(null);
                setAmount("");
                refreshProducts();
            }

        } catch (error) {
            console.error("Error al agregar stock:", error);
        }
    };

    return (
        <>
            {/* Feedback de carga */}
            {(addStockLoading || review.reviewLoading) && <Loading />}

            {/* Modales de error */}
            <ErrorModal
                error={productsError ? "Lo sentimos, no pudimos cargar los productos." : null}
            />

            <ErrorModal
                error={addStockError ? "Error al agregar stock al producto." : null}
            />

            <ErrorModal
                error={
                    review.reviewError
                        ? "Lo sentimos, no pudimos completar la revisión de stock."
                        : review.validationError
                }
            />

            {/* Contenedor principal */}
            <div className="relative flex h-full min-h-0 flex-col overflow-hidden bg-white md:bg-gray-50">

                {/* Encabezado */}
                <div className="shrink-0">
                    <AdminHeader title={isReviewing ? "Revisión de stock" : "Stocks"} />
                </div>

                {/* Ruta: desktop */}
                <div className="mx-auto hidden w-full max-w-7xl shrink-0 px-6 pt-5 pb-4 md:block">
                    <h1 className="text-xl font-semibold text-gray-400">
                        Panel Administrador / <span className="text-gray-800">{isReviewing ? "Revisión de stock" : "Stock"}</span>
                    </h1>
                </div>

                {/* Tabla de stock */}
                <main className="mx-auto min-h-0 w-full max-w-7xl flex-1 md:px-6 md:pb-6">
                    <StockTable
                        products={filtered}
                        loading={productsLoading}
                        hasError={!!productsError}
                        onSearch={setProductSearch}
                        editingCode={editingCode}
                        amount={amount}
                        onAmountChange={setAmount}
                        onAdd={handleAdd}
                        onConfirm={handleConfirmAdd}
                        isReviewing={isReviewing}
                        reviewAmounts={review.amounts}
                        reviewCount={review.loadedCount}
                        onReviewAmountChange={review.setAmount}
                        onStartReview={handleStartReview}
                        onCancelReview={handleCancelReview}
                        onSubmitReview={review.submit}
                    />
                </main>

            </div>
        </>
    );
}
