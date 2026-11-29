import { useCallback, useEffect, useRef, useState } from "react";
import { getStatisticsInsights } from "../services/aiService";
import type { Period } from "../../statistics/types/statisticsTypes";
import type { AiInsight } from "../types/aiTypes";

interface AiInsightsState {
    insight: AiInsight | null;
    loading: boolean;
    error: string | null;
}

const IDLE: AiInsightsState = { insight: null, loading: false, error: null };

// Consulta a la IA SOLO cuando se llama a askAi() (al tocar el botón), nunca automáticamente.
//
// Si el período cambia:
//  - se borra la respuesta (o el error) del período anterior, y
//  - se cancela la consulta en curso (AbortController).
// Además cada consulta tiene un número: si llega la respuesta de una consulta vieja, se descarta,
// así nunca pisa a la más nueva.
export const useAiInsights = (period: Period) => {
    const [state, setState] = useState<AiInsightsState>(IDLE);
    const [statePeriod, setStatePeriod] = useState<Period>(period);
    const controllerRef = useRef<AbortController | null>(null);
    const requestIdRef = useRef(0);

    // Cambió el filtro: se limpia el resultado anterior durante el render
    // (patrón recomendado por React para "resetear estado cuando cambia una prop").
    if (statePeriod !== period) {
        setStatePeriod(period);
        setState(IDLE);
    }

    // Al cambiar de período (o al salir de la pantalla) se cancela la consulta pendiente
    // y se invalida su número, para que su respuesta no se muestre.
    useEffect(() => {
        // Copias locales de los refs (es un contador y un controller, no nodos del DOM).
        const controllers = controllerRef;
        const requestIds = requestIdRef;
        return () => {
            controllers.current?.abort();
            controllers.current = null;
            requestIds.current++;
        };
    }, [period]);

    const askAi = useCallback(async () => {
        controllerRef.current?.abort();
        const controller = new AbortController();
        controllerRef.current = controller;
        const requestId = ++requestIdRef.current;

        setState({ insight: null, loading: true, error: null });

        try {
            const insight = await getStatisticsInsights(period, controller.signal);
            if (requestId !== requestIdRef.current) return;
            setState({ insight, loading: false, error: null });

        } catch (error) {
            if (requestId !== requestIdRef.current || controller.signal.aborted) return;

            const message = error instanceof Error
                ? error.message
                : "No se pudo consultar a la IA";

            setState({ insight: null, loading: false, error: message });
        }
    }, [period]);

    return { ...state, askAi };
};
