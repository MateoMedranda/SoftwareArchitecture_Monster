package ec.edu.monster.configuracion;

import android.view.View;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/** Mantiene los controles fuera de las barras del sistema en Android 15+. */
public final class InsetsPantalla {
    private InsetsPantalla() { }
    public static void aplicar(View root) {
        int left=root.getPaddingLeft(), top=root.getPaddingTop(), right=root.getPaddingRight(), bottom=root.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(root,(view,window)->{
            Insets bars=window.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            view.setPadding(left+bars.left,top+bars.top,right+bars.right,bottom+bars.bottom);
            return window;
        });
        ViewCompat.requestApplyInsets(root);
    }
}
