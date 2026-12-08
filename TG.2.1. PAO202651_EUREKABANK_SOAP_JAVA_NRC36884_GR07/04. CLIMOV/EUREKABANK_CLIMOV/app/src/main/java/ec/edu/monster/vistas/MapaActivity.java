package ec.edu.monster.vistas;

import android.Manifest;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import ec.edu.monster.servicios.ClienteMashup;
import org.json.JSONObject;
import java.io.*;
import java.util.*;

/** Mapa local; el catálogo lo consulta Java con el protocolo de cada proyecto. */
public final class MapaActivity extends AppCompatActivity {
    private static final String HOST = "appassets.androidplatform.net";
    private WebView web;
    private GeolocationPermissions.Callback pending;
    private String pendingOrigin;

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved); web = new WebView(this); setContentView(web);
        ec.edu.monster.configuracion.InsetsPantalla.aplicar(web);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.getSettings().setAllowFileAccess(false);
        web.getSettings().setAllowContentAccess(false);
        web.getSettings().setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        web.getSettings().setGeolocationEnabled(true);
        web.setWebViewClient(new WebViewClient(){
            @Override public boolean shouldOverrideUrlLoading(WebView view,WebResourceRequest request){
                Uri uri=request.getUrl();return !HOST.equals(uri.getHost()) || !"https".equals(uri.getScheme());
            }
            @Override public WebResourceResponse shouldInterceptRequest(WebView view,WebResourceRequest request){
                Uri uri=request.getUrl();if(!HOST.equals(uri.getHost()))return null;
                try {
                    String filename=uri.getPath();
                    if("/agencias/datos".equals(filename)) {
                        String data=new ClienteMashup().consultar("listarAgencias",null,new JSONObject()).toString();
                        return response("application/json",200,"OK",new ByteArrayInputStream(data.getBytes("UTF-8")));
                    }
                    if(filename==null || !filename.startsWith("/assets/") || filename.contains(".."))throw new IOException("Ruta inválida");
                    String mime=filename.endsWith(".js")?"application/javascript":filename.endsWith(".css")?"text/css":filename.endsWith(".png")?"image/png":"text/html";
                    return response(mime,200,"OK",getAssets().open(filename.substring(8)));
                }catch(Exception e){return response("application/json",502,"Bad Gateway",new ByteArrayInputStream("{\"mensaje\":\"No se pudieron cargar las agencias. Actualiza e intenta nuevamente.\"}".getBytes(java.nio.charset.StandardCharsets.UTF_8)));}
            }
        });
        web.setWebChromeClient(new WebChromeClient(){
            @Override public void onGeolocationPermissionsShowPrompt(String origin,GeolocationPermissions.Callback callback){
                if(!("https://"+HOST).equals(origin.replaceAll("/+$",""))){callback.invoke(origin,false,false);return;}
                if(ContextCompat.checkSelfPermission(MapaActivity.this,Manifest.permission.ACCESS_COARSE_LOCATION)==PackageManager.PERMISSION_GRANTED){callback.invoke(origin,true,false);return;}
                pending=callback;pendingOrigin=origin;
                ActivityCompat.requestPermissions(MapaActivity.this,new String[]{Manifest.permission.ACCESS_FINE_LOCATION,Manifest.permission.ACCESS_COARSE_LOCATION},71);
            }
        });
        web.loadUrl("https://"+HOST+"/assets/agencias.html");
    }
    private WebResourceResponse response(String mime,int status,String reason,InputStream input){Map<String,String> headers=new HashMap<>();headers.put("Cache-Control","no-store");headers.put("X-Content-Type-Options","nosniff");return new WebResourceResponse(mime,"UTF-8",status,reason,headers,input);}
    @Override public void onRequestPermissionsResult(int request,String[] permissions,int[] grants){super.onRequestPermissionsResult(request,permissions,grants);if(request==71&&pending!=null){boolean allowed=ContextCompat.checkSelfPermission(this,Manifest.permission.ACCESS_COARSE_LOCATION)==PackageManager.PERMISSION_GRANTED;pending.invoke(pendingOrigin,allowed,false);pending=null;}}
    @Override protected void onDestroy(){if(pending!=null)pending.invoke(pendingOrigin,false,false);web.destroy();super.onDestroy();}
}
