package com.example.comprasmu.ui.etiquetado;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;
import com.example.comprasmu.NavigationDrawerActivity;
import com.example.comprasmu.R;
import com.example.comprasmu.data.ComprasDataBase;
import com.example.comprasmu.data.dao.ListaCompraDao;
import com.example.comprasmu.data.modelos.DescripcionGenerica;
import com.example.comprasmu.data.modelos.ImagenDetalle;
import com.example.comprasmu.data.modelos.InformeEtapa;
import com.example.comprasmu.data.modelos.InformeEtapaDet;
import com.example.comprasmu.data.modelos.ListaCompra;
import com.example.comprasmu.data.remote.ListaCompraResponse;
import com.example.comprasmu.data.repositories.ListaCompraRepositoryImpl;
import com.example.comprasmu.ui.RevisarFotoActivity;
import com.example.comprasmu.ui.infetapa.NuevoInfEtapaActivity;
import com.example.comprasmu.ui.infetapa.NuevoInfEtapaViewModel;
import com.example.comprasmu.ui.listadetalle.ListaDetalleViewModel;
import com.example.comprasmu.ui.preparacion.NvaPreparacionViewModel;
import com.example.comprasmu.ui.tiendas.LoadingAlert;
import com.example.comprasmu.utils.ComprasLog;
import com.example.comprasmu.utils.ComprasUtils;
import com.example.comprasmu.utils.Constantes;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import com.example.comprasmu.utils.micamara.MiCamaraActivity;
import static android.app.Activity.RESULT_OK;

//las cajas se numeran x ciudad cliente
//ciudad x cajas 1,2,3 no importa el cliente
//ciudad y 1,2,3 no importa el cliente
public class NvoEtiquetadoFragment extends Fragment {

    private InformeEtapaDet detalleEdit;
    LinearLayout sv1, sv6, sv3, sv4, svotra;
    private static final String TAG = "NvoEtiquetadoFragment";
    Button aceptar1,  aceptar3, aceptar4, aceptar5, aceptar6, nvacaja;
    //eliminarCaja
    private long lastClickTime = 0;
    private boolean yaestoyProcesando = false;
    EditText txtrutaim, txtqr, txtcajaact, txtdescidfoto;
    TextView txtnumuestra, txtcajafoto;
    ImageView fotomos;
    private ImageButton btnrotar, btntomarf, btnqr;
    public int REQUEST_CODE_TAKE_PHOTO = 1;
    NuevoInfEtapaViewModel niviewModel;

    private View root;
    private NvaPreparacionViewModel mViewModel;
    private int informeSel;
    private int clienteSel;

    private String clienteNombreSel;
    private boolean issegundoinf; //para saber que es un segundo informe
    private boolean isCont;
    private InformeEtapa infomeEdit;
    int preguntaAct;
    private ListaDetalleViewModel lcViewModel;
    List<ListaCompra> listacomp;
    private static final int REQUEST_CODEQR = 345;
    int cajaini; //se usa para las cajas de la muestra
    int contmuestra, contmuint, contcajaf; //contador para fotos caja
    int totmuestras, totcajas; //cajaact
    private ArrayList<DescripcionGenerica> listaClientes;
    private boolean isEdicion;
    Spinner spcliente, spcaja;
    RecyclerView listaqr;
    ComprasLog milog;
    List<String> spinnerValues;
    ArrayAdapter<String> adaptercaja;
    private TextView txttotcaj;
    public final static String ARG_PREGACT = "comprasmu.ne_pregactp";
    public final static String ARG_ESEDI = "comprasmu.ne_esedip";
    public final static String ARG_INFORMEDET = "comprasmu.ne_infdet";
    public final static String ARG_INFORMESEL = "comprasmu.neinfsel";
    public String ciudadInf;
    public String[] descripfoto = {"FOTO CALIDAD DE CAJA CARA A", "FOTO CALIDAD DE CAJA CARA B", "FOTO ACOMODO DE MUESTRAS DENTRO DE CAJA"};
    public int[] descripcionid = {12, 13, 14};
    private int cajainif;
    private Button btnreubicar;
    int etapa=3;
    private LoadingAlert alert;
    private LiveData<ListaCompraResponse> listaCompraResponse;
    ListaCompraRepositoryImpl lcrepository;
    public NvoEtiquetadoFragment() {

    }

    public static NvoEtiquetadoFragment newInstance() {
        return new NvoEtiquetadoFragment();
    }

    @SuppressLint("ResourceType")
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        root = inflater.inflate(R.layout.fragment_nvoetiq, container, false);
        sv1 = root.findViewById(R.id.llnepreg1);
        sv6 = root.findViewById(R.id.llnepre6);
        sv3 = root.findViewById(R.id.llnepreg3);
        sv4 = root.findViewById(R.id.llrepre4);
        txttotcaj = root.findViewById(R.id.txtnetotcaj);
        txtcajafoto = root.findViewById(R.id.txtnecajafoto);
        svotra = root.findViewById(R.id.llnebotones);
        //  svcoin = root.findViewById(R.id.llnecoincide);
        aceptar1 = root.findViewById(R.id.btnneac1);
        //  aceptar2 = root.findViewById(R.id.btnneac2);
        aceptar3 = root.findViewById(R.id.btnneac3);
        aceptar4 = root.findViewById(R.id.btnneac4);
        aceptar5 = root.findViewById(R.id.btnneac5);
        aceptar6 = root.findViewById(R.id.btnneacep6);
        btnreubicar= root.findViewById(R.id.btnnereubicar);

        nvacaja = root.findViewById(R.id.btnnecajamas);
        // eliminarCaja = root.findViewById(R.id.btnneelimcaj);
        //    selplanta = root.findViewById(R.id.btnneselplanta);

        btnrotar = root.findViewById(R.id.btnnerotar1);

        btntomarf = root.findViewById(R.id.btnnefoto);

        // listaqr = root.findViewById(R.id.rvnelisqr);
        btnqr = root.findViewById(R.id.btnneobtqr);

