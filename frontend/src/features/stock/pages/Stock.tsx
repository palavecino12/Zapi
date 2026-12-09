
import { useState } from "react";
import { useNavigate } from "react-router-dom";

// Componentes
import { ProductSearch } from "../../products/components/ProductSearch";
import { StockItem } from "../components/StockItem";
import { ProductList } from "../../products/components/ProductList";
import { Spinner } from "../../../shared/components/feedback/Spinner";
import { ErrorModal } from "../../../shared/components/feedback/ErrorModal";
import { Loading } from "../../../shared/components/feedback/Loading";

// Hooks
import { useGetProducts } from "../../products/hooks/useGetProducts";
import { useAddStock } from "../hooks/useAddStock";
import AdminHeader from "../../../shared/components/AdminHeader";
import { getActiveProducts } from "../../products/services/productServices";
import { ClipboardCheck } from "lucide-react";

export function Stock() {

    const navigate = useNavigate();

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
            {addStockLoading && <Loading />}

            {/* Modales de error */}
            <ErrorModal
                error={productsError ? "Lo sentimos, no pudimos cargar los productos." : null}
            />
            <ErrorModal
                error={addStockError ? "Error al agregar stock al producto." : null}
            />

            {/* Contenedor principal */}
            <div className="relative flex h-full min-h-0 flex-col overflow-hidden bg-white md:bg-gray-50">

                {/* Encabezado */}
                <div className="shrink-0">
                    <AdminHeader title="Stocks" />
                </div>

                {/* Buscador y botón Revisar Stock */}
                <div className="mt-2 mb-2 flex w-full shrink-0 items-center justify-center gap-2 px-2 md:mx-auto md:mt-4 md:mb-5 md:max-w-7xl md:gap-3 md:px-6">

                    {/* Buscador */}
                    <div className="min-w-0 flex-1 md:w-full md:max-w-xl md:flex-none">
                        <ProductSearch setProductSearch={setProductSearch} />
                    </div>

                    {/* Botón Revisar Stock */}
                    <button
                        type="button"
                        className="fixed bottom-20 left-1/2 z-50 flex -translate-x-1/2 items-center justify-center gap-2 whitespace-nowrap rounded-xl bg-violet-600 px-16 py-3 text-white shadow-lg transition-all duration-200 active:scale-95 md:static md:ml-1 md:translate-x-0 md:shrink-0 md:cursor-pointer md:px-5 md:shadow-md md:hover:scale-105 md:hover:bg-violet-700 md:hover:shadow-lg"
                        onClick={() => navigate("/admin/review-stock")}
                    >
                        <ClipboardCheck className="h-6 w-6" />
                        <span>Revisar Stock</span>
                    </button>

                </div>

                {/* Área desplazable: productos */}
                <main className="min-h-0 flex-1 overflow-y-auto overscroll-contain">

                    {productsLoading ? (

                        <div className="flex h-full min-h-0 items-center justify-center">
                            <Spinner />
                        </div>

                    ) : productsError ? (

                        <div className="flex h-full min-h-0 items-center justify-center px-4">
                            <p className="text-center text-gray-500">
                                No se pudieron cargar los productos.
                            </p>
                        </div>

                    ) : (

                        <div className="mx-auto w-full pb-35 md:max-w-7xl md:px-4 md:pb-8">
                            <ProductList
                                products={filtered}
                                renderItem={(prod) => (
                                    <StockItem
                                        product={prod}
                                        isEditing={editingCode === prod.code}
                                        amount={amount}
                                        onAmountChange={setAmount}
                                        onAdd={() => handleAdd(prod.code)}
                                        onConfirm={() => handleConfirmAdd(prod.code)}
                                    />
                                )}
                            />
                        </div>

                    )}

                </main>

            </div>
        </>
    );
}
