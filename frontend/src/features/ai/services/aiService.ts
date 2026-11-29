//Servicio del módulo de IA (solo ADMIN). La API key de Gemini vive únicamente en el backend.
import { authFetch } from "../../../shared/services/authFetch";
import type { Period } from "../../statistics/types/statisticsTypes";
import type { AiInsight } from "../types/aiTypes";

const apiUrl = import.meta.env.VITE_API_URL;
if (!apiUrl) {
    throw new Error("La variable de entorno VITE_API_URL no está definida");
}

const aiUrl = `${apiUrl.replace(/\/$/, "")}/ai`;

// Pide a la IA un resumen con consejos para el período elegido.
// Solo se manda el período: las cifras las calcula el backend.
export const getStatisticsInsights = async (period: Period, signal?: AbortSignal): Promise<AiInsight> => {
    const query = new URLSearchParams({ period }).toString();

    const response = await authFetch(`${aiUrl}/statistics-insights?${query}`, {
        method: "POST",
        signal,
    });

    if (!response.ok) {
        const errorResponse = await response.json().catch(() => ({}));
        throw new Error(errorResponse.message || "No se pudo consultar a la IA");
    }

    return response.json() as Promise<AiInsight>;
};