        niviewModel = new ViewModelProvider(requireActivity()).get(NuevoInfEtapaViewModel.class);

        mViewModel = new ViewModelProvider(requireActivity()).get(NvaPreparacionViewModel.class);
        lcViewModel = new ViewModelProvider(this).get(ListaDetalleViewModel.class);
        milog = ComprasLog.getSingleton();
        contcajaf=1;
        sv1.setVisibility(View.GONE);
        sv6.setVisibility(View.GONE);
        sv3.setVisibility(View.GONE);
        sv4.setVisibility(View.GONE);
        //limpio variables no se donde se quedan
        mViewModel.setNvoinforme(null);
        mViewModel.setIdNuevo(0);
        mViewModel.preguntaAct=0;
        svotra.setVisibility(View.GONE);

        fotomos = root.findViewById(R.id.ivnefotomue);

        txtrutaim = root.findViewById(R.id.txtneruta);
        txtnumuestra = root.findViewById(R.id.txtnemuestra);
        txtdescidfoto = root.findViewById(R.id.txtnedescfotoid);

        // pcoincide=root.findViewById(R.id.sinonecoincide);
        // potra=root.findViewById(R.id.sinoneotramu);
        spcliente = root.findViewById(R.id.spneplanta);
        spcaja = root.findViewById(R.id.spnecaja);

        txtcajaact = root.findViewById(R.id.txtnecajaact);
        try {
            if (getArguments() != null) {
                // Log.d(TAG,"aqui");
                this.preguntaAct = getArguments().getInt(ARG_PREGACT);
                this.informeSel = getArguments().getInt(ARG_INFORMESEL);
                // mViewModel.setIdNuevo(this.informeSel);
                //BUSCAR DETALLE EDIT SI ES DIFERENTE DE NULL
                int detid = getArguments().getInt(ARG_INFORMEDET);
                InformeEtapaDet det = mViewModel.getDetalleEta(detid);
                if (det != null)
                    this.detalleEdit = det;


                this.isEdicion = getArguments().getBoolean(ARG_ESEDI);
                Log.d(TAG,"is edicion "+isEdicion);
            }
            ListaCompraDao listaCompraDao= ComprasDataBase.getInstance(getContext()).getListaCompraDao();
            lcrepository=ListaCompraRepositoryImpl.getInstance(listaCompraDao);
            contmuestra = 1;
            contmuint = 1;
            cajaini = 1;
            totcajas = 0;
            //  txtcajaact=root.findViewById(R.id.txtnenumcaja);
            Log.d(TAG,"creando etiquetado ");
            txtqr = root.findViewById(R.id.txtneqr);
            // potra.setmLabel("¿INCLUIRAS OTRA MUESTRA EN ESTA CAJA?");
            // txttotmues.setText("TOTAL MUESTRAS: 2");
            //  txttotmues.setVisibility(View.GONE);
            // txtcajaact.setVisibility(View.GONE);
            //deshabilito botones de aceptar
            aceptar1.setEnabled(false);
            // aceptar2.setEnabled(false);
            aceptar3.setEnabled(false);
            aceptar4.setEnabled(false);
            aceptar5.setEnabled(false);

            txtqr.setFilters(new InputFilter[]{new InputFilter.AllCaps()});

            txtqr.addTextChangedListener(new BotonTextWatcher(aceptar4));

            //   txtnumcajas.addTextChangedListener(new BotonTextWatcher(aceptar2));

            adaptercaja = new ArrayAdapter<>(getActivity(), android.R.layout.simple_spinner_dropdown_item, spinnerValues);

            spcliente.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parentView, View selectedItemView, int position, long id) {
                    aceptar1.setEnabled(true);
                }

