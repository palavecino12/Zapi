
import type { ReactNode } from "react";
import type { Product } from "../types/productType";

// Componente genérico para listar productos.
interface ProductListProps {
    products: Product[];
    renderItem: (product: Product) => ReactNode;
    emptyMessage?: string;
}

export const ProductList = ({
    products,
    renderItem,
    emptyMessage = "No se encontraron productos."
}: ProductListProps) => {
    return (
        <div className="grid w-full grid-cols-1 gap-2 md:grid-cols-2 md:gap-4 lg:grid-cols-3 2xl:grid-cols-4">
            {products.length > 0 ? (
                products.map((product) => (
                    <div key={product.id} className="min-w-0">
                        {renderItem(product)}
                    </div>
                ))
            ) : (
                <p className="col-span-full py-8 text-center text-sm text-gray-500">
                    {emptyMessage}
                </p>
            )}
        </div>
    );
};
