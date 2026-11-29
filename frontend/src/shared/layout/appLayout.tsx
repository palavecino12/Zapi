import { Outlet } from "react-router-dom";
import Navbar from "../components/Navbar";

export default function AppLayout() {



    return (
        <div className="flex h-dvh flex-col overflow-hidden">


            {/* Única zona desplazable */}
            <main className="min-h-0 flex-1 overflow-y-auto pb-20">
                <Outlet />
            </main>

            {/* Navbar */}
            <Navbar />

        </div>
    );
}