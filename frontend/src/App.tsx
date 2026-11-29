
import { BrowserRouter, Navigate, Route, Routes } from "react-router-dom";
import { useEffect } from "react";

import AOS from "aos";
import "aos/dist/aos.css";

import "@fontsource/poppins/600.css";
import "@fontsource/poppins/700.css";

// Client
import Home from "./shared/components/Home";
import { ViewScan } from "./features/scanner/pages/ViewScan";
import { ViewCart } from "./features/cart/pages/ViewCart";
import { ViewProductList } from "./features/products/pages/ViewProductList";

// Admin
import AppLayout from "./shared/layout/appLayout";
import { Login } from "./features/auth/pages/Login";
import { Products } from "./features/products/pages/Products";
import { Statistics } from "./features/statistics/pages/Statistics";
import { Stock } from "./features/stock/pages/Stock";
import { AddProduct } from "./features/products/pages/AddProduct";
import { ReviewStock } from "./features/stock/pages/ReviewStock";
import { ReviewStockResultPage } from "./features/stock/pages/ReviewStockResult";

// Feedback
import { SuccessFeedback } from "./shared/components/feedback/SuccessFeedback";
import { ErrorFeedback } from "./shared/components/feedback/ErrorFeedback";
import { Loading } from "./shared/components/feedback/Loading";

// Other
import Navbar from "./shared/components/Navbar";
import { NotFound } from "./shared/components/NotFound";
import { ProtectedRoute } from "./features/auth/components/ProtectedRoute";
import { SalesHistory } from "./features/sales/pages/SalesHistory";

function App() {
    useEffect(() => {
        AOS.init({
            duration: 800,
            once: true,
        });
    }, []);

    return (
        <BrowserRouter>
            <Routes>

                {/* Cliente */}
                <Route path="/" element={<Home />} />
                <Route path="/cart" element={<ViewCart />} />
                <Route path="/scan" element={<ViewScan />} />
                <Route path="/list" element={<ViewProductList />} />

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
                        <Route path="review-stock" element={<ReviewStock />} />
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
