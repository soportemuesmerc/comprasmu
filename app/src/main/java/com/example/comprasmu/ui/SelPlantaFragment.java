package com.example.comprasmu.ui;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Toast;

import com.example.comprasmu.R;
import com.example.comprasmu.data.ComprasDataBase;
import com.example.comprasmu.data.dao.ListaCompraDao;
import com.example.comprasmu.data.modelos.DescripcionGenerica;
import com.example.comprasmu.data.modelos.ListaCompra;
import com.example.comprasmu.data.repositories.ListaCompraRepositoryImpl;
import com.example.comprasmu.ui.listacompras.SelClienteFragment;
import com.example.comprasmu.ui.listadetalle.ListaCompraFragment;
import com.example.comprasmu.ui.listadetalle.ListaDetalleViewModel;
import com.example.comprasmu.utils.ComprasUtils;
import com.example.comprasmu.utils.ui.ListaSelecFragment;
import com.example.comprasmu.utils.Constantes;
import com.google.android.material.navigation.NavigationView;

import java.util.ArrayList;
import java.util.List;

/*** para buscar las listas por ciudades***/

public class SelPlantaFragment extends ListaSelecFragment {
    private LiveData<List<ListaCompra>> listaCiudades;
    private  ArrayList<DescripcionGenerica> listaCiudadesEnv;
    ListaCompraRepositoryImpl lcrepo;
    private static final String TAG="SelPlantaFragment";
    private ListaDetalleViewModel mViewModel;
    String tipoconsulta;
    int cdtrab;
    @Override
    public void onCreate(Bundle savedInstanceState) {
        //busco los datos y los convierto al tipo String[]
        super.onCreate(savedInstanceState);
        ListaCompraDao dao=ComprasDataBase.getInstance(getContext()).getListaCompraDao();
        lcrepo = ListaCompraRepositoryImpl.getInstance(dao);
        mViewModel=new ViewModelProvider(this).get(ListaDetalleViewModel.class);
      //  cargarClientes();


    }
    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        /*aqui me dice que dato es*/
          Bundle bundle = getArguments();
        if (bundle != null) {
             tipoconsulta=bundle.getString(SelClienteFragment.ARG_TIPOCONS);


        }

        setIndicacion(getString(R.string.seleccione_ciudad));
       // Log.d(TAG,"indice..............."+Constantes.INDICEACTUAL);
        // Create the observer which updates the UI.
        final Observer< List<ListaCompra>> nameObserver = new Observer< List<ListaCompra>>() {
            @Override
            public void onChanged(@Nullable List<ListaCompra> lista) {

                convertirLista(lista);

                setLista(listaCiudadesEnv);
               // siguiente(0);
                if(listaCiudadesEnv.size()>1) {

                    setupListAdapter();
                }else if(listaCiudadesEnv.size()>0)
                {

                    //voy directo a la lista
                    siguiente(0);
                }
                else
                    Log.d(TAG,"algo salió mal con la consulta de listas"+lista.size());
            }
        };
       // Log.d(TAG,);
        // Observe the LiveData, passing in this activity as the LifecycleOwner and the observer.
       if(Constantes.CIUDADTRABAJO.equals("")){
           //lo mando a definir ciudad de trabajo

           NavHostFragment.findNavController(this).navigate(R.id.action_selplantocd,bundle);


       }else


        lcrepo.getCiudades(Constantes.INDICEACTUAL).observe(getViewLifecycleOwner(), nameObserver);

        getObjetosLV().setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                siguiente(i);

            }
        });

    }


    public void siguiente(int i){
        Bundle bundle = new Bundle();
        bundle.putInt("ciudadSel",listaSeleccionable.get(i).getId() );
        bundle.putString("ciudadNombre", listaSeleccionable.get(i).getNombre());

         bundle.putString(SelClienteFragment.ARG_TIPOCONS, tipoconsulta);
        Log.d(TAG,"una cd "+tipoconsulta);
        NavHostFragment.findNavController(this).navigate(R.id.action_selplantoselcli,bundle);


    }

    private  void convertirLista(List<ListaCompra>lista){
        listaCiudadesEnv=new ArrayList<DescripcionGenerica>();
        for (ListaCompra listaCompra: lista ) {

            if(listaCompra.getCiudadNombre().equals(Constantes.CIUDADTRABAJO))
            { listaCiudadesEnv.add(new DescripcionGenerica(listaCompra.getCiudadesId(), listaCompra.getCiudadNombre()));
                break;
            }
        }

    }




}