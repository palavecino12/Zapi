import React from 'react';

// Colores, hover y estado presionado.
const variants = {
    primario: 'bg-brand text-white enabled:hover:bg-violet-700 enabled:active:bg-violet-800 disabled:opacity-50',
    secundario: 'border border-violet-600 bg-white text-violet-600 enabled:hover:bg-violet-50 enabled:active:bg-violet-100 disabled:opacity-50',
    suave: 'bg-violet-100 text-violet-600 shadow-sm enabled:hover:bg-violet-200 enabled:active:bg-violet-600 enabled:active:text-white disabled:opacity-50',
    neutro: 'bg-gray-100 text-gray-700 shadow-sm enabled:hover:bg-gray-200 enabled:active:bg-gray-400 enabled:active:text-white disabled:opacity-50',
    peligro: 'bg-red-600 text-white enabled:hover:bg-red-700 enabled:active:bg-red-800 disabled:opacity-50',
    peligroSuave: 'bg-red-100 text-red-600 shadow-sm enabled:hover:bg-red-200 enabled:active:bg-red-600 enabled:active:text-white disabled:opacity-50',
    texto: 'text-violet-600 enabled:hover:bg-violet-100 disabled:opacity-30',
    blanco: 'bg-white enabled:hover:bg-gray-100 disabled:opacity-50',
    libre: '', // sin colores: se definen con className
};

// Alto, ancho, bordes y tipografía.
const sizes = {
    lg: 'h-11 w-68 justify-center rounded-xl text-lg font-bold shadow-lg',
    block: 'h-11 w-full justify-center rounded-xl text-lg font-bold shadow-lg',
    md: 'h-12 justify-center whitespace-nowrap rounded-xl px-5 text-sm font-medium',
    sm: 'justify-center rounded-lg px-4 py-2 text-sm font-semibold',
    mitad: 'h-11 flex-1 justify-center rounded-xl text-sm font-semibold',
    icono: 'h-10 w-10 shrink-0 justify-center rounded-lg',
    accion: 'justify-center rounded-xl p-2 md:rounded-lg md:px-3 md:text-sm md:font-medium',
    none: '', // sin medidas: se definen con className
};

// Lo que comparten todos los botones.
const base =
    'inline-flex touch-manipulation items-center gap-2 transition-all duration-150 ' +
    'enabled:active:scale-95 enabled:md:cursor-pointer disabled:cursor-not-allowed ' +
    'focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-violet-600';

export interface ButtonProps extends React.ButtonHTMLAttributes<HTMLButtonElement> {
    variant?: keyof typeof variants;
    size?: keyof typeof sizes;
}

export const Button = ({ variant = 'primario', size = 'lg', type = 'button', className = '', ...props }: ButtonProps) => (
    <button
        {...props}
        type={type}
        className={`${base} ${variants[variant]} ${sizes[size]} ${className}`}
    />
);