                @Override
                public void onNothingSelected(AdapterView<?> parentView) {
                    // your code here
                }

            });

            btnqr.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    iniciarLecQR();
                }

            });
            btnreubicar.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    iraReubicar();
                }
            });
            aceptar1.setEnabled(false);
            if (preguntaAct == 0)
                preguntaAct = 1;
            mViewModel.preguntaAct = preguntaAct;
            if (!isEdicion && preguntaAct < 2 && mViewModel.getIdNuevo() == 0) {
                //es nuevo
                //reviso si ya tengo uno abierto
                InformeEtapa informeEtapa = mViewModel.getInformePend(Constantes.INDICEACTUAL, 3);

                if (informeEtapa != null) {

                    AlertDialog.Builder dialogo1 = new AlertDialog.Builder(getActivity());
                    dialogo1.setTitle(R.string.atencion);
                    dialogo1.setMessage(R.string.informe_abierto);
                    dialogo1.setCancelable(false);
                    dialogo1.setPositiveButton(R.string.aceptar, new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialogo1, int id) {
                            //lo mando a continuar
                            getActivity().finish();

                        }
                    });

                    dialogo1.show();
                }
            }
            milog.grabarError(TAG + " o x aca");
            //busco si tengo varias plantas
            ciudadInf = Constantes.CIUDADTRABAJO;

            //busco los clientes x ciudad
            listacomp = lcViewModel.getTodosCliByIndiceCdSimplxet(Constantes.CIUDADTRABAJO, this.etapa);
            Log.d(TAG, "PLANTA" + ciudadInf + "ss" + mViewModel.getIdNuevo() + "--" + listacomp.size());

            //veo si ya tengo informes
            Integer[] clientesprev = mViewModel.tieneInforme(3);

            if (mViewModel.getIdNuevo() == 0) {
                //reviso si ya tengo uno abierto
                if (!isEdicion && preguntaAct < 1) {
                    InformeEtapa informeEtapa = mViewModel.getInformePend(Constantes.INDICEACTUAL, Constantes.ETAPAACTUAL);
                    Log.d(TAG, "buscando pend");
                    if (informeEtapa != null) {
                        Log.d(TAG, "encontré 1");
                        AlertDialog.Builder dialogo1 = new AlertDialog.Builder(getActivity());
                        dialogo1.setTitle(R.string.atencion);
                        dialogo1.setMessage(R.string.informe_abierto);
                        dialogo1.setCancelable(false);
                        dialogo1.setPositiveButton(R.string.aceptar, new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialogo1, int id) {
                                //lo mando a continuar
                                getActivity().finish();

                            }
                        });

                        dialogo1.show();
                    }

                }

                actualizarListaCompra();
                listaCompraResponse.observe(getViewLifecycleOwner(), listaCompraResponse -> {
                    alert.closeAlertDialog();
                    milog.info(TAG, "oncreate","volvi de actualizar lista"+listaCompraResponse);
                    convertirLista(listacomp, clientesprev);
                    if (listaClientes.size() > 1) {
                        //tengo varios clientes
                        preguntaAct = 1;

                        cargarPlantas(listaClientes, "");

                        mViewModel.variasClientes = true;
                        sv1.setVisibility(View.VISIBLE);
                        aceptar1.setEnabled(true);
                    } else if (listaClientes.size() > 0) {
                        preguntaAct = 2;

                        sv3.setVisibility(View.VISIBLE);
                        mViewModel.variasClientes = false;
                        clienteSel = listacomp.get(0).getClientesId();
                        clienteNombreSel = listacomp.get(0).getClienteNombre();
                        //si es segundo informe por reactivacion


                        //veo si ya tengo un informe
                        InformeEtapa primero = mViewModel.tieneInforme(3, Constantes.CIUDADTRABAJO, clienteSel);
                        if (primero != null && primero.getEstatus() == 2) {
                            issegundoinf = true;
                            //busco la ultima muestra
                            InformeEtapaDet ultima = mViewModel.getUltimaMuestraEtiq(primero.getId());
                            if (ultima != null)
                                contmuestra = 1;
                            //calculo total de muestras
                            totmuestras = mViewModel.getTotalMuestrasxCliXcd(clienteSel, Constantes.CIUDADTRABAJO);
                            totmuestras=totmuestras-primero.getTotal_muestras();
                        }else
                        {
                            totmuestras = mViewModel.getTotalMuestrasxCliXcd(clienteSel, Constantes.CIUDADTRABAJO);

                        }

                        InformeEtapa informetemp = new InformeEtapa();
                        informetemp.setClienteNombre(clienteNombreSel);
                        informetemp.setClientesId(clienteSel);
                        informetemp.setCiudadNombre(Constantes.CIUDADTRABAJO);
                        informetemp.setIndice(Constantes.INDICEACTUAL);
                        informetemp.setTotal_muestras(totmuestras);
                        ((NuevoInfEtapaActivity) getActivity()).actualizarBarraEtiq(informetemp);
                    }
                        });
            }
            if (isEdicion) { //busco el informe

                //busco el informe y el detalle
                infomeEdit = mViewModel.getInformexId(informeSel);
                preguntaAct = 3;
                mViewModel.preguntaAct = 3;
                if (listaClientes != null && listaClientes.size() > 0)
                    cargarPlantas(listaClientes, infomeEdit.getClientesId() + "");

                //busco la lista de compra y si es reactivacion
                List<ListaCompra> listaCompraSel=niviewModel.getAllByCiudadClienteEtaSim(lcrepository,Constantes.CIUDADTRABAJO,infomeEdit.getClientesId(),3);
                for (ListaCompra listaCompraAct: listaCompraSel
                     ) {

                    if (listaCompraAct.getLis_reactivado() == null || listaCompraAct.getLis_reactivado() != 4) //si no es reactivacion despues de envio
                    {
                        //busco el informe anterior
                        InformeEtapa primero = mViewModel.tieneInforme(3, Constantes.CIUDADTRABAJO, clienteSel);
                        if (primero != null && primero.getEstatus() == 2) {
                            issegundoinf = true;
                            totmuestras = mViewModel.getTotalMuestrasxCliXcd(clienteSel, Constantes.CIUDADTRABAJO);
                            totmuestras = totmuestras - primero.getTotal_muestras();
                        }
                    }
                }
                if(!issegundoinf)
                    totmuestras = mViewModel.getTotalMuestrasxCliXcd(infomeEdit.getClientesId(), Constantes.CIUDADTRABAJO);
                infomeEdit.setTotal_muestras(totmuestras);

                ((NuevoInfEtapaActivity) getActivity()).actualizarBarraEtiq(infomeEdit);
                mViewModel.setIdNuevo(informeSel);

                //totmuestras = infomeEdit.getTotal_muestras();
                clienteSel = infomeEdit.getClientesId();
                //  totcajas=mViewModel.getu
                //veo si es de muestra o de cja
                if (detalleEdit != null && detalleEdit.getDescripcionId() > 11) {

                    capturarFotoCaja();
                } else
                    mostrarCapMuestra();


            }
            if (preguntaAct > 1) //ya tengo planta y cliente
            {
                cargarListaCajas();
            }

            if (detalleEdit != null) {

                spcaja.setSelection(adaptercaja.getPosition(detalleEdit.getNum_caja() + ""));

            }
            aceptar1.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {

                    DescripcionGenerica opcionsel = (DescripcionGenerica) spcliente.getSelectedItem();
                    if (opcionsel != null) {
                        //busco par de id, cliente
                        //String[] aux = opcionsel.getDescripcion().split(",");
                        clienteSel = opcionsel.getId();
                        clienteNombreSel = opcionsel.getNombre();
                        //busco el total de muestras
                        totmuestras = mViewModel.getTotalMuestrasxCliXcd(clienteSel, Constantes.CIUDADTRABAJO);
                        InformeEtapa temp = new InformeEtapa();
                        temp.setClienteNombre(clienteNombreSel);
                        temp.setClientesId(clienteSel);
                        temp.setCiudadNombre(Constantes.CIUDADTRABAJO);
                        temp.setIndice(Constantes.INDICEACTUAL);
                        temp.setTotal_muestras(totmuestras);
                        ((NuevoInfEtapaActivity) getActivity()).actualizarBarraEtiq(temp);
                        avanzar();
                    }
                }
            });
     /*  aceptar2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {


            }
        });*/
            aceptar3.setOnClickListener(new View.OnClickListener() { //foto
                @Override
                public void onClick(View view) {
                    Log.d(TAG, "EN ACEptar 3");
                    guardarInf();

                }
            });
            aceptar4.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    avanzar();

                }
            });
            aceptar5.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    avanzar();

                }
            });
            nvacaja.setOnClickListener(new View.OnClickListener() { //coincide
                @Override
                public void onClick(View view) {
                    nvacaja();

                }
            });

            aceptar6.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    aceptar1.setEnabled(false);

                    avanzar();


                }
            });


            btnrotar.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    rotar(R.id.txtneruta);
                }
            });

            btntomarf.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    tomarFoto(1);
                }
            });

            //  txtcajaact.setText("CAJA "+contcaja);
            txtnumuestra.setText("MUESTRA " + contmuestra);
            //    Log.d(TAG,"ando aqi");
            mViewModel.preguntaAct = preguntaAct;
        }catch(Exception ex){
            ex.printStackTrace();
            milog.grabarError(TAG,"oncreate",ex.getMessage());
        }
        return root;
    }


