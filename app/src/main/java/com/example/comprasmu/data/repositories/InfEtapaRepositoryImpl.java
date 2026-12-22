package com.example.comprasmu.data.repositories;

import android.content.Context;
import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.sqlite.db.SimpleSQLiteQuery;

import com.example.comprasmu.data.ComprasDataBase;
import com.example.comprasmu.data.dao.InformeEtapaDao;
import com.example.comprasmu.data.modelos.InformeCompraDetalle;
import com.example.comprasmu.data.modelos.InformeEtapa;
import com.example.comprasmu.data.modelos.InformeEtapaDet;

import java.util.ArrayList;
import java.util.List;

public class InfEtapaRepositoryImpl extends BaseRepository<InformeEtapa> {


    private final InformeEtapaDao icDao;
    private LiveData<List<InformeEtapa>> allInformeEtapa;

    public InfEtapaRepositoryImpl(Context context) {
        ComprasDataBase comprasDataBase = ComprasDataBase.getInstance(context.getApplicationContext());
        icDao = comprasDataBase.getInformeEtapaDao();

    }
    public InformeEtapaDao getDao(){
        return icDao;
    }

    @Override
    public LiveData<List<InformeEtapa>> getAll() {
        return null;
    }

    @Override
    public List<InformeEtapa> getAllsimple() {
        return icDao.getAll();
    }

    public List<InformeEtapa> findAllByIndice(String indice) {
        return icDao.findAllByIndice(indice);
    }

    public LiveData<List<InformeEtapa>> getAll(int etapa, String indice, int plantaid) {
        return icDao.getInformes(etapa, indice,plantaid);
    }
    public LiveData<List<InformeEtapa>> getAllsp(int etapa, String indice) {
        return icDao.getInformesAll(etapa, indice);
    }
    public LiveData<List<InformeEtapa>> getActivos(int etapa, String indice) {
        return icDao.getInformesActivos(etapa, indice);
    }
    public LiveData<List<InformeEtapa>> getActivosPreparacion( String indice) {
        return icDao.getInformesActivosPreparacion( indice);
    }
    public List<InformeEtapa> getAllSimple(int etapa, String indice) {
        return icDao.getAllSimp(etapa, indice);
    }

    public List<InformeEtapa> getAllsimple(int etapa) {
        return icDao.getInformesSimple(etapa);
    }

    @Override
    public LiveData<InformeEtapa> find(int id) {
        return icDao.find(id);
    }

    @Override
    public InformeEtapa findsimple(int id) {
        return icDao.findSimple(id);
    }

    @Override
    public long insert(InformeEtapa newInformeEtapa) {
        return icDao.insert(newInformeEtapa);
    }

    @Override
    public void delete(InformeEtapa object) {
        icDao.delete(object);
    }
    public void deleteByIndice(String indice) {
        icDao.deleteByIndice(indice);
    }

    public void  insertAll(List<InformeEtapa> newInformeEtapa) {
         icDao.insertAll(newInformeEtapa);
    }

    public long getUltimo(String indice) {
        return icDao.getUltimoId( indice);
    }


    public void actualizarEstatus(int id, int estatus) {

         icDao.actualizarEstatus(id, estatus);
    }
    public void actualizarComentariosPrep(int id, String comentarios) {

        icDao.actualizarComentariosPrep(id, comentarios);
    }
    public void actualizarcomentariosEtiq(int id, String comentarios) {

        icDao.actualizarComentariosEtiq(id, comentarios);
    }
    public void actualizarComentariosEmp(int id, String comentarios) {

        icDao.actualizarComentariosEmp(id, comentarios);
    }
    public void actualizarMuestrasEtiq(int id, int totmuestras) {

        icDao.actualizarMuestrasEtiq(id, totmuestras);
    }

    public void actualizarEstatusSync(int id, int estatus) {
        Log.d("actualizarEstatusSync actInformeEtiq", ""+id+"estatus"+estatus);
        icDao.actualizarEstatusSync(id, estatus);
    }

    public List<InformeEtapa> getInformesPendSubir(String indice) {

        return icDao.getxEstatusSync(indice, 0);
    }



    public void deleteInformeEtapa(int id) {
       icDao.deleteInforme( id);
    }

    public LiveData<InformeEtapa> getInformeEtapa(int id) {
        return icDao.getInforme(id);
    }



