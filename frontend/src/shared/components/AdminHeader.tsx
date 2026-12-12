
import { SlideText } from "../animations/SlideText";
import AdminUserMenu from "./AdminUserMenu";

type Props = {
    title?: string;
};

function AdminHeader({ title = "Administración" }: Props) {
    return (
        <header className="
            sticky top-0 z-40 w-full shrink-0
            border-b border-divider
            bg-white px-4 py-2.5
            md:hidden
        ">
            <div className="flex items-center justify-between gap-3">

                <h2 className="min-w-0 text-lg font-bold tracking-tight text-gray-800">
                    <SlideText text={title} />
                </h2>

                <AdminUserMenu />

            </div>
        </header>
    );
}

export default AdminHeader;
