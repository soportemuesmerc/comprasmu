package com.example.comprasmu.ui.infetapa;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.work.BackoffPolicy;
import androidx.work.Constraints;
import androidx.work.Data;
import androidx.work.NetworkType;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.example.comprasmu.NavigationDrawerActivity;
import com.example.comprasmu.R;
import com.example.comprasmu.SubirCorreccionTask;
import com.example.comprasmu.SubirInformeEnvTask;
import com.example.comprasmu.SubirInformeEtaTask;
import com.example.comprasmu.SubirInformeGastoTask;
import com.example.comprasmu.data.modelos.CorEtiquetadoCaja;
import com.example.comprasmu.data.modelos.CorEtiquetadoCajaDet;
import com.example.comprasmu.data.modelos.Correccion;
import com.example.comprasmu.data.modelos.ImagenDetalle;
import com.example.comprasmu.data.remote.CorEtiquetaCajaEnvio;
import com.example.comprasmu.data.remote.InformeEnvPaqEnv;
import com.example.comprasmu.data.remote.InformeGastoEnv;
import com.example.comprasmu.services.UploadFotoWorker;
import com.example.comprasmu.ui.correccion.CorreccionWithSol;
import com.example.comprasmu.data.modelos.InformeEtapa;
import com.example.comprasmu.data.remote.CorreccionEnvio;
import com.example.comprasmu.data.remote.InformeEtapaEnv;
import com.example.comprasmu.databinding.ListaInformesFragmentBinding;
import com.example.comprasmu.services.SubirFotoService;
import com.example.comprasmu.ui.BackActivity;
import com.example.comprasmu.ui.correccion.NvaCorreViewModel;
import com.example.comprasmu.ui.gasto.NvoGastoViewModel;
import com.example.comprasmu.ui.listadetalle.ListaCompraFragment;
import com.example.comprasmu.ui.preparacion.NvaPreparacionViewModel;
import com.example.comprasmu.ui.tiendas.LoadingAlert;
import com.example.comprasmu.utils.ComprasLog;
import com.example.comprasmu.utils.Constantes;
import com.example.comprasmu.utils.ui.FiltrarListaActivity;
import com.example.comprasmu.utils.ui.InformeGenAdapter;
import com.example.comprasmu.utils.ui.InformesGenViewModel;
import com.example.comprasmu.workmanager.SubirCorrEtiqCajaTask;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/*******para lista de informes x etapa y correcciones******/
public class ListaInformesEtaFragment extends Fragment implements InformeGenAdapter.AdapterCallback {
    public static final String INFORMESEL ="comprasmu.lie.informesel" ;
    public static final String ARG_TIPOCONS ="comprasmu.lie.tipocons" ;
    private InformesGenViewModel mViewModel;
    public static final String TAG = "ListaInfEtaFragment";
    private ListaInformesFragmentBinding mBinding;
    private InformeGenAdapter mListAdapter;
    private LiveData<List<InformeEtapa>> listainfs;
    private int clienteid;
    private String ciudad;
    private String indice;
    String clientesel;
    int plantasel;
    CoordinatorLayout coordinator;
    private int etapa;
    String tipocons; //e para etapa, action_selclitocor2 para correccion
    private NvaCorreViewModel corViewModel;
    NvaPreparacionViewModel npViewModel;
    ComprasLog milog;
    LoadingAlert alert;
    ComprasLog milog2;
    public ListaInformesEtaFragment() {

    }


    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        if (getArguments() != null) {

            tipocons = getArguments().getString(SelClienteGenFragment.ARG_TIPOCONS);
            plantasel=getArguments().getInt(ListaCompraFragment.ARG_PLANTASEL);
            etapa=getArguments().getInt(ContInfEtapaFragment.ETAPA);


        }
        indice = Constantes.INDICEACTUAL;

        mBinding= DataBindingUtil.inflate(inflater,
                R.layout.lista_informes_fragment, container, false);
        milog2=ComprasLog.getSingleton();