    public InformeEtapa getInformePend(String indice,int etapa) {
        List<InformeEtapa> lista=icDao.getInformePendSimp(indice,etapa);
        if(lista!=null&&lista.size()>0){
            return lista.get(0);
        }
        return null;
    }
    public InformeEtapa getInformePendPrep(String indice) {
        List<InformeEtapa> lista=icDao.getInformePendSimpPrep(indice,1);
        if(lista!=null&&lista.size()>0){
            return lista.get(0);
        }
        return null;
    }
    public InformeEtapa getInformeNoCancelxCiudad(String indice,int etapa, String ciudad, int clientesId) {
        List<InformeEtapa> lista=icDao.getInformeNoCancelxCiudad(indice,etapa, ciudad, clientesId);
        if(lista!=null&&lista.size()>0){
            return lista.get(0);
        }
        return null;
    }
    public LiveData<List<InformeEtapa>> getInformesxEstatus(String indice,int etapa, int estatus) {
        return icDao.getInformesxEstatus(indice,etapa,estatus);


    }
    public List<InformeEtapa> getInformesxEstatusSim(String indice,int etapa, int estatus) {
        return icDao.getInformesxEstatusSim(indice,etapa,estatus);


    }
    public LiveData<List<InformeEtapa>> getInformesxEstatusAll(String indice,int estatus) {
        return icDao.getInformesxEstatusAll(indice,estatus);


    }
   /* public LiveData<List<InformeEtapa>> getInformesxEstatusxCd(String indice,int etapa, int estatus) {
        return icDao.getInformesxEstatus(indice,etapa,estatus);


    }*/
    public LiveData<List<InformeEtapa>> getInformesPend(String indice,int etapa) {
       return icDao.getInformePend(indice,etapa);

    }

    public LiveData<List<InformeEtapa>> getInformesPendGas(String indice, String ciudad) {
        return icDao.getInformePendGas(indice,6, ciudad);

    }
    public List<InformeEtapa> getInformesPendGasSim(String indice) {
        return icDao.getInformePendGasSim(indice,6);

    }

    //para reactivacion ahora puedo continuar informes en estatus 7-muestra adicional o 6 muestra cancelada
    public LiveData<List<InformeEtapa>> getInformesPendRe(String indice,int etapa) {
        return icDao.getInformePendRe(indice,etapa);


    }
    public InformeEtapa getInformexPlan(String indice,int etapa, int planta) {
        return icDao.getInformexPlant(etapa,indice, planta);


    }
//no cancelados
    public InformeEtapa getInformexPlantEst(String indice,int etapa, int planta, int estatus) {
        return icDao.getInformexPlantEst(etapa,indice, planta,estatus);


    }
    public InformeEtapa getInformexPlantEst2(String indice,int etapa, int planta, int estatus) {
        return icDao.getInformexPlantEst2(etapa,indice, planta,estatus);


    }
    public List<InformeEtapa> getInformesxCli(String indice,int etapa, int clienteId) {
        return icDao.getInformesxCli(etapa,indice, clienteId);


    }
    public List<InformeEtapa> getClientesconInf(String indice,String ciudad) {
        return icDao.getClientesconInf(indice, ciudad);
    }

    public LiveData<List<InformeEtapa>> getCanceladasEtiq( String indice) {
        return icDao.getCanceladasEtiq(3,indice,0);

    }
    public List<InformeEtapa> getCancelados( String indice, int etapa) {
        return icDao.getInformesxEstatusas(indice,etapa,0);

    }

    public List<InformeEtapa> getInformesxEstatusas( String indice, int etapa, int estatus) {
        return icDao.getInformesxEstatusas(indice,etapa,estatus);

    }
    public int getTotalCajasxCliCd(int clienteSel, String indiceactual, String cd) {
        int tot=(int) icDao.getTotalCajxCli(indiceactual,cd,clienteSel,4);
      return tot;
    }

    public LiveData<List<InformeEtapa>> getAllsp(int etapa, String indice, int estatus) {
        return icDao.getInformesAll(etapa, indice, estatus);
    }
    public LiveData<List<InformeEtapa>> getAllGastos(int etapa, String indice, int estatus) {
        return icDao.getInformesGastos(etapa, indice, estatus);
    }



    public List<InformeEtapa> getInfxEstatusCiuSim(String indice,int etapa, int estatus,String ciudad) {
        return icDao.getInfxEstatusCiuSim(indice,etapa,estatus,ciudad);


    }
    public List<InformeEtapa> getInfGasxEstatusCiu(String indice,int etapa, int estatus,String ciudad) {
        return icDao.getInfGasxEstatusCiu(indice,etapa,estatus,ciudad);


    }

    public List<InformeEtapa> getInfGasxCiudad(String indice,int etapa,String ciudad) {
        return icDao.getInfxCiudadSim(indice,etapa,ciudad);


    }

    public List<InformeEtapa> getInformeCanecladoxCli(int clienteSel, String indiceactual, String cd, int etapa) {
       return icDao.getInformesxCliEst(etapa,indiceactual,clienteSel,cd,0);
    }
    public LiveData<List<InformeEtapa>> getInformesx2Estatus(String indice,int etapa, int estatus1, int estatus2) {
        return icDao.getInformesx2Estatus(indice,etapa,estatus1, estatus2);


    }
    public List<InformeEtapa> getInformesx2EstatusSimple(String indice,int etapa, int estatus1, int estatus2) {
        return icDao.getInformesx2EstatusSimple(indice,etapa,estatus1, estatus2);


    }

    public InformeEtapa getUltimoInformexCiudad(String indice,int etapa, String ciudad, int clientesId) {
        InformeEtapa lista=icDao.getUltimoInformexCiudad(indice,etapa, ciudad, clientesId);

        return lista;
    }
}
