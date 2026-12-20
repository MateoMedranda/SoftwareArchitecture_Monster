import com.google.zxing.*;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import javax.imageio.ImageIO;
import java.io.File;
import java.net.URI;
class VerificarImagenQr{
 public static void main(String[] args)throws Exception{
  var image=ImageIO.read(new File(args[0]));
  var decoded=new MultiFormatReader().decode(new BinaryBitmap(new HybridBinarizer(new BufferedImageLuminanceSource(image))));
  URI url=URI.create(decoded.getText());
  if(!url.getPath().endsWith("/pago-qr.xhtml")||!url.getQuery().matches("token=[A-Fa-f0-9]{64}"))throw new AssertionError("QR no corresponde al pago");
  System.out.println("OK QR PNG decodificado por ZXing: URL de pago y token válidos");
 }
}
