import { CreditCard } from "lucide-react";
import CartList from "../../features/cart/components/CartList";
import { useCart } from "../../features/cart/hooks/useCart";
import { Button } from "../../shared/components/Button";
import { CameraView } from "../../features/scanner/components/CameraView";
import { useCheckout } from "../../features/sales/hooks/useCheckout";
import { Loading } from "../../shared/components/feedback/Loading";
import { ErrorModal } from "../../shared/components/feedback/ErrorModal";

export const ViewScan = () => {

  const { items, addItem } = useCart();
  const { checkout, loading, error } = useCheckout()

  const handlePay = async () => {

    //Solo pasamos los atributos que necesita el service
    const cartItems = items.map(item => {
      return {
        productId: item.id,
        quantity: item.quantity
      }
    })
    const url = await checkout(cartItems)
    if (url) window.location.href = url
  }

  return (
    <>
      {/* Componente loading */}
      {loading && <Loading />}

      <div className="h-full flex flex-col overflow-hidden">

        {/* Cámara */}
        <div className="w-full flex justify-center p-4">
          <div className="w-full max-w-md rounded-2xl overflow-hidden border-white/10 shadow-[0_0_40px_color-mix(in_srgb,var(--color-orange)_8%,transparent)]">
            <CameraView mode="client" onScanProduct={addItem}/>
          </div>
        </div>

        {/* Cárrito */}
        <CartList carrito={items} mode="Scan" />

        {items.length !== 0 && (
          <div className="w-full flex flex-col items-center gap-3 py-4 shrink-0 px-3">
            <Button onClick={handlePay} className="flex items-center justify-center gap-2 w-full">
              <CreditCard />Pagar
            </Button>
          </div>

        )}
      </div>
      
      {/* Modal para advetir de un problema no mayor */}
      <ErrorModal error={error} />
    </>

  );


};
