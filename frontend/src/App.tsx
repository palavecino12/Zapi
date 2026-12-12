import { BrowserRouter, Navigate, Route, Routes } from "react-router-dom";

import "@fontsource/poppins/600.css";
import "@fontsource/poppins/700.css";

// Client
import Home from "./pages/client/Home";
import { ViewScan } from "./pages/client/ViewScan";
import { ViewCart } from "./pages/client/ViewCart";
import { ViewProductList } from "./pages/client/ViewProductList";

import ClientLayout from "./shared/layout/clientLayout";

// Admin
import AppLayout from "./shared/layout/appLayout";
import { Login } from "./pages/admin/Login";
import { Products } from "./pages/admin/Products";
import { Statistics } from "./pages/admin/Statistics";
import { Stock } from "./pages/admin/Stock";
import { AddProduct } from "./pages/admin/AddProduct";
import { ReviewStockResultPage } from "./pages/admin/ReviewStockResult";

// Feedback
import { SuccessFeedback } from "./shared/components/feedback/SuccessFeedback";
import { ErrorFeedback } from "./shared/components/feedback/ErrorFeedback";
import { Loading } from "./shared/components/feedback/Loading";

// Other
import Navbar from "./shared/components/Navbar";
import { NotFound } from "./shared/components/NotFound";
import { ProtectedRoute } from "./features/auth/components/ProtectedRoute";
import { SalesHistory } from "./pages/admin/SalesHistory";

function App() {
    return (
        <BrowserRouter>
            <Routes>

                {/* Cliente */}
                <Route path="/" element={<Home />} />
                <Route element={<ClientLayout />}>
                    <Route path="/cart" element={<ViewCart />} />
                    <Route path="/scan" element={<ViewScan />} />
                    <Route path="/list" element={<ViewProductList />} />
                </Route>

                {/* Feedback */}
                <Route path="/success" element={<SuccessFeedback />} />
                <Route path="/error" element={<ErrorFeedback />} />
                <Route path="/loading" element={<Loading />} />

                {/* Admin */}
                <Route path="/admin">

                    {/* Redirect */}
                    <Route index element={<Navigate to="login" replace />} />

                    {/* Login público */}
                    <Route path="login" element={<Login />} />

                    {/* Todas las rutas siguientes requieren ADMIN */}
                    <Route element={<ProtectedRoute />}>

                        {/* Admin pages with layout */}
                        <Route element={<AppLayout />}>
                            <Route path="products" element={<Products />} />
                            <Route path="statistics" element={<Statistics />} />
                            <Route path="stock" element={<Stock />} />
                            <Route path="sales-history" element={<SalesHistory />} />
                        </Route>

                        {/* Admin pages without layout */}
                        <Route path="add-product" element={<AddProduct />} />
                        <Route path="review-stock-result" element={<ReviewStockResultPage />} />

                    </Route>
                </Route>

                {/* Test */}
                <Route path="/test" element={<Navbar />} />

                {/* Not found */}
                <Route path="*" element={<NotFound />} />

            </Routes>
        </BrowserRouter>
    );
}

export default App;