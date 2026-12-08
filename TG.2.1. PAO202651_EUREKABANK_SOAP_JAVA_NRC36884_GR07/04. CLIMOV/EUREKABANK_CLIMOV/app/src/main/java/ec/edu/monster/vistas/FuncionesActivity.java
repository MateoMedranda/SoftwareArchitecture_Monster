package ec.edu.monster.vistas;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.result.ActivityResultLauncher;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;
import ec.edu.monster.modelos.Modelos.Cuenta;
import ec.edu.monster.servicios.ClienteMashup;
import ec.edu.monster.servicios.ClienteSoapEureka;
import org.json.*;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.*;

/** Pantallas móviles de conversión, pagos y administración QR. */
public final class FuncionesActivity extends AppCompatActivity {
    private final ClienteMashup api = new ClienteMashup();
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private LinearLayout body, history;
    private TextView status, merchant, result;
    private EditText content, amount;
    private Spinner accounts;
    private List<Cuenta> ownAccounts = new ArrayList<>();
    private String token, role, validToken, key, fingerprint;
    private boolean busy, confirmed;
    private Button validate, pay;
    private final List<Button> actions = new ArrayList<>();
    private final ActivityResultLauncher<ScanOptions> scanner = registerForActivityResult(new ScanContract(), scan -> {
        if (scan.getContents() != null) { content.setText(scan.getContents()); validateQR(); }
        else if (status != null) status.setText("Escaneo cancelado. También puedes pegar el contenido del QR.");
    });

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        token = getIntent().getStringExtra("token"); role = getIntent().getStringExtra("rol");
        if (token == null) { finish(); return; }
        ScrollView scroll = new ScrollView(this); body = new LinearLayout(this); body.setOrientation(LinearLayout.VERTICAL);
        int p = (int)(20 * getResources().getDisplayMetrics().density); body.setPadding(p,p,p,p); scroll.addView(body); setContentView(scroll);
        ec.edu.monster.configuracion.InsetsPantalla.aplicar(scroll);
        button("Volver al panel", this::finish); status = text("");
        if ("conversion".equals(getIntent().getStringExtra("modulo"))) conversion(); else payment(saved);
    }
    private TextView text(String value) { TextView view = new TextView(this); view.setText(value); view.setTextSize(16); view.setPadding(0,12,0,12); body.addView(view); return view; }
    private EditText input(String hint, boolean numeric) { EditText view = new EditText(this); view.setHint(hint); if(numeric)view.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL); body.addView(view); return view; }
    private Button button(String label, Runnable action) { Button view = new Button(this); view.setText(label); body.addView(view); view.setOnClickListener(v -> action.run()); actions.add(view); return view; }
    private Spinner choices(String... values) { Spinner view = new Spinner(this); view.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,values)); body.addView(view); return view; }

    private void conversion() {
        text("Conversión de monedas"); text("Consulta informativa con Frankfurter. No modifica el saldo de tus cuentas.");
        Spinner balance = choices("Importe manual");
        List<Cuenta> sourceAccounts = new ArrayList<>();
        EditText value = input("Importe en USD", true);
        Spinner currency = choices("EUR", "GBP", "JPY", "CHF", "CAD", "AUD", "MXN", "BRL");
        result = text("");
        balance.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){
            public void onNothingSelected(android.widget.AdapterView<?> p){}
            public void onItemSelected(android.widget.AdapterView<?> p,android.view.View v,int position,long id){ if(position>0 && position<=sourceAccounts.size())value.setText(sourceAccounts.get(position-1).saldo.toPlainString()); }
        });
        button("Convertir USD", () -> {
            try { BigDecimal m = positive(value.getText().toString()); String destination = String.valueOf(currency.getSelectedItem());
                run(() -> (JSONObject)api.consultar("convertir",token,new JSONObject().put("importe",m).put("origen","USD").put("destino",destination)), x -> result.setText(x.optString("importe") + " USD = " + x.optString("resultado") + " " + x.optString("destino") + "\nTasa: " + x.optString("tasa") + "\nFecha de referencia: " + x.optString("fecha")));
            } catch(Exception e) { error(e); }
        });
        run(() -> new ClienteSoapEureka().cuentas(token), list -> {
            sourceAccounts.addAll(list); List<String> labels = new ArrayList<>(); labels.add("Importe manual");
            for(Cuenta c:list) labels.add(c.numero + " · USD " + c.saldo);
            balance.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,labels));
        });
    }
    private void payment(Bundle saved) {
        text("Pago con QR"); text("Escanea o pega el QR y verifica el comercio antes de pagar.");
        content = input("EUREKABANK|PAY|token", false);
        button("Escanear con cámara", () -> scanner.launch(new ScanOptions().setDesiredBarcodeFormats(ScanOptions.QR_CODE).setPrompt("Escanea el QR del comercio").setBeepEnabled(false).setOrientationLocked(false)));
        validate = button("Validar QR", this::validateQR);
        merchant = text(""); accounts = choices("Cargando cuentas…"); amount = input("Importe USD",true);
        pay = button("Revisar y confirmar pago", this::confirmPayment); result = text("");
        button("Nuevo pago", () -> {
            if(fingerprint!=null && !confirmed) new AlertDialog.Builder(this).setTitle("Pago pendiente de confirmar").setMessage("Consulta el historial o reintenta con los mismos datos antes de iniciar otro pago.").setPositiveButton("Consultar historial",(d,w)->loadHistory()).setNegativeButton("Volver",null).show();
            else resetPayment();
        });
        button("Historial de pagos QR", this::loadHistory);
        history = new LinearLayout(this); history.setOrientation(LinearLayout.VERTICAL); body.addView(history);
        if("ADMINISTRADOR".equalsIgnoreCase(role) || "ADMIN".equalsIgnoreCase(role)) adminQR();
        if(saved != null) {
            content.setText(saved.getString("contenido", "")); amount.setText(saved.getString("importe", ""));
            validToken = saved.getString("validToken"); key = saved.getString("key"); fingerprint = saved.getString("fingerprint"); confirmed = saved.getBoolean("confirmed");
            merchant.setText(saved.getString("merchant", "")); result.setText(saved.getString("receipt", ""));
        }
        run(() -> new ClienteSoapEureka().cuentas(token), list -> {
            ownAccounts.clear(); List<String> labels = new ArrayList<>();
            for(Cuenta c:list) if("ACTIVA".equalsIgnoreCase(c.estado)){ownAccounts.add(c);labels.add(c.numero+" · USD "+c.saldo);}
            if(labels.isEmpty())labels.add("No tienes cuentas activas");
            accounts.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,labels));
            if(saved!=null)accounts.setSelection(Math.min(saved.getInt("account",0),labels.size()-1));
        });
    }
    private void validateQR() {
        if(busy) return;
        if(fingerprint!=null){status.setText("Consulta el historial o reintenta el pago con los mismos datos.");return;}
        String value = content.getText().toString().trim();
        validToken = null; merchant.setText("");
        run(() -> (JSONObject)api.consultar("validarQR",token,new JSONObject().put("contenido",value)), x -> {
            validToken = x.optString("qrToken"); key = UUID.randomUUID().toString(); confirmed=false;
            merchant.setText("Comercio: " + x.optString("establecimientoNombre")+"\nCuenta receptora: "+x.optString("cuentaReceptoraEnmascarada")+"\nVigencia: "+x.optString("qrExpiraEn"));
            status.setText("QR validado. Selecciona una cuenta e importe.");
        });
    }
    private void confirmPayment() {
        if(busy)return;
        try {
            if(confirmed) throw new IllegalArgumentException("Este pago ya fue confirmado. Selecciona Nuevo pago.");
            if(validToken==null || validToken.isEmpty())throw new IllegalArgumentException("Primero valida el QR.");
            if(ownAccounts.isEmpty())throw new IllegalArgumentException("No tienes cuentas activas.");
            Cuenta account=ownAccounts.get(accounts.getSelectedItemPosition()); BigDecimal m=positive(amount.getText().toString());
            String current=validToken+"|"+account.id+"|"+m.toPlainString();
            new AlertDialog.Builder(this).setTitle("Confirmar pago USD "+m).setMessage(merchant.getText()+"\nDesde: "+account.numero).setNegativeButton("Cancelar",null).setPositiveButton("Pagar",(d,w)-> {
                if(busy || confirmed)return;
                fingerprint=current;
                run(() -> (JSONObject)api.consultar("pagarQR",token,new JSONObject().put("contenido",validToken).put("cuentaOrigenId",account.id).put("importe",m).put("claveIdempotencia",key)), x -> {confirmed=true;result.setText(receipt(x));status.setText("Pago confirmado.");});
            }).show();
        } catch(Exception e){error(e);}
    }
    private void resetPayment(){validToken=null;key=null;fingerprint=null;confirmed=false;content.setText("");amount.setText("");merchant.setText("");result.setText("");status.setText("Listo para otro pago.");}
    private String receipt(JSONObject x){return "Comprobante\n"+x.optString("pagoReferencia")+"\n"+x.optString("establecimientoNombre")+"\nUSD "+x.optString("pagoImporte")+" · "+x.optString("pagoEstado")+"\n"+x.optString("pagoFechaPago")+"\nCuenta: "+x.optString("cuentaOrigenNumero")+"\nSaldo posterior: "+x.optString("saldoOrigenPosterior")+"\nID: "+x.optString("pagoId");}
    private void loadHistory(){run(() -> (JSONArray)api.consultar("historialPagosQR",token,new JSONObject()), list -> {
        history.removeAllViews(); if(list.length()==0){TextView empty=new TextView(this);empty.setText("No hay pagos QR registrados.");history.addView(empty);}
        for(int i=0;i<list.length();i++) { JSONObject x=list.optJSONObject(i); if(x==null)continue;
            if(key!=null && key.equals(x.optString("pagoClaveIdempotencia"))){confirmed=true;result.setText(receipt(x));}
            Button row=new Button(this); row.setText(x.optString("establecimientoNombre")+" · USD "+x.optString("pagoImporte")+" · "+x.optString("pagoEstado")); history.addView(row);
            row.setOnClickListener(v -> run(() -> (JSONObject)api.consultar("comprobantePagoQR",token,new JSONObject().put("pagoId",x.getString("pagoId"))), pago -> {
                AlertDialog.Builder dialog=new AlertDialog.Builder(this).setTitle("Comprobante QR").setMessage(receipt(pago)).setPositiveButton("Cerrar",null);
                dialog.setNeutralButton("Compartir",(d,w)->{Intent share=new Intent(Intent.ACTION_SEND);share.setType("text/plain");share.putExtra(Intent.EXTRA_TEXT,receipt(pago));startActivity(Intent.createChooser(share,"Compartir comprobante"));});
                if(("ADMINISTRADOR".equalsIgnoreCase(role)||"ADMIN".equalsIgnoreCase(role))&&"CONFIRMADO".equals(pago.optString("pagoEstado")))dialog.setNegativeButton("Anular",(d,w)->new AlertDialog.Builder(this).setTitle("¿Anular este pago?").setMessage("Se devolverá el importe a la cuenta de origen.").setNegativeButton("Cancelar",null).setPositiveButton("Anular",(dd,ww)->run(() -> (JSONObject)api.consultar("anularPagoQR",token,new JSONObject().put("pagoId",pago.getString("pagoId"))), r->{result.setText(receipt(r));loadHistory();})).show());
                dialog.show();
            }));
        }
    });}
    private void adminQR(){
        text("Administración de comercios y QR");
        Spinner stores=choices("Carga los comercios"); List<String> ids=new ArrayList<>();
        button("Cargar comercios",()->run(()->(JSONArray)api.consultar("listarEstablecimientos",token,new JSONObject()), list->{ids.clear();List<String> labels=new ArrayList<>();for(int i=0;i<list.length();i++){JSONObject x=list.optJSONObject(i);ids.add(x.optString("establecimientoId"));labels.add(x.optString("establecimientoNombre"));}stores.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,labels));}));
        button("Generar QR del comercio (30 días)",()->{
            if(stores.getSelectedItemPosition()<0||ids.isEmpty()){status.setText("Carga y selecciona un comercio.");return;}
            run(()->(JSONObject)api.consultar("generarQR",token,new JSONObject().put("establecimientoId",ids.get(stores.getSelectedItemPosition()))),this::showCode);
        });
        button("Ver QR existentes",()->{
            if(stores.getSelectedItemPosition()<0||ids.isEmpty()){status.setText("Carga y selecciona un comercio.");return;}
            run(()->(JSONArray)api.consultar("listarCodigosQR",token,new JSONObject().put("establecimientoId",ids.get(stores.getSelectedItemPosition()))),list->{if(list.length()==0){status.setText("Este comercio no tiene códigos.");return;}String[] labels=new String[list.length()];for(int i=0;i<list.length();i++)labels[i]=list.optJSONObject(i).optString("qrEstado")+" · "+list.optJSONObject(i).optString("qrExpiraEn");new AlertDialog.Builder(this).setTitle("Códigos QR").setItems(labels,(d,w)->showCode(list.optJSONObject(w))).show();});
        });
        button("Registrar comercio",()->{
            LinearLayout form=new LinearLayout(this);form.setOrientation(LinearLayout.VERTICAL);String[] names={"nombre","ruc","direccion","telefono","correo","cuentaReceptoraId"};EditText[] inputs=new EditText[names.length];
            for(int i=0;i<names.length;i++){inputs[i]=new EditText(this);inputs[i].setHint(names[i]);form.addView(inputs[i]);}
            new AlertDialog.Builder(this).setTitle("Registrar comercio").setView(form).setNegativeButton("Cancelar",null).setPositiveButton("Registrar",(d,w)->{try{JSONObject p=new JSONObject();for(int i=0;i<names.length;i++)p.put(names[i],inputs[i].getText().toString().trim());run(()->(JSONObject)api.consultar("registrarEstablecimiento",token,p),x->status.setText("Comercio registrado: "+x.optString("establecimientoNombre")));}catch(Exception e){error(e);}}).show();
        });
    }
    private void showCode(JSONObject x){
        try {
            String value=x.optString("contenido");if(value.isEmpty())value="EUREKABANK|PAY|"+x.getString("qrToken");
            com.google.zxing.common.BitMatrix bits=new com.google.zxing.MultiFormatWriter().encode(value,com.google.zxing.BarcodeFormat.QR_CODE,600,600);
            ImageView image=new ImageView(this);image.setImageBitmap(new com.journeyapps.barcodescanner.BarcodeEncoder().createBitmap(bits));
            String shareText=value;
            new AlertDialog.Builder(this).setTitle("QR del comercio").setMessage(value+"\nVigencia: "+x.optString("qrExpiraEn")).setView(image).setPositiveButton("Cerrar",null).setNeutralButton("Compartir contenido",(d,w)->{Intent share=new Intent(Intent.ACTION_SEND);share.setType("text/plain");share.putExtra(Intent.EXTRA_TEXT,shareText);startActivity(Intent.createChooser(share,"Compartir QR"));}).show();
        }catch(Exception e){error(e);}
    }
    private BigDecimal positive(String raw){try{BigDecimal value=new BigDecimal(raw.trim());if(value.signum()<=0||value.scale()>2)throw new NumberFormatException();return value.setScale(2);}catch(Exception e){throw new IllegalArgumentException("Ingresa un importe positivo con máximo dos decimales.");}}
    private void error(Exception e){status.setText(e.getMessage()==null?"No se pudo consultar el servidor.":e.getMessage());}
    private <T> void run(Work<T> work, Done<T> done){
        if(busy)return;busy=true;for(Button b:actions)b.setEnabled(false);status.setText("Consultando…");
        worker.execute(()->{try{T value=work.get();runOnUiThread(()->{if(isFinishing()||isDestroyed())return;unlock();status.setText("");done.accept(value);});}catch(Exception e){runOnUiThread(()->{if(!isDestroyed()){unlock();error(e);}});}});
    }
    private void unlock(){busy=false;for(Button b:actions)b.setEnabled(true);}
    interface Work<T>{T get()throws Exception;} interface Done<T>{void accept(T value);}
    @Override protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);if(content==null)return;b.putString("contenido",content.getText().toString());b.putString("importe",amount.getText().toString());b.putString("validToken",validToken);b.putString("key",key);b.putString("fingerprint",fingerprint);b.putBoolean("confirmed",confirmed);b.putString("merchant",merchant.getText().toString());b.putString("receipt",result.getText().toString());b.putInt("account",accounts.getSelectedItemPosition());}
    @Override protected void onDestroy(){worker.shutdownNow();super.onDestroy();}
}
