import { XCircle } from "lucide-react";
import { useNavigate } from "react-router-dom";
import { Button } from "../Button";

interface ErrorProps {
    text?: string
}

export const ErrorFeedback = ({ text = "Lo sentimos, intente de nuevo mas tarde" }: ErrorProps) => {

    const navigate = useNavigate()

    return (
        <div className="flex flex-col items-center justify-center h-dvh bg-red-500 text-white gap-10">

            <XCircle size={80} />

            <div className="flex flex-col items-center mx-10">
                <h1 className="text-3xl font-bold mt-4">
                    Ocurrió un error
                </h1>
                <p className="mt-2 text-center text-lg">
                    {text}
                </p>
            </div>

            <Button
                onClick={()=>navigate("/cart") }
                variant="blanco"
                size="none"
                className="mt-6 h-11 w-40 justify-center rounded-lg font-semibold text-red-500"
            >
                Inicio
            </Button>

        </div>
    );
};