        mViewModel = new ViewModelProvider(this).get(InformesGenViewModel.class);
        corViewModel=new ViewModelProvider(this).get(NvaCorreViewModel.class);
        npViewModel = new ViewModelProvider(this).get(NvaPreparacionViewModel.class);
        milog=ComprasLog.getSingleton();
        setHasOptionsMenu(true);
        return    mBinding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {

        coordinator=view.findViewById(R.id.coordinator3);
        setupListAdapter();
        Constantes.SINCRONIZANDO=0;
        cargarLista();
    }

    public void cargarLista(){
        //aqui hago la consulta de los informes x etapa
        //y de los informes correccion
        if(tipocons.equals("e")){

            if( ((AppCompatActivity) requireActivity()).getSupportActionBar()!=null)
             ((AppCompatActivity) requireActivity()).getSupportActionBar().setTitle("RESUMEN INFORMES");
            Log.e(TAG,etapa+"--"+indice+"--"+plantasel);
            if(etapa==3||etapa==4)
                listainfs=mViewModel.cargarEtapaAll(etapa,indice, 2);
            else
                if(etapa==6) {
                    listainfs=new MutableLiveData<>();
                    actualizarImagenes();

                }
                else if(etapa==1)
                    listainfs=mViewModel.cargarPreparacion(indice);
                        else
                            listainfs=mViewModel.cargarEtapaAll(etapa,indice); //aqui no recuerdo bien porque es lo de informes activos y no con estatus 2 finalizados
            listainfs.observe(getViewLifecycleOwner(), new Observer<List<InformeEtapa>>() {
                @Override
                public void onChanged(List<InformeEtapa> informeEtapas) {

                    if(informeEtapas.size()<1){
                        mBinding.emptyStateText.setVisibility(View.VISIBLE);
                    }
                    mListAdapter.setInformeCompraList(informeEtapas);
                    mListAdapter.notifyDataSetChanged();
                }
            });
        }
        if(tipocons.equals("rescor")||tipocons.equals("action_selclitocor2")){ //CORRECCIONES
            ((AppCompatActivity)getActivity()).getSupportActionBar().setTitle(R.string.correcciones);


            Log.e(TAG,"--"+indice+"--"+plantasel);
            List<CorreccionWithSol> listacor=null;
            if(etapa==2)
                 listacor = corViewModel.getCorreccionesxEta(etapa, indice, plantasel);

            else
                listacor = corViewModel.getCorreccionesxEtaPlan(etapa, indice, plantasel);
          /********mod. marzo 24 ahora se muestran todas las correcciones siempre***/
            listacor = corViewModel.getCorreccionesAll(indice);
            //las de caja etiquetado estan en otra tabla
            listacor.addAll(corViewModel.getCorCajaAll(indice));

            if(listacor.size()<1){
                mBinding.emptyStateText.setVisibility(View.VISIBLE);
            }
                    //paso la correccion a informeetapa

            mListAdapter.setInformeCompraList(correccionAInforme(listacor));
            mListAdapter.notifyDataSetChanged();

        }



    }
    private void setupListAdapter() {
        mListAdapter = new InformeGenAdapter(this,tipocons);
        mBinding.detalleList.setLayoutManager(new LinearLayoutManager(getActivity()));
        mBinding.detalleList.setHasFixedSize(true);
        mBinding.detalleList.setAdapter(mListAdapter);

    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case R.id.action_searchinforme:

                Intent intento1 = new Intent(getActivity(), FiltrarListaActivity.class);
                intento1.putExtra("filtrarlista.fragment","buscarinforme");
                startActivityForResult(intento1, FiltrarListaActivity.REQUEST_CODE_INFORME);

                return true;

            default:
                break;
        }

