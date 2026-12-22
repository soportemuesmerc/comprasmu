package com.example.comprasmu.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Query;
import androidx.room.RawQuery;
import androidx.room.Transaction;
import androidx.sqlite.db.SupportSQLiteQuery;
import com.example.comprasmu.data.modelos.InfEtapaWithDetalle;
import com.example.comprasmu.data.modelos.InformeEtapa;

import java.util.List;

@Dao
public abstract class InformeEtapaDao extends  BaseDao<InformeEtapa>{

    @Query("SELECT * FROM informe_etapa where etapa=:etapa and indice=:indice and plantasId=:plantaid")
    public abstract LiveData<List<InformeEtapa>> getInformes(int etapa, String indice, int plantaid);
    @Query("SELECT * FROM informe_etapa where etapa=:etapa and indice=:indice")
    public abstract LiveData<List<InformeEtapa>> getInformesAll(int etapa, String indice);

    @Query("SELECT * FROM informe_etapa where etapa=:etapa and indice=:indice and estatus>0")
    public abstract LiveData<List<InformeEtapa>> getInformesActivos(int etapa, String indice);
    @Query("SELECT * FROM informe_etapa where etapa=:etapa")
    public abstract List<InformeEtapa> getInformesSimple(int etapa);
    @Query("SELECT * FROM informe_etapa where etapa=:etapa and indice=:indice")
    public abstract List<InformeEtapa> getAllSimp(int etapa, String indice);

    @Transaction
    @RawQuery(observedEntities = InfEtapaWithDetalle.class)
    public abstract   LiveData<List<InfEtapaWithDetalle>> getInfWithDetByFiltr(SupportSQLiteQuery query);

    @Transaction
    @Query("SELECT * FROM informe_etapa WHERE id = :id ")
    public abstract   LiveData<InfEtapaWithDetalle> getInfEtapaWithDetById(int id);


    @Query("SELECT * FROM informe_etapa WHERE id = :uuid")
    public abstract LiveData<InformeEtapa>  getInforme(int uuid);

    @Query("SELECT * FROM informe_etapa WHERE   indice=:indice and (estatus=:estatus) and etapa=:etapa order by id desc")
    public abstract LiveData<List<InformeEtapa>>  getInformesxEstatus(String indice, int etapa, int estatus);

    @Query("SELECT * FROM informe_etapa WHERE   indice=:indice and (estatus=:estatus) and etapa=:etapa order by id desc")
    public abstract List<InformeEtapa>  getInformesxEstatusSim(String indice, int etapa, int estatus);

    @Query("SELECT * FROM informe_etapa WHERE   indice=:indice and (estatus=:estatus) order by id desc")
    public abstract LiveData<List<InformeEtapa>>  getInformesxEstatusAll(String indice, int estatus);

    //from informe_etapa inner join lista_compras on informe_etapa.plantasId=lista_compras.plantasId

    @Query("SELECT * FROM informe_etapa WHERE   indice=:indice and (estatus=1 or estatus=4 or estatus=6) and etapa=:etapa order by id desc")
    public abstract List<InformeEtapa>  getInformePendSimp(String indice, int etapa);
    @Query("SELECT * FROM informe_etapa WHERE   indice=:indice and (estatus=1) and etapa=:etapa order by id desc")
    public abstract List<InformeEtapa>  getInformePendSimpPrep(String indice, int etapa);

    @Query("SELECT * FROM informe_etapa WHERE  indice=:indice and (estatus=1) and etapa=:etapa order by id desc")
    public abstract LiveData<List<InformeEtapa>>  getInformePend(String indice, int etapa);

    @Query("SELECT * FROM informe_etapa WHERE  indice=:indice and (estatus=1 or estatus=7 or estatus=6 or estatus=4) and etapa=:etapa order by id desc")
    public abstract LiveData<List<InformeEtapa>>  getInformePendRe(String indice, int etapa);

    @RawQuery(observedEntities = InformeEtapa.class)
    public abstract LiveData<List<InformeEtapa>> getInformesByFiltros(SupportSQLiteQuery query);

    /*@RawQuery(observedEntities = InformeEtapavisita.class)
    LiveData<List<InformeEtapavisita>> getInformesVisitaByFiltros(SupportSQLiteQuery query);
*/
    @Query("SELECT * FROM informe_etapa where etapa=:etapa and indice=:indice and plantasId=:plantaid limit 1")
    public abstract InformeEtapa getInformexPlant(int etapa, String indice, int plantaid);

