import { flushSync } from "react-dom";

type Origin = { x: number; y: number };

export function circleTransition(
    update: () => void,
    origin: Origin = { x: 0, y: 0 }, // esquina superior izquierda
    duration = 700
) {
    // Fallback: navegadores sin soporte o usuarios con "reducir movimiento"
    const reduceMotion = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
    if (!document.startViewTransition || reduceMotion) {
        update();
        return;
    }

    // Radio necesario para cubrir toda la pantalla desde el origen
    const radius = Math.hypot(
        Math.max(origin.x, window.innerWidth - origin.x),
        Math.max(origin.y, window.innerHeight - origin.y)
    );

    const transition = document.startViewTransition(() => {
        // flushSync fuerza a React a renderizar la nueva ruta dentro de la transición
        flushSync(update);
    });

    transition.ready.then(() => {
        document.documentElement.animate(
            {
                clipPath: [
                    `circle(0px at ${origin.x}px ${origin.y}px)`,
                    `circle(${radius}px at ${origin.x}px ${origin.y}px)`,
                ],
            },
            {
                duration,
                easing: "cubic-bezier(0.65, 0, 0.35, 1)",
                pseudoElement: "::view-transition-new(root)",
            }
        );
    });
}