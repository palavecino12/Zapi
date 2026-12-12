
import { LoaderCircle } from "lucide-react";
import { Button } from "../Button";

type Props = {
    loading: boolean;
    loadingText?: string;
    children: React.ReactNode;
    disabled?: boolean;
    className?: string;
    type?: "button" | "submit" | "reset";
};

export function LoadingButton({
    loading,
    loadingText = "Cargando...",
    children,
    disabled,
    className,
    type = "button",
}: Props) {
    return (
        <Button
            type={type}
            disabled={loading || disabled}
            className={className}
        >
            {loading ? (
                <span className="flex items-center justify-center gap-2">
                    <LoaderCircle className="h-4 w-4 animate-spin" />
                    {loadingText}
                </span>
            ) : (
                children
            )}
        </Button>
    );
}
