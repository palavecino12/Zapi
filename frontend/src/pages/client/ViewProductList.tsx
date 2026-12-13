import { useCart } from "../../features/cart/hooks/useCart";
import { ProductList } from "../../features/products/components/ProductList";
import { Button } from "../../shared/components/Button";
import { useNavigate } from "react-router-dom";
import { useState } from "react";
import { ProductSearch } from "../../features/products/components/ProductSearch";
import { useGetProducts } from "../../features/products/hooks/useGetProducts";
import { InfoModal } from "../../shared/components/feedback/InfoModal";
import { ProductListSkeleton } from "../../features/products/components/ProductListSkeleton";
import { SOFT } from "../../shared/animations/transitions";
import { motion } from "framer-motion";
import { getProducts } from "../../features/products/services/productServices";
import { ProductListItem } from "../../features/products/components/ProductListItem";

export const ViewProductList = () => {

    //Carrito
    const { items, addItem, removeItem } = useCart();
    const navigate = useNavigate();

    const { products, loading, error } = useGetProducts(getProducts)

    //Para manejar el error de traer los productos.
    const [openModal, setOpenModal] = useState(false)
    const [prevError, setPrevError] = useState(error)
    if (error !== prevError) {
        setPrevError(error)
        if (error) setOpenModal(true)
    }

    //Almacenamos lo que ingresa el usuario
    const [productSearch, setProductSearch] = useState("")

    //Calculamos qué productos deben mostrarse utilizando el texto buscado.
    const filteredProducts = products.filter(product => {
        return product.name.toLowerCase().includes(productSearch.toLowerCase());
    });

    return (
        <>
            <div className="h-full flex flex-col overflow-hidden">
                {/* Buscador */}
                <main className="flex-1 flex flex-col min-h-0">
                    <div className="w-full px-2">
                        <ProductSearch setProductSearch={setProductSearch} />
                    </div>

                    {/* Lista de productos */}
                    <div className="flex-1 overflow-y-auto mt-2">
                        {loading ? (
                            <ProductListSkeleton />
                        ) : (
                            <motion.div initial={{ opacity: 0 }} animate={{ opacity: 1 }} transition={SOFT}>
                                <ProductList
                                    products={filteredProducts}
                                    renderItem={(product) => (
                                        <ProductListItem
                                            product={product}
                                            selected={items.some(item => item.id === product.id)}
                                            onAdd={addItem}
                                            onRemove={removeItem}
                                        />
                                    )}
                                />
                            </motion.div>
                        )}
                    </div>

                    {/* Boton para continuar */}
                    <div className="flex justify-center py-4 shrink-0 px-3">
                        <Button onClick={() => navigate("/cart")}>Continuar</Button>
                    </div>
                </main>
            </div>

            {/* Modal para advetir de un problema no mayor */}
            <InfoModal open={openModal} onAccept={() => setOpenModal(false)} >
                <h1>{error}</h1>
            </InfoModal>
        </>

    )
}