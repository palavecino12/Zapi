
import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { EyeOff, Plus } from "lucide-react";

// Componentes
import { ProductSearch } from "../components/ProductSearch";
import { AdminProductItem } from "../components/AdminProductItem";
import { ConfirmModal } from "../../../shared/components/feedback/ConfirmModal";
import { EditProductModal } from "../components/EditProductModal";
import { Spinner } from "../../../shared/components/feedback/Spinner";
import { ErrorModal } from "../../../shared/components/feedback/ErrorModal";
import { Loading } from "../../../shared/components/feedback/Loading";
import AdminHeader from "../../../shared/components/AdminHeader";

// Hooks y tipos
import { useGetProducts } from "../hooks/useGetProducts";
import type { updateProductDTO } from "../types/productType";
import { getAllProducts } from "../services/productServices";
import { useUpdateProduct } from "../hooks/useUpdateProduct";
import { useHideProduct } from "../hooks/useHideProduct";
import { ProductList } from "../components/ProductList";
import { InactiveProductItem } from "../components/InactiveProductItem";
import { useRestoreProduct } from "../hooks/useRestoreProduct";

export function Products() {

    const navigate = useNavigate();

    // Custom hooks
    const {
        products,
        error: productsError,
        loading: productsLoading,
        refreshProducts
    } = useGetProducts(getAllProducts);

    const { hideProduct, error: hideError, loading: hideLoading } = useHideProduct();
    const { editProduct, error: updateError, loading: updateLoading } = useUpdateProduct();
    const { restoreProduct, error: restoreError, loading: restoreLoading } = useRestoreProduct();

    // LISTA DE PRODUCTOS

    const [showInactive, setShowInactive] = useState(false);
    const [productSearch, setProductSearch] = useState("");

    const filteredProducts = products.filter((product) =>
        product.name.toLowerCase().includes(productSearch.toLowerCase()) &&
        (showInactive ? !product.isActive : product.isActive)
    );

    // OCULTAR UN PRODUCTO

    const [productToHide, setProductToHide] = useState<string | null>(null);

    const productPendingHide = products.find(
        (p) => p.code === productToHide
    );

    const handleHide = (code: string) => {
        setProductToHide(code);
    };

    const confirmHide = async () => {
        if (productToHide !== null) {
            try {
                const response = await hideProduct(productToHide);

                if (response) {
                    refreshProducts();
                }

            } catch (error) {
                console.log(error);
            }
        }

        setProductToHide(null);
    };

    // REACTIVAR UN PRODUCTO

    const [productToRestore, setProductToRestore] = useState<string | null>(null);

    const productPendingRestore = products.find(
        (p) => p.code === productToRestore
    );

    const handleActivate = (code: string) => {
        setProductToRestore(code);
    };

    const confirmRestore = async () => {
        if (productToRestore !== null) {
            try {
                await restoreProduct(productToRestore);
                refreshProducts();

            } catch (error) {
                console.error("Error al reactivar el producto:", error);
            }
        }

        setProductToRestore(null);
    };

    // EDITAR UN PRODUCTO

    const [productToEdit, setProductToEdit] = useState<updateProductDTO | null>(null);
    const [codeToEdit, setCodeToEdit] = useState<string | null>(null);

    const handleEdit = (code: string, product: updateProductDTO) => {
        setProductToEdit(product);
        setCodeToEdit(code);
    };

    const confirmEdit = async (data: updateProductDTO) => {
        if (!codeToEdit) return;

        try {
            await editProduct(codeToEdit, data);

            setProductToEdit(null);
            setCodeToEdit(null);

            refreshProducts();

        } catch (error) {
            console.error("Error al editar el producto:", error);
        }
    };

    const handleCloseEdit = () => {
        setProductToEdit(null);
        setCodeToEdit(null);
    };

    return (
        <>
            {/* Feedback de carga y errores */}
            {updateLoading && <Loading />}
            {hideLoading && <Loading />}
            {restoreLoading && <Loading />}

            {/* Modales de error */}
            <ErrorModal error={productsError ? "Lo sentimos, no pudimos cargar los productos." : null} />
            <ErrorModal error={updateError ? "Error al actualizar el producto." : null} />
            <ErrorModal error={hideError ? "Error al ocultar el producto." : null} />
            <ErrorModal error={restoreError ? "Error al reactivar el producto." : null} />

            {/* Contenedor principal */}
            <div className="relative flex h-full min-h-0 flex-col overflow-hidden bg-white">

                {/* Encabezado fijo */}
                <div className="shrink-0">
                    <AdminHeader title="Mis Productos" />
                </div>

                {/* Buscador y filtro fijos */}
                <div className="mb-2 flex w-full shrink-0 items-center gap-2 px-2">

                    <div className="min-w-0 flex-1">
                        <ProductSearch setProductSearch={setProductSearch} />
                    </div>

                    <button
                        type="button"
                        onClick={() => setShowInactive(prev => !prev)}
                        title={showInactive ? "Ocultar productos inactivos" : "Mostrar productos inactivos"}
                        aria-label={showInactive ? "Ocultar productos inactivos" : "Mostrar productos inactivos"}
                        aria-pressed={showInactive}
                        className={`flex h-12 w-12 shrink-0 self-center items-center justify-center rounded-xl shadow-sm transition-colors ${showInactive
                                ? "bg-violet-600 text-white"
                                : "bg-violet-100 text-violet-600 hover:bg-violet-200"
                            }`}
                    >
                        <EyeOff size={21} />
                    </button>
                </div>

                {/* Aviso fijo: solo en la vista de activos */}
                {!showInactive && !productsLoading && !productsError && (
                    <p className="mx-2 mb-2 shrink-0 rounded-xl bg-gray-100 px-3 py-2 text-center text-sm text-gray-600">
                        Estos son los productos que ven tus clientes. Los ocultos y los que no tienen stock no aparecen.
                    </p>
                )}

                {/* Área desplazable: solamente productos */}
                <main className="min-h-0 flex-1 overflow-y-auto overscroll-contain">

                    {/* Muestra el contenido según el estado de la petición */}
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

                        <div className="pb-35">
                            <ProductList
                                products={filteredProducts}
                                renderItem={(product) => (
                                    showInactive ? (
                                        <InactiveProductItem
                                            product={product}
                                            onActivate={handleActivate}
                                        />
                                    ) : (
                                        <AdminProductItem
                                            product={product}
                                            onEdit={handleEdit}
                                            onDelete={handleHide}
                                        />
                                    )
                                )}
                            />
                        </div>

                    )}

                </main>

                {/* Botón para agregar productos */}
                <button
                    className="fixed bottom-20 right-6 z-50 flex items-center justify-center rounded-full bg-violet-600 p-4 text-white shadow-lg transition-all hover:bg-violet-700 active:scale-95"
                    onClick={() => navigate("/admin/add-product")}
                    aria-label="Agregar producto"
                >
                    <Plus className="h-6 w-6" />
                </button>

                {/* Modal para confirmar si ocultar */}
                <ConfirmModal
                    open={!!productPendingHide}
                    productName={productPendingHide?.name ?? ""}
                    action="hide"
                    onConfirm={confirmHide}
                    onCancel={() => setProductToHide(null)}
                />

                {/* Modal para confirmar si restaurar */}
                <ConfirmModal
                    open={!!productPendingRestore}
                    productName={productPendingRestore?.name ?? ""}
                    action="restore"
                    onConfirm={confirmRestore}
                    onCancel={() => setProductToRestore(null)}
                />

                {/* Modal de edición */}
                {productToEdit && (
                    <EditProductModal
                        product={productToEdit}
                        open={true}
                        onClose={handleCloseEdit}
                        onConfirm={confirmEdit}
                    />
                )}

            </div>
        </>
    );
}
