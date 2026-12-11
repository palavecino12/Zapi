const TIME_ZONE = "America/Argentina/Mendoza";

// Obtiene la fecha YYYY-MM-DD en Argentina.
export const getDateKey = (date: Date) => {
    const parts = new Intl.DateTimeFormat("en-US", {
        timeZone: TIME_ZONE,
        year: "numeric",
        month: "2-digit",
        day: "2-digit",
    }).formatToParts(date);

    const year = parts.find(part => part.type === "year")!.value;
    const month = parts.find(part => part.type === "month")!.value;
    const day = parts.find(part => part.type === "day")!.value;

    return `${year}-${month}-${day}`;
};

// Devuelve Hoy, Ayer o la fecha completa.
export const formatDateLabel = (date: string) => {
    const today = getDateKey(new Date());

    const yesterdayDate = new Date(`${today}T00:00:00Z`);
    yesterdayDate.setUTCDate(yesterdayDate.getUTCDate() - 1);

    const yesterday = yesterdayDate.toISOString().slice(0, 10);

    if (date === today) return "Hoy";
    if (date === yesterday) return "Ayer";

    return new Intl.DateTimeFormat("es-AR", {
        day: "numeric",
        month: "long",
        year: "numeric",
        timeZone: TIME_ZONE,
    }).format(new Date(`${date}T12:00:00Z`));
};

// Formatea importes en pesos argentinos.
export const formatCurrency = (amount: number | string) => {
    return new Intl.NumberFormat("es-AR", {
        style: "currency",
        currency: "ARS",
        maximumFractionDigits: 2,
    }).format(Number(amount));
};

// Formatea la hora de una venta.
export const formatTime = (date: string) => {
    return new Intl.DateTimeFormat("es-AR", {
        hour: "2-digit",
        minute: "2-digit",
        hour12: false,
        timeZone: TIME_ZONE,
    }).format(new Date(date));
};

export const getTodayKey = () => getDateKey(new Date());

export const toDateKey = (year: number, month: number, day: number) =>
    `${year}-${String(month).padStart(2, "0")}-${String(day).padStart(2, "0")}`;

// Suma o resta días a un YYYY-MM-DD (en UTC, sin problemas de zona horaria).
export const shiftDateKey = (date: string, days: number) => {
    const d = new Date(`${date}T00:00:00Z`);
    d.setUTCDate(d.getUTCDate() + days);
    return d.toISOString().slice(0, 10);
};

// Valida formato y que la fecha exista (rechaza 2026-02-30).
export const isValidDateKey = (value: string) => {
    if (!/^\d{4}-\d{2}-\d{2}$/.test(value)) return false;
    const d = new Date(`${value}T00:00:00Z`);
    return !Number.isNaN(d.getTime()) && d.toISOString().slice(0, 10) === value;
};

// Etiqueta corta para el navegador: Hoy, Ayer o "vie 11 dic".
export const formatDateShort = (date: string) => {
    const today = getTodayKey();

    if (date === today) return "Hoy";
    if (date === shiftDateKey(today, -1)) return "Ayer";

    const sameYear = date.slice(0, 4) === today.slice(0, 4);

    return new Intl.DateTimeFormat("es-AR", {
        weekday: "short",
        day: "numeric",
        month: "short",
        ...(sameYear ? {} : { year: "numeric" }),
        timeZone: "UTC",
    }).format(new Date(`${date}T12:00:00Z`));
};

const PAYMENT_METHODS: Record<string, string> = {
    account_money: "Dinero en cuenta",
    credit_card: "Tarjeta de crédito",
    debit_card: "Tarjeta de débito",
    bank_transfer: "Transferencia",
};

export const formatPaymentMethod = (method: string | null) =>
    method ? (PAYMENT_METHODS[method] ?? method) : "—";