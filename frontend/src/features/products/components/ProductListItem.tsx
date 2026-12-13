import type { Product } from "../types/productType";
import { Button } from "../../../shared/components/Button";

type ProductListItemProps = {
    product: Product;
    selected: boolean;
    onAdd: (product: Product) => void;
    onRemove: (id: number) => void;
};

export const ProductListItem = ({
    product,
    onAdd,
    onRemove,
    selected,
}: ProductListItemProps) => {
    return (
        <div className="px-2 py-1">
            <div className="flex flex-row items-center gap-2 rounded-xl border border-gray-200 bg-white p-2 shadow-md">

                {/* Nombre del producto */}
                <h2 className="min-w-0 flex-1 truncate text-base font-semibold text-gray-800">
                    {product.name}
                </h2>

                {/* Precio del producto */}
                <div className="w-16 shrink-0 text-left">
                    <p className="text-base font-bold text-violet-600">
                        ${product.price.toLocaleString()}
                    </p>
                </div>

                {/* Botón añadir o quitar */}
                <Button
                    onClick={() =>
                        selected
                            ? onRemove(product.id)
                            : onAdd(product)
                    }
                    variant={selected ? "peligroSuave" : "suave"}
                    size="none"
                    className="h-10 w-[76px] shrink-0 justify-center rounded-xl text-sm font-semibold"
                >
                    {selected ? "Quitar" : "Añadir"}
                </Button>

            </div>
        </div>
    );
};
