
import { useLocation, useNavigate } from "react-router-dom";
import { Sheet } from "../../shared/animations/Sheet";
import { CheckCircle2, AlertTriangle } from "lucide-react";
import type {
    ReviewStockDTO,
    ReviewStockResult,
} from "../../features/stock/types/reviewStockTypes";
import { Button } from "../../shared/components/Button";

export const ReviewStockResultPage = () => {
    const navigate = useNavigate();
    const location = useLocation();

    const state = location.state as { reviewStock?: ReviewStockDTO } | null;
    const reviewData = state?.reviewStock;

    if (!reviewData) {
        return (
            <div className="min-h-dvh flex flex-col items-center justify-center p-6 text-center">
                <AlertTriangle size={40} className="text-red-500 mb-4" />

                <h2 className="text-xl font-semibold">
                    No hay resultados disponibles
                </h2>

                <p className="text-gray-500 mt-2">
                    No se encontraron datos de una revisión de stock.
                </p>

                <Button
                    onClick={() => navigate(-1)}
                    variant="primario"
                    size="none"
                    className="mt-6 justify-center rounded-xl px-6 py-3 font-medium"
                >
                    Volver
                </Button>
            </div>
        );
    }

    const correctProducts = reviewData.results.filter(
        product => product.status === "correct"
    ).length;

    const incorrectProducts = reviewData.results.length - correctProducts;

    const renderProductResult = (item: ReviewStockResult) => {
        const isCorrect = item.status === "correct";

        return (
            <div
                key={item.product.code}
                className={`flex items-center justify-between gap-3 rounded-xl border p-4 ${
                    isCorrect
                        ? "border-green-200 bg-green-50"
                        : "border-red-200 bg-red-50"
                }`}
            >
                <div className="min-w-0 flex-1">
                    <p className="truncate font-medium text-gray-800">
                        {item.product.name}
                    </p>

                    <p
                        className={`mt-1 text-sm font-medium ${
                            isCorrect ? "text-green-700" : "text-red-700"
                        }`}
                    >
                        {item.status === "correct" && "Stock correcto"}

                        {item.status === "missing" &&
                            `Faltan ${item.difference} unidades`}

                        {item.status === "surplus" &&
                            `Sobran ${item.difference} unidades`}
                    </p>
                </div>

                <div className="shrink-0">
                    {isCorrect ? (
                        <CheckCircle2 size={26} className="text-green-600" />
                    ) : (
                        <AlertTriangle size={26} className="text-red-600" />
                    )}
                </div>
            </div>
        );
    };

    return (
        <Sheet onClosed={() => navigate("/admin/stock")} className="overflow-y-auto bg-gray-50">
            {(close) => (
            <main className="min-h-dvh bg-gray-50 px-4 py-6 sm:px-6 md:flex md:items-center md:justify-center md:p-8">

                <div className="mx-auto w-full max-w-xl md:max-w-4xl">

                    <div className="md:rounded-2xl md:border md:border-gray-200 md:bg-white md:p-8 md:shadow-lg">

                        {/* Encabezado */}
                        <header className="mb-6">
                            <h1 className="text-2xl font-bold text-gray-900">
                                Resultado de revisión
                            </h1>

                            <p className="mt-1 text-sm text-gray-500">
                                Resumen del inventario revisado.
                            </p>
                        </header>

                        {/* Resumen general */}
                        <section className="mb-6 rounded-2xl border border-gray-200 bg-white p-5 shadow-sm md:shadow-none">

                            <p className="mb-4 text-sm font-medium text-gray-900">
                                Productos revisados: {reviewData.results.length}
                            </p>

                            <div className="grid grid-cols-2 gap-3">

                                <div className="rounded-xl bg-green-50 p-3">
                                    <p className="text-sm text-green-700">
                                        Correctos
                                    </p>

                                    <p className="text-2xl font-bold text-green-700">
                                        {correctProducts}
                                    </p>
                                </div>

                                <div className="rounded-xl bg-red-50 p-3">
                                    <p className="text-sm text-red-700">
                                        Con diferencias
                                    </p>

                                    <p className="text-2xl font-bold text-red-700">
                                        {incorrectProducts}
                                    </p>
                                </div>

                            </div>
                        </section>

                        {/* Lista de productos */}
                        <section className="mb-6">

                            <h2 className="mb-3 font-semibold text-gray-800">
                                Detalle de productos
                            </h2>

                            <div className="flex flex-col gap-3 md:grid md:grid-cols-2 md:gap-4">
                                {reviewData.results.map(renderProductResult)}
                            </div>

                        </section>

                        {/* Aviso importante */}
                        <div className="mb-6 rounded-xl border border-amber-200 bg-amber-50 p-4">
                            <div className="flex gap-3">
                                <AlertTriangle
                                    size={22}
                                    className="shrink-0 text-amber-600"
                                />

                                <div>
                                    <p className="text-sm font-semibold text-amber-800">
                                        Información temporal
                                    </p>

                                    <p className="mt-1 text-sm text-amber-700">
                                        Estos resultados no serán almacenados.
                                        Una vez que presiones Aceptar, no podrás
                                        volver a consultar este resumen.
                                    </p>
                                </div>
                            </div>
                        </div>

                        {/* Botón aceptar */}
                        <div className="border-gray-200 md:flex md:justify-end md:border-t md:pt-5">
                            <Button
                                onClick={close}
                                variant="primario"
                                size="none"
                                className="w-full justify-center rounded-xl py-4 font-semibold md:w-48"
                            >
                                Aceptar
                            </Button>
                        </div>

                    </div>
                </div>
            </main>
            )}
        </Sheet>
    );
};
