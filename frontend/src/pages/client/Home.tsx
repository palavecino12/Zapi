import { useEffect } from "react";
import { useNavigate } from "react-router-dom";
import { motion, useAnimate } from "framer-motion";
import { circleTransition } from "../../shared/utils/circleTransition";

const springIn = { type: "spring", stiffness: 280, damping: 20 } as const;
const springOut = { type: "spring", stiffness: 300, damping: 22 } as const;

export default function Home() {
  const navigate = useNavigate();
  const [scope, animate] = useAnimate();

  useEffect(() => {
    const controls = animate([
      // Aparece API y el grupo se mueve al centro
      ["[data-group]", { x: 0 }, { ...springIn, at: 0.3 }],
      ["[data-text]", { opacity: 1, x: 115 }, { ...springIn, at: 0.3 }],

      // Pausa de 1.2s leyendo "ZAPI", después vuelve a quedar solo la Z
      ["[data-group]", { x: 65 }, { ...springOut, at: "+1.2" }],
      ["[data-text]", { opacity: 0, x: 0 }, { ...springOut, at: "<" }],
    ]);

    const timer = setTimeout(() => circleTransition(() => navigate("/cart")), 2600);

    return () => {
      controls.stop();
      clearTimeout(timer);
    };
  }, [animate, navigate]);

  return (
    <div
      ref={scope}
      className="w-full h-dvh bg-violet-600 flex items-center justify-center overflow-hidden"
    >
      <motion.div
        data-group
        initial={{ x: 65 }}
        className="relative w-[260px] h-32"
      >
        {/* Texto API */}
        <motion.div
          data-text
          initial={{ x: 0, opacity: 0 }}
          className="absolute left-0 top-1/2 -translate-y-1/2 z-0 flex items-center h-full text-white text-6xl font-semibold tracking-[-0.06em] font-[Poppins] select-none"
        >
          API
        </motion.div>

        {/* Logo (reemplaza data-aos="zoom-in") */}
        <motion.div
          initial={{ opacity: 0, scale: 0.6 }}
          animate={{ opacity: 1, scale: 1 }}
          transition={{ duration: 0.4 }}
          className="absolute left-0 z-10 w-32 h-32"
        >
          <img
            src="/logo.png"
            className="w-full h-full object-contain select-none"
            alt="Logo"
          />
        </motion.div>
      </motion.div>
    </div>
  );
}