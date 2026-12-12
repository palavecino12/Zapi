
import { SlideText } from "../animations/SlideText";
import AdminUserMenu from "./AdminUserMenu";

type Props = {
    title?: string;
};

function AdminHeader({ title = "Administración" }: Props) {
    return (
        <header className="
            sticky top-0 z-40 mb-3 w-full shrink-0
            border-b-2 border-violet-200
            bg-white px-4 py-4 shadow-sm
            md:hidden
        ">
            <div className="grid grid-cols-[1fr_auto_1fr] items-center">

                <div />

                <h2 className="text-center text-xl font-bold tracking-tight text-violet-600">
                    <SlideText text={title} />
                </h2>

                <AdminUserMenu />

            </div>
        </header>
    );
}

export default AdminHeader;