    @Query("SELECT * FROM informe_etapa where etapa=:etapa and indice=:indice and plantasId=:plantaid and estatus>:estatus order by id desc limit 1")
    public abstract InformeEtapa getInformexPlantEst(int etapa, String indice, int plantaid, int estatus);
    @Query("SELECT * FROM informe_etapa where etapa=:etapa and indice=:indice and plantasId=:plantaid and estatus=:estatus limit 1")
    public abstract InformeEtapa getInformexPlantEst2(int etapa, String indice, int plantaid, int estatus);


    @Query("SELECT * FROM informe_etapa where etapa=:etapa and indice=:indice and clientesId=:clienteid")
    public abstract List<InformeEtapa> getInformesxCli(int etapa, String indice, int clienteid);


    @Query("DELETE FROM informe_etapa where id=:id")
    public abstract void deleteInforme(int id);

    @Query("SELECT max(id) as ultimo " +
            "FROM informe_etapa where indice=:indice ")
    public abstract int getUltimoId(String indice);

    @Query("update informe_etapa set estatus=:estatus WHERE id=:id")
    public abstract  void actualizarEstatus(int id, int estatus);

    @Query("update informe_etapa set etapa=:etapa WHERE id=:id")
    public abstract  void actualizarEtapa(int id, int etapa);

    @Query("update informe_etapa set estatusSync=:estatus WHERE id=:id")
    public abstract  void actualizarEstatusSync(int id, int estatus);
    @Query("update informe_etapa set comentarios=:comentarios WHERE id=:id")
    public abstract  void actualizarComentariosPrep(int id,String comentarios);

    @Query("update informe_etapa set comentarios=:comentarios WHERE id=:id")
    public abstract  void actualizarComentariosEtiq(int id,String comentarios);

    @Query("update informe_etapa set comentarios=:comentarios WHERE id=:id")
    public abstract  void actualizarComentariosEmp(int id,String comentarios);
    @Query("update informe_etapa set total_muestras=:totmuestras WHERE id=:id")
    public abstract  void actualizarMuestrasEtiq(int id, int totmuestras);


    @Query("SELECT * FROM informe_etapa WHERE id =:id")
    public abstract   InformeEtapa findSimple(int id);
    @Query("SELECT * FROM informe_etapa WHERE id =:id")
    public abstract   LiveData<InformeEtapa> find(int id);
    @Query("SELECT * FROM informe_etapa WHERE estatusSync =:estatus and indice=:indice")
    public abstract   List<InformeEtapa> getxEstatusSync(String indice,int estatus);

    @Query("SELECT * FROM informe_etapa WHERE estatus>0 and etapa=:etapa and indice=:indice and ciudadNombre=:ciudadNombre and clientesId=:clientesId")
    public abstract   List<InformeEtapa> getInformeNoCancelxCiudad(String indice, int etapa, String ciudadNombre,int clientesId );

    @Query("select * from informe_etapa where indice=:indice and etapa=3 and estatusSync =2 and ciudadNombre=:ciudad and estatus>0 group by clientesId")
    public abstract   List<InformeEtapa> getClientesconInf(String indice,String ciudad);

    @Query("delete  from informe_etapa where indice=:indice")
    public abstract void deleteByIndice( String indice);

    @Query("SELECT * FROM informe_etapa where indice=:indice")
    public  abstract List<InformeEtapa> findAllByIndice(String indice);
    @Query("SELECT informe_etapa.* FROM informe_etapa  inner join informe_etapa_det on informe_etapa.id=informeEtapaId  where   informe_etapa.etapa=:etapa and informe_etapa_det.estatus=:estatus and informe_etapa.estatus<>0 and informe_etapa.indice=:indice and descripcionId=11")
    public abstract LiveData<List<InformeEtapa>> getCanceladasEtiq(int etapa, String indice, int estatus);
    @Query("SELECT * FROM informe_etapa WHERE   indice=:indice and (estatus=:estatus) and etapa=:etapa order by id")
    public abstract List<InformeEtapa>  getInformesxEstatusas(String indice, int etapa, int estatus);
    @Query("select sum(total_cajas) from informe_etapa where indice=:indice and etapa=:etapa and estatusSync =2 and ciudadNombre=:ciudad and estatus>0 and clientesId=:cliente group by clientesId")
    public abstract   long getTotalCajxCli(String indice,String ciudad, int cliente, int etapa);
    @Query("SELECT * FROM informe_etapa where etapa=:etapa and indice=:indice and (estatus=:estatus)")
    public abstract LiveData<List<InformeEtapa>> getInformesAll(int etapa, String indice, int estatus);

