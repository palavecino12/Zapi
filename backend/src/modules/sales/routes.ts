import { Router } from "express";
import { createCheckout, getStatistics, getSalesHistory } from "./controller";
import { validate } from "../../middlewares/validateZodSchema";
import { checkoutSchema } from "../../schemas/checkoutSchema";
import { authMiddleware } from "../../middlewares/authMiddleware";
import { adminMiddleware } from "../../middlewares/adminMiddleware";

const router = Router();

router.post("/checkout", validate(checkoutSchema), createCheckout);
router.get("/statistics", getStatistics);
router.get("/history", authMiddleware, adminMiddleware, getSalesHistory);

export default router;