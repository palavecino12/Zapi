import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { motion, useAnimate } from "framer-motion";

import { Imput } from "../../shared/components/Imput";
import { ErrorModal } from "../../shared/components/feedback/ErrorModal";

import { useLogin } from "../../features/auth/hooks/useLogin";
import { circleTransition } from "../../shared/utils/circleTransition";
import { LoadingButton } from "../../shared/components/feedback/LoadingButton";

const springIn = { type: "spring", stiffness: 280, damping: 20 } as const;
const springCard = { type: "spring", stiffness: 140, damping: 20 } as const;

export function Login() {
  const navigate = useNavigate();

  const { loginUser, loading, error } = useLogin();

  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");

  // Controla cuándo aparece el formulario
  const [showForm, setShowForm] = useState(false);
  const [scope, animate] = useAnimate();

  useEffect(() => {
    // 1) El logo aparece con zoom
    // 2) "API" sale de atrás y el grupo se centra formando "ZAPI"
    const controls = animate([
      ["[data-logo]", { opacity: 1, scale: 1 }, { duration: 0.4, at: 0 }],
      ["[data-group]", { x: 0 }, { ...springIn, at: 0.5 }],
      ["[data-text]", { opacity: 1, x: 115 }, { ...springIn, at: 0.5 }],
    ]);

    // 3) Cuando termina el wordmark, aparece el formulario
    const timer = setTimeout(() => setShowForm(true), 1500);

    return () => {
      controls.stop();
      clearTimeout(timer);
    };
  }, [animate]);

  const handleSubmit = async (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault();

    try {
      await loginUser({ username, password });

      circleTransition(() => navigate("/admin/statistics"));

    } catch {
      // El ErrorModal se encarga de mostrar el error.
    }
  };

  return (
    <>
      <ErrorModal
        error={error ? "No se pudo iniciar sesión. Verificá tus credenciales." : null}
      />

      <div
        ref={scope}
        className="relative flex min-h-dvh w-full flex-col items-center justify-center overflow-hidden bg-linear-to-br from-violet-600 via-violet-700 to-violet-800 px-6 py-10 sm:px-8"
      >

        {/* Decoración del fondo */}
        <div className="pointer-events-none absolute -right-16 -top-16 h-56 w-56 rounded-full bg-white/10" />
        <div className="pointer-events-none absolute -bottom-24 -left-16 h-64 w-64 rounded-full bg-white/5" />

        <div className="relative z-10 w-full max-w-sm">

          {/* Logo + wordmark animado.
              layout="position" hace que se deslice suave hacia arriba
              cuando aparece el formulario y cambia la altura del contenido. */}
          <motion.header
            layout="position"
            transition={springCard}
            className="mb-5 flex justify-center"
          >
            <motion.div
              data-group
              initial={{ x: 65 }}
              className="relative h-32 w-[260px]"
            >
              {/* Texto API */}
              <motion.div
                data-text
                initial={{ x: 0, opacity: 0 }}
                className="absolute left-0 top-1/2 z-0 flex h-full -translate-y-1/2 items-center font-[Poppins] text-6xl font-semibold tracking-[-0.06em] text-white select-none"
              >
                API
              </motion.div>

              {/* Logo */}
              <motion.div
                data-logo
                initial={{ opacity: 0, scale: 0.6 }}
                className="absolute left-0 z-10 h-32 w-32"
              >
                <img
                  src="/logo.png"
                  alt="Logo de Zapi"
                  className="h-full w-full object-contain select-none"
                />
              </motion.div>
            </motion.div>
          </motion.header>

          {/* Tarjeta del formulario: sube desde abajo */}
          {showForm && (
            <motion.div
              initial={{ y: 400, opacity: 0 }}
              animate={{ y: 0, opacity: 1 }}
              transition={springCard}
              className="rounded-3xl bg-white px-6 py-8 shadow-2xl shadow-violet-950/20 sm:px-7"
            >

              <div className="mb-7">
                <h1 className="font-[Poppins] text-2xl font-bold text-gray-900">
                  Iniciar sesión
                </h1>

                <p className="mt-1 text-sm text-gray-500">
                  Ingresa tus credenciales de Zapi
                </p>
              </div>

              <form
                className="flex flex-col gap-4"
                onSubmit={handleSubmit}
              >
                <fieldset
                  disabled={loading}
                  className="flex flex-col gap-4 disabled:opacity-70"
                >
                  <Imput
                    label="Usuario"
                    type="text"
                    placeholder="Ingresa tu usuario"
                    name="username"
                    value={username}
                    onChange={(e) => setUsername(e.target.value)}
                    autoComplete="username"
                    required
                  />

                  <Imput
                    label="Contraseña"
                    type="password"
                    placeholder="Ingresa tu contraseña"
                    name="password"
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    autoComplete="current-password"
                    required
                  />

                  <LoadingButton
                    type="submit"
                    loading={loading}
                    loadingText="Ingresando..."
                    size="block"
                    className="mt-2"
                  >
                    Entrar
                  </LoadingButton>
                </fieldset>
              </form>
            </motion.div>
          )}

        </div>
      </div>
    </>
  );
}