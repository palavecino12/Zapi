import type { Period } from "../../statistics/types/statisticsTypes";

// Respuesta de POST /api/ai/statistics-insights
export interface AiInsight {
    period: Period;
    from: string; // YYYY-MM-DD, primer día del período
    to: string;   // YYYY-MM-DD, último día del período (inclusive)
    summary: string;
}
