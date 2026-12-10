import { useState } from "react";
import { useNavigate } from "react-router-dom";

// Componentes
import { ConfirmModal } from "../../../shared/components/feedback/ConfirmModal";
import { EditProductModal } from "../components/EditProductModal";
import { ErrorModal } from "../../../shared/components/feedback/ErrorModal";
import { Loading } from "../../../shared/components/feedback/Loading";
import AdminHeader from "../../../shared/components/AdminHeader";

// Hooks y tipos
import { useGetProducts } from "../hooks/useGetProducts";
import type { updateProductDTO } from "../types/productType";
import { getAllProducts } from "../services/productServices";
import { useUpdateProduct } from "../hooks/useUpdateProduct";
import { useHideProduct } from "../hooks/useHideProduct";
import { ProductTable } from "../components/ProductTable";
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

                {/* Desktop: ruta */}
                <div className="mx-auto hidden w-full max-w-7xl shrink-0 px-6 pt-5 pb-4 md:block">
                    <h1 className="text-xl font-semibold text-gray-400">
                        Panel Administrador / <span className="text-gray-800">Productos</span>
                    </h1>
                </div>

                {/* Productos */}
                <main className="mx-auto min-h-0 w-full max-w-7xl flex-1 md:px-6 md:pb-6">
                    <ProductTable
                        products={filteredProducts}
                        loading={productsLoading}
                        hasError={!!productsError}
                        showInactive={showInactive}
                        onSearch={setProductSearch}
                        onToggleInactive={() => setShowInactive(prev => !prev)}
                        onAdd={() => navigate("/admin/add-product")}
                        onEdit={handleEdit}
                        onHide={handleHide}
                        onActivate={handleActivate}
                    />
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