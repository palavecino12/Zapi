import { useState } from "react";
import { useNavigate } from "react-router-dom";

import type { Product } from "../../products/types/productType";
import { useReviewStock } from "./useReviewStock";

// Lógica de la revisión de stock.
export const useStockReviewForm = (products: Product[]) => {

    const navigate = useNavigate();
    const { reviewProducts, error: reviewError, loading: reviewLoading } = useReviewStock();

    // Cantidades físicas ingresadas, por id de producto.
    const [amounts, setAmounts] = useState<Record<number, string>>({});
    const [validationError, setValidationError] = useState<string | null>(null);

    const loadedCount = Object.values(amounts).filter((value) => value.trim() !== "").length;

    const setAmount = (id: number, value: string) => {
        setAmounts((prev) => ({ ...prev, [id]: value }));
        setValidationError(null);
    };

    const reset = () => {
        setAmounts({});
        setValidationError(null);
    };

    const submit = async () => {

        // Solo los productos que tienen una cantidad ingresada.
        const reviewedProducts = products
            .filter((product) => (amounts[product.id] ?? "").trim() !== "")
            .map((product) => ({
                code: product.code,
                physicalStock: Number(amounts[product.id]),
            }));

        if (reviewedProducts.length === 0) {
            setValidationError("Debes ingresar el stock físico de al menos un producto.");
            return;
        }

        const hasInvalidStock = reviewedProducts.some(
            (product) => !Number.isInteger(product.physicalStock) || product.physicalStock < 0
        );

        if (hasInvalidStock) {
            setValidationError("El stock debe ser un número entero igual o mayor a cero.");
            return;
        }

        const result = await reviewProducts({ products: reviewedProducts });

        if (result) {
            navigate("/admin/review-stock-result", { state: { reviewStock: result } });
        }
    };

    return { amounts, setAmount, loadedCount, reset, submit, validationError, reviewError, reviewLoading };
};
