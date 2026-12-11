//Servicios de los pagos encargados de comunicarse con la API del backend
import { authFetch } from "../../../shared/services/authFetch";
import type { PaymentItem, SaleHistoryDay } from "../types/salesType";

const apiUrl = import.meta.env.VITE_API_URL
if (!apiUrl) {
    console.error("La variable de entorno VITE_API_URL no está definida");
}

//Service para pasar los productos del carrito al back
export const createCheckout = async (cart: PaymentItem[]) => {
    const url = `${apiUrl}/sales/checkout`

    const response = await fetch(url, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ cart })
    });

    if (!response.ok) {
        const errorResponse = await response.json()
        throw new Error(errorResponse.message || "Error desconocido al crear pago")//retornamos el mensaje de error que creo el back
    }

    const data: { url: string } = await response.json();

    return data
}


// Service para obtener las ventas de un día (YYYY-MM-DD).
export const getSalesHistory = async (date: string, signal?: AbortSignal): Promise<SaleHistoryDay> => {
    const url = `${apiUrl}/sales/history?date=${encodeURIComponent(date)}`;

    const response = await authFetch(url, { signal });

    if (!response.ok) {
        const errorResponse = await response.json();
        throw new Error(errorResponse.message || "Error al obtener el historial de ventas");
    }

    const data: SaleHistoryDay = await response.json();

    return data;
};