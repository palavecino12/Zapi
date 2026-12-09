import { Outlet } from "react-router-dom";
import Navbar from "../components/Navbar";

export default function AppLayout() {
    return (
        <div className="flex h-dvh flex-col overflow-hidden">

            <main className="min-h-0 flex-1 overflow-y-auto pb-20 md:pb-6 md:pt-24">
                <Outlet />
            </main>

            <Navbar />

        </div>
    );
}