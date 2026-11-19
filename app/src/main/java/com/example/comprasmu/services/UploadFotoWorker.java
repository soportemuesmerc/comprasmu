package com.example.comprasmu.services;

import android.content.Context;
import android.os.Environment;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import com.example.comprasmu.data.ComprasDataBase;
import com.example.comprasmu.data.modelos.ImagenDetalle;
import com.example.comprasmu.data.remote.SubirFoto;
import com.example.comprasmu.data.repositories.ImagenDetRepositoryImpl;
import com.example.comprasmu.utils.Constantes;

import java.io.FileNotFoundException;


public class UploadFotoWorker extends Worker {
    public static final String EXTRA_IMG_PATH = "com.example.comprasmu.intentservice.extra.EXTRA_IMG_PATH";
    public static final String EXTRA_IMAGE_ID = "com.example.comprasmu.intentservice.extra.EXTRA_IMAGE_ID";
    public static String EXTRA_INDICE="comprasmu.extraindice";
    public static String EXTRA_USUARIO="comprasmu.uploadfoto.usuario";
    ImagenDetalle imagenSubir;
    String indiceimagen;
    public UploadFotoWorker(@NonNull Context context, @NonNull WorkerParameters params) {
            super(context, params);
        }

        @NonNull
        @Override
        public Result doWork() {
            if (getRunAttemptCount() > 3) {
                return Result.failure();
            }

            // Leer datos enviados al worker
            try {
                imagenSubir = new ImagenDetalle();
                imagenSubir.setRuta(getInputData().getString(EXTRA_IMG_PATH));
                imagenSubir.setId(getInputData().getInt(EXTRA_IMAGE_ID, 0));
                indiceimagen = getInputData().getString(EXTRA_INDICE);

                Context ctx = getApplicationContext();
                ImagenDetRepositoryImpl repo = ImagenDetRepositoryImpl.getInstance(
                        ComprasDataBase.getInstance(ctx).getImagenDetalleDao());

                SubirFoto sf = new SubirFoto();
                String dir = ctx.getExternalFilesDir(Environment.DIRECTORY_PICTURES) + "/";

                // Intentar subida
                boolean exito = sf.subirFotoSync(EXTRA_USUARIO, dir, imagenSubir, indiceimagen, ctx);

                if (exito) {
                    // REGISTRO EN BD LOCAL (ÉXITO)
                    repo.actualizarEstatusSync(imagenSubir.getId(), 2); // 2 = Enviado
                    return Result.success();
                } else {
                    // Si falla, WorkManager puede reintentar según la configuración
                    return Result.retry();
                }
            }catch(Exception e){
                if (e instanceof FileNotFoundException) {
                    return Result.failure();
                }

                // Para cualquier otro error inesperado, reintentamos si no hemos excedido el límite
                return Result.retry();
            }
        }

}