        return false;
    }
    private List<InformeEtapa> correccionAInforme(List<CorreccionWithSol> correccs){
        List<InformeEtapa> informes=new ArrayList<>();
        InformeEtapa temp;
        for(CorreccionWithSol cor:correccs){
                Log.d(TAG,"correccion a inf idcor"+cor.correccion.getId()+"--"+cor.solicitud.getPlantaNombre());
                temp = new InformeEtapa();
                temp.setId(cor.correccion.getId());
                temp.setEtapa(cor.solicitud.getEtapa());
                temp.setIndice(cor.solicitud.getIndice());
                temp.setPlantasId(cor.solicitud.getPlantasId());
                temp.setPlantaNombre(cor.solicitud.getPlantaNombre());
                temp.setClienteNombre(cor.solicitud.getClienteNombre());
                temp.setClientesId(cor.solicitud.getClientesId());
                temp.setEstatus(cor.correccion.getEstatus());
                temp.setEstatusSync(cor.correccion.getEstatusSync());
                temp.setCreatedAt(cor.correccion.getCreatedAt());
                if(cor.solicitud.getEtapa()==3) //para saber si es de cja
                {
                    if(cor.tipo!=null&&cor.tipo.equals("etiq")){
                        //es de caja y lo pongo en el consecutivo -1 es de cja
                        temp.setConsecutivo(-1);
                    }
                }
                if (cor.solicitud.getEtapa() > 2) {
                    //pongo el motivo
                    temp.setComentarios(cor.solicitud.getDescMostrar());
                } else
                    temp.setComentarios(cor.solicitud.getNombreTienda());
              //  temp.setConsecutivo(cor.solicitud.getNumFoto());
                informes.add(temp);


        }
        return informes;

    }
    @Override
    public void onClickVer(int informe, int etapainf) {
        Intent intento1=new Intent(getActivity(), BackActivity.class);
        intento1.putExtra(INFORMESEL, informe);
        intento1.putExtra(ARG_TIPOCONS, tipocons);
        //Constantes.ETAPAACTUAL=etapa;
       if(etapa==4) {
            if(tipocons.equals("rescor")){ //es correccion
                intento1.putExtra(BackActivity.ARG_FRAGMENT,BackActivity.OP_INFORMECOR);

            }else //es resumen de informe
                 intento1.putExtra(BackActivity.ARG_FRAGMENT, BackActivity.OP_VEREMPQ);
        }
        else
            if(etapa==6){
                intento1.putExtra(BackActivity.ARG_FRAGMENT, BackActivity.OP_RESUMENGASTO);


            }
            else
                 intento1.putExtra(BackActivity.ARG_FRAGMENT,BackActivity.OP_INFORMECOR); //informe generico
        startActivity(intento1);

    }

    @Override
    public void onClickVerCC(int idinforme) {
        Intent intento1=new Intent(getActivity(), BackActivity.class);
        intento1.putExtra(INFORMESEL, idinforme);

        //voy a resumen correccion calidad caja etiquetado
        intento1.putExtra(ARG_TIPOCONS, "rescorcaj");

        intento1.putExtra(BackActivity.ARG_FRAGMENT,BackActivity.OP_INFORMECOR);
     //   Bundle datosRecuperados = intento1.getExtras();
     //   Log.d(TAG, "en ver"+datosRecuperados.getString(ListaInformesEtaFragment.ARG_TIPOCONS));
     //   Log.d(TAG, "en ver"+datosRecuperados.getString(INFORMESEL));

        startActivity(intento1);

    }

    @Override
    public void onClickSubir(int informe, String tipo) {
        if(NavigationDrawerActivity.isOnlineNet(getContext())) {
            Constantes.SINCRONIZANDO=1;
            mListAdapter.notifyDataSetChanged();
            if(tipo.equals("e")) {
                Log.i(TAG, "onClickSubir preparando informe para subir tipo:"+tipo+" etapa:"+etapa+" informe"+informe);
                milog.grabarError(TAG,"onClickSubir ","preparando informe para subir tipo:"+tipo+" etapa:"+etapa+" informe"+informe);
                if(this.etapa==5) {
                    InformeEnvPaqEnv envio=npViewModel.prepararInformeEnvPaq(informe);
                    SubirInformeEnvTask miTareaAsincrona = new SubirInformeEnvTask(envio,getActivity());
                    miTareaAsincrona.execute();
                    subirFotosEnv(getActivity(),envio);
                }else
                if(this.etapa==6) {
                    NvoGastoViewModel niviewModel = new ViewModelProvider(requireActivity()).get(NvoGastoViewModel.class);

                    InformeGastoEnv envio=niviewModel.prepararInformeEnv(informe);
                    if(envio.getInformeEtapa().getEstatus()==6){ //es ajuste
                        SubirInformeGastoTask miTareaAsincrona = new SubirInformeGastoTask(envio,getActivity(),2);
                        miTareaAsincrona.execute();
                        subirFotosGasto(getActivity(), envio);

                    }else {
                        SubirInformeGastoTask miTareaAsincrona = new SubirInformeGastoTask(envio, getActivity(), 0);
                        miTareaAsincrona.execute();

                        subirFotosGasto(getActivity(), envio);
                    }
                }else {
                    InformeEtapaEnv informeEta = this.preparaInforme(informe);

                    SubirInformeEtaTask miTareaAsincrona = new SubirInformeEtaTask(informeEta, getActivity());
                    miTareaAsincrona.execute();
                    subirFotos(getActivity(),informeEta);
                }


             //   NuevoinformeFragment.subirFotos(getActivity(), informeenv);
            }else
            if(tipo.equals("action_selclitocor2")){//correccion
                //busco la correccion x el id
                Correccion corrsel=corViewModel.getCorreccionesxid(informe,Constantes.INDICEACTUAL,Constantes.ETAPAACTUAL);
                CorreccionEnvio envio=corViewModel.prepararEnvio(corrsel);
                SubirCorreccionTask miTareaAsincrona = new SubirCorreccionTask(envio,getActivity());
                miTareaAsincrona.execute();

                subirFotosCor(envio.getCorreccion().getId(),envio.getCorreccion().getRuta_foto1());


                if(envio.getCorreccion().getRuta_foto2()!=null&&envio.getCorreccion().getRuta_foto2().length()>1)
                    subirFotosCor(envio.getCorreccion().getId(),envio.getCorreccion().getRuta_foto2());
                if(envio.getCorreccion().getRuta_foto3()!=null&&envio.getCorreccion().getRuta_foto3().length()>1)
                    subirFotosCor(envio.getCorreccion().getId(),envio.getCorreccion().getRuta_foto3());
                if(envio.getCorreccion().getRuta_foto4()!=null&&envio.getCorreccion().getRuta_foto4().length()>1)
                    subirFotosCor(envio.getCorreccion().getId(),envio.getCorreccion().getRuta_foto4());


            }else
            if(tipo.equals("rescor")){//correccion
                //busco la correccion x el id
                Correccion corrsel=corViewModel.getCorreccionesxid(informe,Constantes.INDICEACTUAL,Constantes.ETAPAACTUAL);
                CorreccionEnvio envio=corViewModel.prepararEnvio(corrsel);
                SubirCorreccionTask miTareaAsincrona = new SubirCorreccionTask(envio,getActivity());
                miTareaAsincrona.execute();

                subirFotosCor(envio.getCorreccion().getId(),envio.getCorreccion().getRuta_foto1());


                if(envio.getCorreccion().getRuta_foto2()!=null&&envio.getCorreccion().getRuta_foto2().length()>1)
                    subirFotosCor(envio.getCorreccion().getId(),envio.getCorreccion().getRuta_foto2());
                if(envio.getCorreccion().getRuta_foto3()!=null&&envio.getCorreccion().getRuta_foto3().length()>1)
                    subirFotosCor(envio.getCorreccion().getId(),envio.getCorreccion().getRuta_foto3());
                if(envio.getCorreccion().getRuta_foto4()!=null&&envio.getCorreccion().getRuta_foto4().length()>1)
                    subirFotosCor(envio.getCorreccion().getId(),envio.getCorreccion().getRuta_foto4());


            }
        }else
            Toast.makeText(getActivity(), getString(R.string.sin_conexion), Toast.LENGTH_LONG).show();

    }

    @Override
    public void onClickSubirCC(int id) {
        Constantes.SINCRONIZANDO=1;
        mListAdapter.notifyDataSetChanged();
            //busco la correccion x el id
        List<CorEtiquetadoCajaDet> nuevasCor= corViewModel.getCorreccionesCDet(id);
        CorEtiquetadoCaja nvacor=corViewModel.getCorreccionesCxid(id,Constantes.INDICEACTUAL);
        CorEtiquetaCajaEnvio envio=corViewModel.prepararEnvioCC(nvacor,nuevasCor);
        SubirCorrEtiqCajaTask miTareaAsincrona = new SubirCorrEtiqCajaTask(envio,getActivity());
        miTareaAsincrona.execute();
        //necesito tiempo para no actualizar el estatus
        for(ImagenDetalle cor:envio.getImagenes()) {
            subirFotosCaj(getActivity(), cor.getId(), cor.getRuta());
        }


    }

    public  void subirFotosCor(int id, String ruta){

        //nuevo metodo de envio de foto
        Constraints restricciones = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build();

        // Pasar los IDs necesarios
        Data inputData = new Data.Builder()
                .putInt(UploadFotoWorker.EXTRA_IMAGE_ID, id)
                .putString(UploadFotoWorker.EXTRA_IMG_PATH, ruta)
                .putString(UploadFotoWorker.EXTRA_INDICE,Constantes.INDICEACTUAL)
                .putString(UploadFotoWorker.EXTRA_USUARIO, Constantes.CLAVEUSUARIO)
                .build();

        // Crear la petición
        OneTimeWorkRequest uploadRequest = new OneTimeWorkRequest.Builder(UploadFotoWorker.class)
                .setConstraints(restricciones)
                .setInputData(inputData)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 60, TimeUnit.SECONDS) // Reintentos inteligentes
                .build();

        // Encolar
        if(getActivity()!=null)
            WorkManager.getInstance(getActivity()).enqueue(uploadRequest);



    }

    public InformeEtapaEnv preparaInforme(int informeid){

        InformeEtapaEnv envio=new InformeEtapaEnv();
        //busco el informe

        envio.setInformeEtapa(npViewModel.getInformexId(informeid));
        envio.setClaveUsuario(Constantes.CLAVEUSUARIO);
        envio.setIndice(Constantes.INDICEACTUAL);
        envio.setInformeEtapaDet(npViewModel.getInformeDet(informeid));
        //busco caja det
        envio.setDetalleCaja(npViewModel.getdetalleCajaxInf(informeid));
        //busco las imagenes

            List<ImagenDetalle> imagenes=npViewModel.buscarImagenes(envio.getInformeEtapaDet());

            envio.setImagenDetalles(imagenes);


        return envio;
    }

    public  void subirFotos(Activity activity, InformeEtapaEnv informe){
        //las imagenes
            //busco la imagenes
            for(ImagenDetalle imagen:informe.getImagenDetalles()){
                //
                //subo cada una
                Intent msgIntent = new Intent(activity, SubirFotoService.class);
                msgIntent.putExtra(SubirFotoService.EXTRA_IMAGE_ID, imagen.getId());
                msgIntent.putExtra(SubirFotoService.EXTRA_IMG_PATH,imagen.getRuta());
                msgIntent.putExtra(SubirFotoService.EXTRA_INDICE,informe.getIndice());
                // Constantes.INDICEACTUAL
                milog2.grabarError(TAG,"subiendo fotos","  archivo:"+imagen.getRuta());

                msgIntent.setAction(SubirFotoService.ACTION_UPLOAD_ETA);

                //cambio su estatus a subiendo
                imagen.setEstatusSync(1);
                activity.startService(msgIntent);




            }



    }
    public  void subirFotosEnv(Activity activity, InformeEnvPaqEnv informe){
        //las imagenes
        //busco la imagenes
        for(ImagenDetalle imagen:informe.getImagenDetalles()){
            //
            //subo cada una
            Intent msgIntent = new Intent(activity, SubirFotoService.class);
            msgIntent.putExtra(SubirFotoService.EXTRA_IMAGE_ID, imagen.getId());
            msgIntent.putExtra(SubirFotoService.EXTRA_IMG_PATH,imagen.getRuta());
            msgIntent.putExtra(SubirFotoService.EXTRA_INDICE,informe.getIndice());
            // Constantes.INDICEACTUAL
            milog2.grabarError(TAG,"subirFotosEnvs",imagen.getRuta());

            msgIntent.setAction(SubirFotoService.ACTION_UPLOAD_ETA);

            //cambio su estatus a subiendo
            imagen.setEstatusSync(1);
            activity.startService(msgIntent);
            //cambio su estatus a subiendo

        }


    }

    public  void subirFotosGasto(Activity activity, InformeGastoEnv informe){
        //las imagenes
        //busco la imagenes
        for(ImagenDetalle imagen:informe.getImagenDetalles()){
            //
            //subo cada una
            Intent msgIntent = new Intent(activity, SubirFotoService.class);
            msgIntent.putExtra(SubirFotoService.EXTRA_IMAGE_ID, imagen.getId());
            msgIntent.putExtra(SubirFotoService.EXTRA_IMG_PATH,imagen.getRuta());
            msgIntent.putExtra(SubirFotoService.EXTRA_INDICE,informe.getIndice());
            // Constantes.INDICEACTUAL
            Log.d(TAG,"subiendo fotos"+activity.getLocalClassName());
            milog2.grabarError(TAG,"subirFotosGasto",imagen.getRuta());
            msgIntent.setAction(SubirFotoService.ACTION_UPLOAD_ETA);

            //cambio su estatus a subiendo
            imagen.setEstatusSync(1);
            activity.startService(msgIntent);
            //cambio su estatus a subiendo


        }

    }
    public  void subirFotosCaj(Activity activity, int id, String ruta){

        //subo cada una
        Intent msgIntent = new Intent(activity, SubirFotoService.class);
        msgIntent.putExtra(SubirFotoService.EXTRA_IMAGE_ID,id);
        msgIntent.putExtra(SubirFotoService.EXTRA_IMG_PATH,ruta);

        msgIntent.putExtra(SubirFotoService.EXTRA_INDICE,Constantes.INDICEACTUAL);
        // Constantes.INDICEACTUAL
        milog2.grabarError(TAG,"subiendo fotos caja",ruta);

        msgIntent.setAction(SubirFotoService.ACTION_UPLOAD_COR);
        activity.startService(msgIntent);

    }


    private void actualizarImagenes() {
        mViewModel.setUsuario(Constantes.CLAVEUSUARIO);
        mViewModel.setIndice(Constantes.INDICEACTUAL);
        alert=new LoadingAlert(getActivity());
        alert.startAlert();
        MutableLiveData<Boolean> observable=new MutableLiveData<>();
        observable.observe(getViewLifecycleOwner(), new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean aBoolean) {
                   alert.closeAlertDialog();
                   listainfs = mViewModel.cargarGastos(etapa, indice, 2);
                   Log.i(TAG,"finalizando");
                    listainfs.observe(getViewLifecycleOwner(), new Observer<List<InformeEtapa>>() {
                        @Override
                        public void onChanged(List<InformeEtapa> informeEtapas) {
                            Log. i(TAG,"a ver");
                            if(informeEtapas.size()<1){
                                mBinding.emptyStateText.setVisibility(View.VISIBLE);
                            }
                            mListAdapter.setInformeCompraList(informeEtapas);
                            mListAdapter.notifyDataSetChanged();
                        }
                    });
               }
            });
        String dirLog=getActivity().getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS).getPath();
        mViewModel.actualizarImagen(dirLog,observable);
    }
}