    @Query("SELECT * FROM informe_etapa WHERE   indice=:indiceSel and (estatus=:estatus) order by id desc")
    public abstract List<InformeEtapa> getInformesxEstatusAllSim(String indiceSel, int estatus);

    @Query("SELECT * FROM informe_etapa WHERE   indice=:indice and (estatus=:estatus or estatus=7) and etapa=:etapa and ciudadNombre=:ciudad order by id desc")
    public abstract List<InformeEtapa>  getInfxEstatusCiuSim(String indice, int etapa, int estatus, String ciudad);
    /****muestro informes gastos abiertos o para agregar gastos nvo estatus 5****/
    @Query("SELECT * FROM informe_etapa WHERE  indice=:indice and (estatus=1 or estatus=5) and etapa=:etapa and ciudadNombre=:ciudad order by id desc")
    public abstract LiveData<List<InformeEtapa>>  getInformePendGas(String indice, int etapa, String ciudad);
    /****muestro informes gastos abiertos o para agregar gastos nvo estatus 5****/
    @Query("SELECT * FROM informe_etapa WHERE  indice=:indice and (estatus=1 or estatus=5) and etapa=:etapa order by id desc")
    public abstract List<InformeEtapa>  getInformePendGasSim(String indice, int etapa);

    //gastos puede estar en 2 o 5,6o 7
    @Query("SELECT * FROM informe_etapa where etapa=:etapa and indice=:indice and (estatus=:estatus or estatus>4 )")
    public abstract LiveData<List<InformeEtapa>> getInformesGastos(int etapa, String indice, int estatus);

    @Query("SELECT * FROM informe_etapa WHERE   indice=:indice and (estatus=:estatus or estatus=5 or estatus=6 or estatus=7) and etapa=:etapa and ciudadNombre=:ciudad order by id desc")
    public abstract List<InformeEtapa>  getInfGasxEstatusCiu(String indice, int etapa, int estatus, String ciudad);

    @Query("SELECT * FROM informe_etapa WHERE   indice=:indice and etapa=:etapa and ciudadNombre=:ciudad order by id desc")
    public abstract List<InformeEtapa>  getInfxCiudadSim(String indice, int etapa, String ciudad);

    @Query("SELECT * FROM informe_etapa where etapa=1 and indice=:indice and estatus>0 and estatus<>4")
    public abstract LiveData<List<InformeEtapa>> getInformesActivosPreparacion( String indice);

    @Query("SELECT * FROM informe_etapa")
    public abstract List<InformeEtapa> getAll();
    @Query("SELECT * FROM informe_etapa where etapa=:etapa and indice=:indice and clientesId=:clienteid and ciudadNombre=:ciudadNombre and estatus=:estatus")
    public abstract List<InformeEtapa> getInformesxCliEst(int etapa, String indice, int clienteid, String ciudadNombre, int estatus);

    @Query("SELECT * FROM informe_etapa WHERE   indice=:indice and (estatus=:estatus1 or estatus=:estatus2) and etapa=:etapa order by id desc")
    public abstract LiveData<List<InformeEtapa>>  getInformesx2Estatus(String indice, int etapa, int estatus1, int estatus2);

    @Query("SELECT * FROM informe_etapa WHERE   indice=:indice and (estatus=:estatus1 or estatus=:estatus2) and etapa=:etapa order by id desc")
    public abstract List<InformeEtapa>  getInformesx2EstatusSimple(String indice, int etapa, int estatus1, int estatus2);

    @Query("SELECT * FROM informe_etapa WHERE estatus>0 and etapa=:etapa and indice=:indice and ciudadNombre=:ciudadNombre and clientesId=:clientesId order by id desc limit 1")
    public abstract   InformeEtapa getUltimoInformexCiudad(String indice, int etapa, String ciudadNombre,int clientesId );
}
