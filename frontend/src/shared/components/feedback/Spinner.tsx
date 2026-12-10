
import { motion } from "framer-motion";

interface SpinnerProps {
    message?: string;
}

export const Spinner = ({
    message = "Cargando...",
}: SpinnerProps) => {
    return (
        <div className="flex flex-col items-center justify-center gap-4 py-8">
            <div className="relative flex h-12 w-12 items-center justify-center">
                <div className="absolute inset-0 rounded-full border-[4px] border-violet-100" />

                <motion.div
                    className="absolute inset-0 rounded-full border-[4px] border-transparent border-t-violet-600 border-r-violet-600"
                    animate={{ rotate: 360 }}
                    transition={{
                        duration: 0.9,
                        repeat: Infinity,
                        ease: "linear",
                    }}
                />

                <div className="h-2.5 w-2.5 rounded-full bg-violet-600" />
            </div>

            <p className="text-sm font-semibold tracking-wide text-gray-600">
                {message}
            </p>
        </div>
    );
};
