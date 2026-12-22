package com.example.comprasmu.ui.infetapa;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;

import com.example.comprasmu.data.modelos.InformeEtapaDet;

import com.example.comprasmu.data.modelos.ListaCompra;
import com.example.comprasmu.data.repositories.InfEtapaDetRepoImpl;
import com.example.comprasmu.data.repositories.ListaCompraRepositoryImpl;
import com.example.comprasmu.utils.Constantes;

import java.util.List;


public class NuevoInfEtapaViewModel extends AndroidViewModel {

    public int cont;
    private final InfEtapaDetRepoImpl infDetRepo;

    public NuevoInfEtapaViewModel(@NonNull Application application) {
        super(application);
        infDetRepo=new InfEtapaDetRepoImpl(application);
    }
    //busco el ultimo detalle informe
    public InformeEtapaDet getDetalleEtEdit(int idinf, int etapa){

        return infDetRepo.getUltimonocan(idinf,etapa);
    }

    public List<ListaCompra> getAllByCiudadClienteEtaSim( ListaCompraRepositoryImpl repository,String ciudadSel, int clienteSel, int etapa){

        return repository.getAllByIndiceCiudadClienteSim(Constantes.INDICEACTUAL,ciudadSel,clienteSel,etapa);


    }
}