package ec.edu.monster.vistas;
import android.app.*;import android.content.*;import android.graphics.Color;import android.graphics.Typeface;import android.graphics.drawable.GradientDrawable;import android.view.*;import android.widget.*;
public final class Componentes{
public static final int FONDO=Color.rgb(8,22,38),PANEL=Color.rgb(21,45,68),ORO=Color.rgb(216,181,69),TEXTO=Color.rgb(236,242,249);
public static LinearLayout columna(Context c){var v=new LinearLayout(c);v.setOrientation(1);v.setPadding(20,16,20,16);v.setBackgroundColor(FONDO);return v;}
public static TextView texto(Context c,String s,int size){var v=new TextView(c);v.setText(s);v.setTextColor(TEXTO);v.setTextSize(size);v.setPadding(0,8,0,8);return v;}
public static Button boton(Context c,String s,Runnable r){var b=new Button(c);b.setText(s);b.setTextColor(FONDO);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(ORO));b.setAllCaps(false);b.setOnClickListener(v->r.run());return b;}
public static EditText campo(Context c,String hint,String value){var e=new EditText(c);e.setHint(hint);e.setText(value);e.setTextColor(TEXTO);e.setHintTextColor(Color.LTGRAY);e.setSingleLine(true);return e;}
public static Spinner selector(Context c,String[] datos){Spinner s=new Spinner(c);var a=new ArrayAdapter<String>(c,android.R.layout.simple_spinner_item,datos);a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);s.setAdapter(a);s.setBackgroundTintList(android.content.res.ColorStateList.valueOf(ORO));return s;}
public static void error(Context c,Exception e){new AlertDialog.Builder(c).setTitle("Ticket Premium").setMessage(e.getMessage()).setPositiveButton("Aceptar",null).show();}
public static ImageView imagen(Context c,String file,int height){var v=new ImageView(c);v.setAdjustViewBounds(true);v.setScaleType(ImageView.ScaleType.CENTER_CROP);v.setLayoutParams(new LinearLayout.LayoutParams(-1,height));try(var in=c.getAssets().open("imagenes/"+file)){v.setImageDrawable(android.graphics.drawable.Drawable.createFromStream(in,file));}catch(Exception ignored){}return v;}
private Componentes(){}
}

