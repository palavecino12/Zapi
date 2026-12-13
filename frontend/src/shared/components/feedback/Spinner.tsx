
import { Loader } from "lucide-react";

interface SpinnerProps {
    message?: string;
}

export const Spinner = ({
    message = "Cargando...",
}: SpinnerProps) => {
    return (
        <div className="flex flex-col items-center justify-center gap-4 py-8">
            <Loader
                className="h-10 w-10 animate-spin text-black"
                strokeWidth={2.5}
                style={{ animationDuration: "1.5s" }}
            />

            <p className="text-sm font-semibold tracking-wide text-black">
                {message}
            </p>
        </div>
    );
};
