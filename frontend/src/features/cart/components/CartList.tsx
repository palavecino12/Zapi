import { CartItem } from "./CartItem";
import { motion } from "framer-motion";
import type { CartItemType } from "../types/cartType";
import { CartEmpty } from "../components/CartEmpty";
import { ScanInstruction } from "../../scanner/components/ScanInstruction";

type Props = {
  carrito: CartItemType[];
  mode?: "Cart" | "Scan"
};

function CartList({ carrito, mode = "Cart" }: Props) {

  const total = carrito.reduce(
    (acumulador, producto) =>
      acumulador + (producto.price * producto.quantity),
    0
  );

  return (
    <div className="flex-1 w-full flex flex-col min-h-0 ">

      {/* Em caso de no haber productos mostramos un icono */}
      {carrito.length === 0 ? (
        <motion.div
          className="flex flex-1 flex-col justify-center"
          initial={{ opacity: 0, y: 24, scale: 0.9 }}
          animate={{ opacity: 1, y: 0, scale: 1 }}
          transition={{ type: "spring", stiffness: 220, damping: 20 }}
        >
          {mode === "Cart" ? <CartEmpty /> : <ScanInstruction />}
        </motion.div>
      ) : (
        // ...la lista queda igual
        <>
          {/* Lista de productos */}
          <div className="flex-1 overflow-y-auto flex flex-col">
            {carrito.map((producto) => (
              <CartItem key={producto.id} product={producto} />
            ))}

          </div>
          <p className=" border-y border-black/7 py-2 px-5 font-bold shadow-lg ">
            Total: ${total}
          </p>
        </>
      )}
    </div>
  );
}
export default CartList;