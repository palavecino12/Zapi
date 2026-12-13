import { Trash2 } from "lucide-react";
import { useState } from "react";
import { motion } from "framer-motion";
import { useCart } from "../hooks/useCart";
import type { CartItemType } from "../types/cartType";
import { Button } from "../../../shared/components/Button";

type CartItemProps = {
    product: CartItemType;
};

export const CartItem = ({ product }: CartItemProps) => {
    const { removeItem, updateQuantity } = useCart();
    const [isRemoving, setIsRemoving] = useState(false);

    const handleRemove = () => {
        if (isRemoving) return;
        setIsRemoving(true);
    };

    return (
        <motion.div
            initial={{ opacity: 0, x: -100, scale: 0.95 }}
            animate={
                isRemoving
                    ? { opacity: 0, x: 300, scale: 0.95 }
                    : { opacity: 1, x: 0, scale: 1 }
            }
            transition={{ type: "spring", stiffness: 220, damping: 22 }}
            onAnimationComplete={() => {
                // Eliminar recién cuando terminó la animación de salida
                if (isRemoving) removeItem(product.id);
            }}
            className="w-screen px-2 py-1"
        >
            <div className="w-full rounded-xl border border-gray-200 bg-white p-2 shadow-md">

                <div className="flex items-center gap-2">

                    {/* Información del producto */}
                    <div className="flex min-w-0 flex-1 flex-col">
                        <h2 className="truncate text-base font-semibold text-gray-800">
                            {product.name}
                        </h2>

                        <p className="text-base font-bold text-violet-600">
                            ${(product.price * product.quantity).toLocaleString()}
                        </p>
                    </div>

                    {/* Contador de unidades */}
                    <div className="flex shrink-0 items-center gap-1">

                        {/* Disminuir */}
                        <Button
                            onClick={() => updateQuantity(product.id, "decrement")}
                            aria-label="Disminuir cantidad"
                            variant="neutro"
                            size="icono"
                            className="rounded-xl"
                        >
                            <span className="text-lg font-semibold">−</span>
                        </Button>

                        {/* Cantidad */}
                        <p className="min-w-[24px] text-center text-base font-semibold text-gray-800">
                            {product.quantity}
                        </p>

                        {/* Aumentar */}
                        <Button
                            onClick={() => updateQuantity(product.id, "increment")}
                            aria-label="Aumentar cantidad"
                            variant="suave"
                            size="icono"
                            className="rounded-xl"
                        >
                            <span className="text-lg font-semibold">+</span>
                        </Button>

                    </div>

                    {/* Eliminar producto */}
                    <Button
                        onClick={handleRemove}
                        aria-label={`Eliminar ${product.name} del carrito`}
                        variant="peligroSuave"
                        size="icono"
                        className="rounded-xl"
                    >
                        <Trash2 size={22} strokeWidth={1.8} />
                    </Button>

                </div>
            </div>
        </motion.div>
    );
};