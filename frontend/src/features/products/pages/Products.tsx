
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
            <div className="relative flex h-full min-h-0 flex-col overflow-hidden bg-white md:bg-gray-50">

                {/* Encabezado */}
                <div className="shrink-0">
                    <AdminHeader title="Mis Productos" />
                </div>

                {/* Buscador, filtro y botón de agregar */}
                <div className="mt-2 mb-2 flex w-full shrink-0 items-center justify-center gap-2 px-2 md:mx-auto md:mt-4 md:mb-5 md:max-w-7xl md:gap-3 md:px-6">

                    {/* Buscador */}
                    <div className="min-w-0 flex-1 md:w-full md:max-w-xl md:flex-none">
                        <ProductSearch setProductSearch={setProductSearch} />
                    </div>

                    {/* Mostrar / ocultar inactivos */}
                    <button
                        type="button"
                        onClick={() => setShowInactive(prev => !prev)}
                        title={showInactive ? "Ocultar productos inactivos" : "Mostrar productos inactivos"}
                        aria-label={showInactive ? "Ocultar productos inactivos" : "Mostrar productos inactivos"}
                        aria-pressed={showInactive}
                        className={`flex h-12 w-12 shrink-0 self-center items-center justify-center rounded-xl shadow-sm transition-all duration-200 md:h-11 md:w-11 md:cursor-pointer md:hover:scale-105 md:hover:shadow-md ${
    showInactive
        ? "bg-violet-600 text-white md:hover:bg-violet-700"
        : "bg-violet-100 text-violet-600 md:hover:bg-violet-200"
}`}
                    >
                        <EyeOff size={21} />
                    </button>

                    {/* Agregar producto */}
                    <button
                        type="button"
                        className="fixed bottom-20 right-6 z-50 flex items-center justify-center rounded-full bg-violet-600 p-4 text-white shadow-lg transition-all hover:bg-violet-700 active:scale-95 md:static md:ml-1 md:shrink-0 md:gap-2 md:rounded-xl md:px-5 md:py-3 md:shadow-md"
                        onClick={() => navigate("/admin/add-product")}
                        aria-label="Agregar producto"
                    >
                        <Plus className="h-6 w-6" />
                        <span className="hidden md:inline">
                            Agregar producto
                        </span>
                    </button>
                </div>

                {/* Aviso informativo */}
                {!showInactive && !productsLoading && !productsError && (
                    <p className="mx-2 mb-2 shrink-0 rounded-xl bg-gray-100 px-3 py-2 text-center text-sm text-gray-600 md:mx-auto md:mb-5 md:max-w-7xl md:px-6 md:text-left">
                        Estos son los productos que ven tus clientes. Los ocultos y los que no tienen stock no aparecen.
                    </p>
                )}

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
