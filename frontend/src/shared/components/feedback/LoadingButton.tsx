import { LoaderCircle } from "lucide-react";
import { Button, type ButtonProps } from "../Button";

type Props = ButtonProps & {
    loading: boolean;
    loadingText?: string;
};

export function LoadingButton({ loading, loadingText = "Cargando...", children, disabled, ...props }: Props) {
    return (
        <Button {...props} disabled={loading || disabled}>
            {loading ? (
                <>
                    <LoaderCircle className="h-4 w-4 animate-spin" />
                    {loadingText}
                </>
            ) : (
                children
            )}
        </Button>
    );
}