public void iraReubicar(){
    Intent intento1 = new Intent(getActivity(), NavigationDrawerActivity.class);
    intento1.putExtra(NavigationDrawerActivity.NAVINICIAL,"nav_reubicetiq");
    startActivity(intento1);
    getActivity().finish();
}

    //el total de cajas si es x ciudad cliente
    public void cargarListaCajas() {
        int totxciu = mViewModel.getTotCajasEtiqxCli(ciudadInf,clienteSel);
        spinnerValues = new ArrayList<>();

        if (totxciu == 0) {

            cajaini =1;
            spinnerValues.add(1 + "");
        } else { //ya tengo cajas pero no es dicion busco de ese cliente
            List<InformeEtapaDet> listacajas = mViewModel.listaCajasEtiqxCdCli(ciudadInf,clienteSel);
            if (listacajas != null) {


                Log.d(TAG, clienteSel + "numcajas ll" + listacajas.size());
                if (listacajas.size() > 0) { //las numeracion que ya tengo
                    totcajas=listacajas.size();
                    cajaini =totxciu;
                    for (InformeEtapaDet det : listacajas
                    ) {
                        spinnerValues.add(det.getNum_caja() + "");
                     //   cajaini = det.getNum_caja();
                    }
                } else { //cambié de cliente

                    cajaini = totxciu + 1; //para saber la sig caja
                    spinnerValues.add(cajaini + "");
                    totcajas=0;
                }
            } else { //cambié de cliente

                cajaini = totxciu + 1; //para saber la sig caja
                spinnerValues.add(cajaini + "");
                totcajas=0;
            }

        }

        Log.d(TAG, "caja ini " + cajaini);
      /*  for(int i=1;i<=contcaja;i++) {
            spinnerValues.add(i+"");
        }*/


        adaptercaja = new ArrayAdapter<>(getActivity(), android.R.layout.simple_spinner_dropdown_item, spinnerValues);
        spcaja.setAdapter(adaptercaja);
    }

    public void nvacaja() {
        cajaini++;
        spinnerValues.add(cajaini + "");
        adaptercaja.notifyDataSetChanged();
        spcaja.performClick();
        //  preguntaAct=2;
        //  txtcajaact.setText("CAJA "+contcaja);
        //avanzar();
    }

    public void eliminarCaja() {
        Log.d(TAG, "cajas" + cajaini);
        if (cajaini > 1) {
            //reviso que no haya muestras, primero qu reubique
            List<InformeEtapaDet> det = mViewModel.getDetEtaxCaja(mViewModel.getIdNuevo(), 3, cajaini);
            if (det != null && det.size() > 0) {
                AlertDialog.Builder dialogo1 = new AlertDialog.Builder(getActivity());
                dialogo1.setTitle(R.string.atencion);
                dialogo1.setMessage(R.string.esta_caja);
                dialogo1.setCancelable(false);
                dialogo1.setPositiveButton(R.string.aceptar, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialogo1, int id) {
                        //lo mando a continuar
                        dialogo1.cancel();
                        return;

                    }
                });

                dialogo1.show();

            } else {
                cajaini--;
                spinnerValues.remove(spinnerValues.size() - 1);
                adaptercaja.notifyDataSetChanged();
            }
        }
        //  preguntaAct=2;
        //  txtcajaact.setText("CAJA "+contcaja);
        //avanzar();
    }

    public void avanzar() {
        Log.d(TAG, "--" + preguntaAct+"--"+mViewModel.getNvoinforme());
        Log.d(TAG, "ananza"+ contcajaf+" <="+ totcajas);


        switch (preguntaAct) {
            case 1: //sel cliente


                // txtcajaact.setVisibility(View.VISIBLE);
                txtnumuestra.setVisibility(View.VISIBLE);
                sv1.setVisibility(View.GONE);
                // txttotmues.setVisibility(View.VISIBLE);
                sv3.setVisibility(View.VISIBLE);
                preguntaAct = preguntaAct + 1;
                //veo si ya tengo un informe
                InformeEtapa primero=mViewModel.tieneInforme(3,Constantes.CIUDADTRABAJO,clienteSel);
                if(primero!=null){
                    issegundoinf=true;
                    //busco la ultima muestra
                    InformeEtapaDet ultima = mViewModel.getUltimaMuestraEtiq(primero.getId());
                   if(ultima!=null)
                        contmuestra = ultima.getNum_muestra()+1;
                }
                cargarListaCajas();
                break;
            case 2: //foto
                cargarListaCajas();
                sv3.setVisibility(View.GONE);

                sv4.setVisibility(View.VISIBLE);
                preguntaAct = preguntaAct + 1;
                break;
            case 3: //qr
                String qr=txtqr.getText().toString();
                if(validarQr(qr)) {
                    //sv3.setVisibility(View.GONE);
                    sv4.setVisibility(View.GONE);


                    preguntaAct = 4;
                    //pido caja
                    sv6.setVisibility(View.VISIBLE);
                }

                break;
            case 4: //numcaja

                sv6.setVisibility(View.GONE);
                try {
                    guardarDet();
                }catch (Exception ex){
                    sv6.setVisibility(View.VISIBLE);
                  return;
                }
                Log.d(TAG, contmuestra + "--" + totmuestras);
                isEdicion = false;
                if (contmuestra <= totmuestras) {
                    preguntaAct = 2;
                    capturarMuestra();

                } else {
                    preguntaAct = 5;
                    //todo aqui validacion consecutivos
                    if(!validasSecuenciaCaj()){
                        svotra.setVisibility(View.VISIBLE);
                        return;
                    }
                    if(validarCajasVacias()){
                        Toast.makeText(getActivity(), "Las cajas vacías se eliminarán", Toast.LENGTH_SHORT).show();

                    }
                    capturarFotoCaja();
                    break;
                }

                break;


        }

        mViewModel.preguntaAct = preguntaAct;
    }

    public void capturarMuestra() {
        sv3.setVisibility(View.VISIBLE);
        preguntaAct = 2;
        mViewModel.preguntaAct = preguntaAct;

    }

    public void capturarFotoCaja() {
        if(alert!=null)
            alert.closeAlertDialog();
        Bundle args = new Bundle();
        args.putInt(NvoEtiquetadoFragment.ARG_PREGACT,5 );
        args.putBoolean(NvoEtiquetadoFragment.ARG_ESEDI,this.isEdicion);

        args.putInt(NvoEtiquetadoFragment.ARG_INFORMESEL,mViewModel.getIdNuevo());
        Log.d(TAG,"aqui"+mViewModel.getIdNuevo());
        NvoEtiqCajaFragment nvofrag = new NvoEtiqCajaFragment();
        nvofrag.setArguments(args);

        //busco la pregunta actual en la decripcion

        // args.putInt(NvoEtiquetadoFragment.ARG_INFORMEDET,det.getId() );

        FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
// Definir una transacción
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
// Remplazar el contenido principal por el fragmento
        fragmentTransaction.replace(R.id.continfeta_fragment, nvofrag);
        //     fragmentTransaction.addToBackStack(null);
// Cambiar
        fragmentTransaction.commit();

    }
   /* public void buscarQrCap(int numCaja){
       // listaqr.setAdapter(null);
        List<InformeCompraDetalle> prods=mViewModel.buscarProdsxQr(mViewModel.getIdNuevo(),3,numCaja);

        DescripcionGenericaAdapter mListAdapter = new DescripcionGenericaAdapter();

        listaqr.setLayoutManager(new LinearLayoutManager(getActivity()));
        listaqr.setHasFixedSize(true);
        mListAdapter.setmDescripcionGenericaList(deCompraADesc(prods));
        listaqr.setAdapter(mListAdapter);
        listaqr.setVisibility(View.VISIBLE);

    }*/

    //devuelve verdadero si no existe el qr en el informe de etiquetado
    public boolean validarQr(String qr) {
        // listaqr.setAdapter(null);
        InformeEtapaDet prods = mViewModel.buscarDetxQr(qr);
        if(prods!=null&&detalleEdit!=null)
            Log.d(TAG,prods.getId()+"--"+detalleEdit.getId()+" "+isEdicion);
        if(prods!=null&&detalleEdit!=null&&prods.getId()==detalleEdit.getId()&&isEdicion){
            //es el mismo
        }else
        if (prods != null) {
            Toast.makeText(getActivity(), getString(R.string.ya_existe_qr), Toast.LENGTH_LONG).show();
            return false;
        }
        //revisa si hay muestra
        if(mViewModel.validarQrCompra(qr))
            return true;
        Toast.makeText(getActivity(), getString(R.string.no_hay_muestra), Toast.LENGTH_LONG).show();
        return false;
    }

    public boolean validasSecuenciaCaj(){
        List<InformeEtapaDet> cajas=mViewModel.listaCajasEtiqxCdCli(ciudadInf,clienteSel);
        int i=1;
        for (InformeEtapaDet caja:cajas) {
            if(caja.getNum_caja()==i)
                i++;
            else
                return false;

        }
        return true;
    }
    //si hhay cajas vacias devuelve true
    public boolean validarCajasVacias(){

        for (String caja:spinnerValues) {
            int numcaja=0;
            try {
                 numcaja = Integer.parseInt(caja);
            }catch(NumberFormatException ex){
                milog.grabarError(TAG+".validarCajasVacias "+ex.getMessage());
            }
            //busco si hay muestras
            List<InformeEtapaDet> cajas=mViewModel.getDetEtaxCaja(mViewModel.getIdNuevo(),3,numcaja);

            if(cajas==null||cajas.size()<1)
              return true;

        }
        return false;
    }


    public void mostrarCapMuestra() {
        sv1.setVisibility(View.GONE);
        sv6.setVisibility(View.GONE);
        sv3.setVisibility(View.VISIBLE);
        //  txtcajaact.setVisibility(View.VISIBLE);
        preguntaAct = 2;
        ImagenDetalle foto;
        mViewModel.preguntaAct = preguntaAct;
        if (detalleEdit != null) {
            //busco en la bd para regresar a la primer muestra
            foto = mViewModel.getFoto(Integer.parseInt(detalleEdit.getRuta_foto()));
            txtrutaim.setText(foto.getRuta());
            Bitmap bitmap1 = ComprasUtils.decodeSampledBitmapFromResource(getActivity().getExternalFilesDir(Environment.DIRECTORY_PICTURES) + "/" + foto.getRuta(), 80, 80);
            fotomos.setImageBitmap(bitmap1);
            fotomos.setVisibility(View.VISIBLE);
            btnrotar.setVisibility(View.VISIBLE);
            aceptar3.setEnabled(true);
            txtqr.setText(detalleEdit.getQr());
            contmuestra = detalleEdit.getNum_muestra();
            contmuint = 1;
            //alta saber el numero total de cajas
            //    contcaja=detalleEdit.getNum_caja();

            //  txtcajaact.setText("CAJA "+contcaja);


            // totcajas=infomeEdit.getTotal_cajas();
        } else {
            //busco en la bd para regresar a la primer muestra
            List<InformeEtapaDet> informeEtapaDet = mViewModel.getDetEtaxCaja(mViewModel.getIdNuevo(), 3, cajaini);
            Log.e(TAG, "total" + informeEtapaDet.size());
            if (informeEtapaDet != null && informeEtapaDet.size() > 0) {
                //   detalleEdit = informeEtapaDet.get(0);
                // txtrutaim.setText(detalleEdit.getRuta_foto());
                //  Bitmap bitmap1 = ComprasUtils.decodeSampledBitmapFromResource(detalleEdit.getRuta_foto(),80,80);
                //  fotomos.setImageBitmap(bitmap1);
                // txtqr.setText(detalleEdit.getQr());
                contmuestra = informeEtapaDet.get(0).getNum_muestra();
                contmuint = contmuestra;
            }
            spinnerValues = new ArrayList<>();

        }
        Log.e(TAG, "--" + contmuestra);
        //actualizo vista
        txtnumuestra.setText("MUESTRA " + contmuestra);
    }

    public void atras(){
        Log.d(TAG,"**atras contf"+contcajaf+"--"+isEdicion);
        isEdicion=true; //siempre es edicion
        switch (preguntaAct){
            case 3: //qr
                sv3.setVisibility(View.VISIBLE);
                svotra.setVisibility(View.GONE);
                sv4.setVisibility(View.GONE);
                preguntaAct=preguntaAct-1;
                mViewModel.preguntaAct=preguntaAct;
                break;
            //  sv6.setVisibility(View.VISIBLE);
            //  sv3.setVisibility(View.GONE);
            //   txtcajaact.setVisibility(View.GONE);

            case 4://caja
                sv4.setVisibility(View.VISIBLE);
                sv6.setVisibility(View.GONE);
                svotra.setVisibility(View.GONE);
                preguntaAct=preguntaAct-1;
                mViewModel.preguntaAct=preguntaAct;
                break;

        }
        Log.d(TAG,"**"+preguntaAct);

    }

    public void mostrarlayout(){
        switch (preguntaAct){
            case 1:
                sv1.setVisibility(View.GONE);
                sv6.setVisibility(View.VISIBLE);
                break;
            case 2:
                sv6.setVisibility(View.GONE);
                sv3.setVisibility(View.VISIBLE);
                break;
            case 3:
                sv3.setVisibility(View.GONE);
                sv4.setVisibility(View.VISIBLE);
                break;
            case 4:
                sv4.setVisibility(View.GONE);

                break;
            case 5:

                break;
        }
    }
    public void guardarInf(){
        try {
            lastClickTime = 0;
            //  totcajas = 0;

            //totcajas =Integer.parseInt(txtnumcajas.getText().toString());
            milog.grabarError(TAG,"guardar inf variables: ",preguntaAct+"--"+isEdicion+"--"+mViewModel.getNvoinforme()+"--"+contmuestra);
            if (preguntaAct == 2 && !isEdicion&&mViewModel.getNvoinforme()==null&&contmuestra==1) {
                Log.d(TAG, "creando nvo inf");
                milog.grabarError(TAG,"guardar inf ", "creando nvo inf");
                //creo el informe
                mViewModel.setIdNuevo(mViewModel.insertarEtiq(Constantes.INDICEACTUAL, clienteNombreSel,clienteSel,0,totmuestras,ciudadInf));
              //  ((NuevoInfEtapaActivity)getActivity()).actualizarBarraEtiq(mViewModel.getNvoinforme());

            }else
            if (preguntaAct == 2 && !isEdicion&&mViewModel.getNvoinforme()==null&&issegundoinf&&contmuestra==1) {
                Log.d(TAG, "creando segundo inf");
                milog.grabarError(TAG,"guardar inf ","creando segundo inf");
                //creo el informe
                mViewModel.setIdNuevo(mViewModel.insertarEtiq(Constantes.INDICEACTUAL, clienteNombreSel,clienteSel,0,totmuestras,ciudadInf));
                //  ((NuevoInfEtapaActivity)getActivity()).actualizarBarraEtiq(mViewModel.getNvoinforme());

            }
            if(mViewModel.getIdNuevo()<1)
            {

                Toast.makeText(getContext(),"Hubo un error al guardar intente de nuevo",Toast.LENGTH_LONG).show();
                return;
            }

        }catch (Exception ex){
            ex.printStackTrace();
            Log.e(TAG,"Algo salió mal al guardarInf"+ex.getMessage());
            milog.grabarError(TAG,"guardar inf ",ex.getMessage());
            Toast.makeText(getContext(),"Hubo un error al guardar intente de nuevo",Toast.LENGTH_SHORT).show();
            return;
        }

        aceptar1.setEnabled(true);
        avanzar();
    }
    public void guardarDet() throws Exception {
        try{
            String rutafoto = null;
            String qr = null;


            rutafoto=txtrutaim.getText().toString();
            qr=txtqr.getText().toString();

            String opcionsel = (String) spcaja.getSelectedItem();
            int numcaja = Integer.parseInt(opcionsel);


          //  mViewModel.setIdNuevo(0);


            if(isEdicion&&detalleEdit!=null){
                mViewModel.actualizarEtiqDet(mViewModel.getIdNuevo(),11,"foto_etiqueta",rutafoto,detalleEdit.getId(),numcaja,qr,contmuestra,detalleEdit.getRuta_foto(),Constantes.INDICEACTUAL);
                isEdicion=false;

            }else
            if(mViewModel.getIdNuevo()>0)
                //guardo el detalle
                mViewModel.insertarEtiqDet(mViewModel.getIdNuevo(),11,"foto_etiqueta",rutafoto,0,numcaja,qr,contmuestra,Constantes.INDICEACTUAL);
           else{

                   milog.grabarError(TAG ,"guardarDet","Hubo un error al guardarDet informe sel se perdió");

                   Toast.makeText(getContext(),"Hubo un error al guardar intente de nuevo",Toast.LENGTH_LONG).show();
                   throw new Exception("Hubo un error al guardar intente de nuevo");

            }
            //limpio campos
            txtrutaim.setText("");
            fotomos.setImageBitmap(null);
            fotomos.setVisibility(View.GONE);
            btnrotar.setVisibility(View.GONE);
            aceptar3.setEnabled(false);
            aceptar4.setEnabled(false);
            txtqr.setText("");
            detalleEdit=null;
            //muevo contadores
            contmuestra++;
            contmuint++;
            //actualizo vista
            txtnumuestra.setText("MUESTRA "+contmuestra);
        }catch (Exception ex){
            ex.printStackTrace();
            milog.grabarError(TAG ,"guardarDet","Algo salió mal al guardarDet"+ex.getMessage());
            Log.e(TAG,"Algo salió mal al guardarDet"+ex.getMessage());
            Toast.makeText(getContext(),"Hubo un error al guardar intente de nuevo",Toast.LENGTH_SHORT).show();
            throw new Exception("Hubo un error al guardar intente de nuevo");
        }

    }

    public void rotar(int idcampo){
        EditText txtruta = root.findViewById(idcampo);
        String foto=txtruta.getText().toString();
        if(ComprasUtils.getAvailableMemory(getActivity()).lowMemory)
        {
            Toast.makeText(getActivity(), "No hay memoria suficiente para esta accion", Toast.LENGTH_SHORT).show();

            return;
        }else
        {

            RevisarFotoActivity.rotarImagen(getActivity().getExternalFilesDir(Environment.DIRECTORY_PICTURES) + "/" +foto,fotomos);

        }
    }

    String nombre_foto;
    File archivofoto;
    public void tomarFoto(int REQUEST_CODE){
        REQUEST_CODE_TAKE_PHOTO=REQUEST_CODE;
        if(ComprasUtils.getAvailableMemory(getActivity()).lowMemory)
        {
            Toast.makeText(getActivity(), "No hay memoria suficiente para esta accion", Toast.LENGTH_SHORT).show();

            return;
        }else {
            Activity activity = this.getActivity();
            Intent intento1 = new Intent(getContext(), MiCamaraActivity.class);
            SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd_HHmmss");

            String dateString = format.format(new Date());
            String state = Environment.getExternalStorageState();

            File baseDirFile;
            if (Environment.MEDIA_MOUNTED.equals(state)) {
                baseDirFile = getActivity().getExternalFilesDir(Environment.DIRECTORY_PICTURES);
                if (baseDirFile == null) {
                    Toast.makeText(activity, "No se encontró almacenamiento externo", Toast.LENGTH_SHORT).show();
                    return;
                }
            } else {
                Toast.makeText(activity, "No se encontró almacenamiento externo", Toast.LENGTH_SHORT).show();
                return;
            }
            //  baseDir = baseDirFile.getAbsolutePath();

            try {
                nombre_foto = "img_" + Constantes.CLAVEUSUARIO + "_" + dateString + ".jpg";
                archivofoto = new File(baseDirFile, nombre_foto);
                Log.e(TAG, "****" + archivofoto.getAbsolutePath());
            } catch (Exception ex) {
                ex.printStackTrace();
                milog.grabarError(TAG ,"tomarFoto","Algo salió mal al guardarDet"+ex.getMessage());

                Toast.makeText(activity, "No se encontró almacenamiento externo", Toast.LENGTH_SHORT).show();
                return;

            }
            Uri photoURI = FileProvider.getUriForFile(activity,
                    "com.example.comprasmu.fileprovider",
                    archivofoto);
            intento1.putExtra(MediaStore.EXTRA_OUTPUT, archivofoto.getAbsolutePath()); //se pasa a la otra activity la referencia al archivo

            if (fotomos != null) {

                startActivityForResult(intento1, REQUEST_CODE);

            }
        }

    }
    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Log.d(TAG,"vars"+requestCode +"--"+ nombre_foto);
        if (requestCode == REQUEST_CODE_TAKE_PHOTO && resultCode == RESULT_OK) {
            //   super.onActivityResult(requestCode, resultCode, data);

            if (archivofoto!=null&&archivofoto.exists()) {
                if(requestCode == REQUEST_CODE_TAKE_PHOTO) {

                        mostrarFoto(txtrutaim,fotomos,btnrotar);

                }
                if(requestCode==1)
                    aceptar3.setEnabled(true);


            }
            else{
                Log.e(TAG,"Algo salió mal???");
            }


        }else if(requestCode == REQUEST_CODEQR) {


            //  IntentResult result = IntentIntegrator.parseActivityResult(resultCode, data);
            IntentResult result = IntentIntegrator.parseActivityResult(resultCode, data);

            Log.d(TAG,"res del qr "+result.getContents());
            if(result != null) {

                if(result.getContents() == null) {
                    Toast.makeText(getActivity(), "Scan cancelled", Toast.LENGTH_LONG).show();
                }
                else
                {   /* Update the textview with the scanned URL result */
                    txtqr.setText(result.getContents());
                    aceptar4.setEnabled(true);
                    //  Toast.makeText(getActivity(), "Content: ${result.getContents()}",Toast.LENGTH_LONG ).show();
                }

            }
            else
            {
                super.onActivityResult(requestCode, resultCode, data);
                Toast.makeText(getActivity(), "hubo un error",Toast.LENGTH_LONG ).show();

            }
        }    else
        {
            Log.e(TAG,"Algo salió muy mal**");
        }

    }

    public void mostrarFoto( EditText textorut,ImageView xfotomos, ImageButton xbtnrotar){


        textorut.setText(nombre_foto);
        if(ComprasUtils.getAvailableMemory(getActivity()).lowMemory)
        {
            Toast.makeText(getActivity(), "No hay memoria suficiente para esta accion", Toast.LENGTH_SHORT).show();

            return;
        }else {
            // Bitmap bitmap1 = BitmapFactory.decodeFile(getActivity().getExternalFilesDir(null) + "/" + nombre_foto);
            ComprasUtils cu = new ComprasUtils();
            cu.comprimirImagen(archivofoto.getAbsolutePath());
            Bitmap bitmap1 = ComprasUtils.decodeSampledBitmapFromResource(archivofoto.getAbsolutePath(), 100, 100);
            xfotomos.setImageBitmap(bitmap1);
            // fotomos.setLayoutParams(new LinearLayout.LayoutParams(350,150));
            xfotomos.setVisibility(View.VISIBLE);

            xbtnrotar.setVisibility(View.VISIBLE);
            xbtnrotar.setFocusableInTouchMode(true);
            xbtnrotar.requestFocus();
            nombre_foto=null;
            archivofoto=null;
        }


    }
    public void salir(){
        //mViewModel.eliminarTblTemp();
        //me voy a la lista de informes
        getActivity().finish();
        Intent intento1 = new Intent(getActivity(), NavigationDrawerActivity.class);
        intento1.putExtra(NavigationDrawerActivity.NAVINICIAL,"listainformeeta");
        startActivity(intento1);
        // NavHostFragment.(this).navigate(R.id.action_selclientetolistacompras,bundle);


    }

 //ya se pueden varios informes de etiquetado para la reactivacion despues de envio

    private  void convertirLista(List<ListaCompra>lista, Integer[] clientesprev){
        listaClientes =new ArrayList<DescripcionGenerica>();
        for (ListaCompra listaCompra: lista ) {
            Log.d(TAG,listaCompra.getPlantaNombre());
            if( clientesprev!=null) //si es reactivacion despues de envio puede hacer otro informe
                if(Arrays.asList(clientesprev).contains(listaCompra.getClientesId())) {
                    if (listaCompra.getLis_reactivado() == null || listaCompra.getLis_reactivado() != 4) //si no es reactivacion despues de envio
                    {
                        continue;
                    }
                }
            listaClientes.add(new DescripcionGenerica(listaCompra.getClientesId(), listaCompra.getClienteNombre()));

        }

    }
    public void iniciarLecQR(){
        IntentIntegrator integrator  =new  IntentIntegrator ( getActivity() ).forSupportFragment(NvoEtiquetadoFragment.this);
        integrator.setRequestCode(REQUEST_CODEQR);
        //  integrator.setOrientationLocked(false);
        Log.d(TAG, "inciando scanner");
        integrator.initiateScan();
    }


    class BotonTextWatcher implements TextWatcher {

        boolean mEditing;
        Button aceptar;
        public BotonTextWatcher() {
            mEditing = false;
        }
        public BotonTextWatcher(Button botonac) {
            mEditing = false;
            aceptar=botonac;
        }
        public synchronized void afterTextChanged(Editable s) {

        }

        public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

        @Override
        public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            //count es cantidad de caracteres que tiene
            aceptar.setEnabled(charSequence.length() > 0);

        }


    }
    private void cargarPlantas(List<DescripcionGenerica> selectdes,String value){
        ArrayAdapter catAdapter = new ArrayAdapter<DescripcionGenerica>(getContext(), android.R.layout.simple_spinner_dropdown_item, selectdes) {


            // And the "magic" goes here
            // This is for the "passive" state of the spinner
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                // I created a dynamic TextView here, but you can reference your own  custom layout for each spinner item
                TextView label = (TextView) super.getView(position, convertView, parent);
              //  label.setTextColor(Color.BLACK);
                // Then you can get the current item using the values array (Users array) and the current position
                // You can NOW reference each method you has created in your bean object (User class)
                DescripcionGenerica item = getItem(position);
                label.setText(item.getNombre());
                //TODO elegir idioma

                // And finally return your dynamic (or custom) view for each spinner item
                return label;
            }

            // And here is when the "chooser" is popped up
            // Normally is the same view, but you can customize it if you want
            @Override
            public View getDropDownView(int position, View convertView,
                                        ViewGroup parent) {
                TextView label = (TextView) super.getDropDownView(position, convertView, parent);
             //   label.setTextColor(Color.BLACK);
                DescripcionGenerica item = getItem(position);
                label.setText(item.getNombre());

                return label;
            }
        };


        spcliente.setAdapter(catAdapter);
        spcliente.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                // Get the value selected by the user
                // e.g. to store it as a field or immediately call a method
                DescripcionGenerica opcion = (DescripcionGenerica) parent.getSelectedItem();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        if(value!=null&&value.length()>0){
            //busco el valor en la lista
            for(DescripcionGenerica cat:selectdes){
                Log.d("CreadorForm","val"+value+" cat"+cat.getId());
                if(value.equals(cat.getId()+"")){
                    // Log.d("CreadorForm","val"+infocampo.value+" cat"+cat.getId());
                    spcliente.setSelection(catAdapter.getPosition(cat),true);
                    break;
                }
                if(value.equals(cat.getNombre())){
                    Log.d("CreadorForm",catAdapter.getPosition(cat)+"");

                    spcliente.setSelection(catAdapter.getPosition(cat),true);
                    break;
                }
            }
        }
    }

    private void actualizarListaCompra() {
        alert=new LoadingAlert(getActivity());
        alert.startAlert();
        listaCompraResponse=lcViewModel.actualizarListaCompra(milog);
    }
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mViewModel = null;

        root=null;
        txtrutaim=null;

        fotomos=null;
        sv1= sv6 =sv3=sv4=null;
        btnrotar=null;
        aceptar1=null;
        nombre_foto=null;
        archivofoto=null;
    }

}

