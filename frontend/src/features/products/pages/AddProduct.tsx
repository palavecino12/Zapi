import { useState } from 'react';
import { useForm, useWatch } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { useNavigate } from 'react-router-dom';
import { AnimatePresence, motion } from 'framer-motion';

import { SOFT } from '../../../shared/animations/transitions';
import { useIsDesktop } from '../../../shared/hooks/useIsDesktop';

import { CameraView } from '../../scanner/components/CameraView';
import { Button } from '../../../shared/components/Button';
import { Imput } from '../../../shared/components/Imput';
import type { CreateProductDTO } from '../types/productType';
import { createProductSchema } from '../schemas/product.schema';
import { useCreateProduct } from '../hooks/useCreateProduct';
import { Loading } from '../../../shared/components/feedback/Loading';
import { ErrorModal } from '../../../shared/components/feedback/ErrorModal';
import AdminHeader from '../../../shared/components/AdminHeader';

export function AddProduct() {

  const navigate = useNavigate();
  const isDesktop = useIsDesktop();

  // Al cancelar, primero se anima la salida y después se navega.
  const [open, setOpen] = useState(true);
  const hidden = isDesktop ? { opacity: 0, y: 16, scale: 0.97 } : { y: '100%' };
  const { addProduct, error, loading } = useCreateProduct();

  const {register,handleSubmit,setValue,control,formState: { errors },} = useForm<CreateProductDTO>({
    resolver: zodResolver(createProductSchema),
    defaultValues: {
      code: '',
      name: '',
      category: '',
    },
  });

  const code = useWatch({ control, name: 'code' });
  const [existingCode, setExistingCode] = useState<string | null>(null);

  // Funcion para validar el codigo leido
  const handleCode = (scanned: string, existProduct: boolean) => {
    if (existProduct) {
      // Ya está cargado: no dejamos el código en el form
      setValue('code', '');
      setExistingCode(scanned);
      return;
    }

    setExistingCode(null);
    setValue('code', scanned, { shouldValidate: true });
  };

  // Funcion para crear el producto
  const onSubmit = async (data: CreateProductDTO) => {
    const newProduct = await addProduct(data);

    if (!newProduct) return;

    navigate('/success', {
      state: {
        text: `"${newProduct.product.name}" se almacenó correctamente.`,
        redirectTo: '/admin/products',
      },
    });
  };

  return (
    <>
      {/* Componente loading */}
      {loading && <Loading />}

      <div className="h-dvh overflow-hidden md:bg-gray-50">
        <AnimatePresence onExitComplete={() => navigate('/admin/products')}>
          {open && (
            <motion.div
              className="flex h-full flex-col bg-white md:items-center md:overflow-y-auto md:bg-gray-50 md:p-8"
              initial={hidden}
              animate={{ opacity: 1, x: 0, y: 0, scale: 1 }}
              exit={hidden}
              transition={SOFT}
            >
        <AdminHeader title="Carga de producto" />

        <form
          onSubmit={handleSubmit(onSubmit)}
          noValidate
          className="flex-1 overflow-y-auto px-5 md:my-auto md:grid md:w-full md:max-w-4xl md:flex-none md:grid-cols-2 md:gap-x-8 md:overflow-visible md:rounded-2xl md:border md:border-gray-200 md:bg-white md:p-8 md:shadow-lg"
        >
          {/* Encabezado: desktop */}
          <div className="hidden md:col-span-2 md:mb-6 md:block">
            <h1 className="text-2xl font-bold text-gray-800">Carga de producto</h1>
            <p className="mt-1 text-sm text-gray-500">
              Escaneá el código y completá los datos.
            </p>
          </div>

          {/* Columna izquierda: cámara y código */}
          <div>
          {/* Cámara */}
          <div className="flex items-center justify-center mb-3 overflow-hidden">
            <CameraView mode="admin" onScanCode={handleCode} />
          </div>

          {/* Código escaneado */}
          <input type="hidden" {...register('code')} />

          <div
            className={`w-full rounded-lg py-2 font-medium flex justify-center ${existingCode
                ? 'bg-red-600 text-white'
                : code
                  ? 'bg-green-600 text-white'
                  : 'border border-gray-300 text-gray-500'
              }`}
          >
            {existingCode
              ? 'Este producto ya está almacenado'
              : code || <p className="text-sm text-black/40">Escaneá el producto</p>}
          </div>

          {errors.code && !existingCode && (
            <p className="text-red-500 text-xs mt-1">
              {errors.code.message}
            </p>
          )}

          </div>

          {/* Columna derecha: datos */}
          <div className="flex flex-col gap-2 mt-2 md:mt-0">
            <Imput
              label="Nombre"
              placeholder="Nombre del producto"
              error={errors.name?.message}
              {...register('name')}
            />

            <Imput
              label="Categoría"
              placeholder="Categoría"
              error={errors.category?.message}
              {...register('category')}
            />

            <Imput
              label="Precio"
              type="number"
              step="0.01"
              placeholder="Precio ($)"
              error={errors.price?.message}
              {...register('price', { valueAsNumber: true })}
            />

            <Imput
              label="Stock"
              type="number"
              step="1"
              placeholder="Cantidad inicial"
              error={errors.stock?.message}
              {...register('stock', { valueAsNumber: true })}
            />
          </div>

          <div className="mt-6 flex justify-center gap-3 pb-6 md:pb-0 md:col-span-2 md:justify-end md:border-t md:border-gray-200 md:pt-5">
            <Button
              type="button"
              variant="secundario"
              className="flex-1 md:w-40 md:flex-none"
              onClick={() => setOpen(false)}
            >
              Cancelar
            </Button>
            <Button type="submit" disabled={loading} className="flex-1 md:w-48 md:flex-none">
              Almacenar
            </Button>
          </div>
        </form>
            </motion.div>
          )}
        </AnimatePresence>
      </div>

      {/* Modal para advertir de un problema */}
      <ErrorModal error={error} />
    </>
  );
}
