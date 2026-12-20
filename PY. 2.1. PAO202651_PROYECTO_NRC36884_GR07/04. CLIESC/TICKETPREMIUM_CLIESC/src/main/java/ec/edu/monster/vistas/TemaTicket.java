package ec.edu.monster.vistas;
import javax.swing.*;import javax.swing.table.*;import java.awt.*;import java.util.*;
public final class TemaTicket {
 public static final Color FONDO=new Color(8,21,37),PANEL=new Color(17,39,63),DORADO=new Color(216,182,81),TEXTO=new Color(244,243,238),TURQUESA=new Color(112,212,217);
 public static void aplicar(){UIManager.put("Panel.background",FONDO);UIManager.put("Label.foreground",TEXTO);UIManager.put("OptionPane.background",FONDO);UIManager.put("OptionPane.messageForeground",TEXTO);UIManager.put("Table.background",PANEL);UIManager.put("Table.foreground",TEXTO);UIManager.put("Table.selectionBackground",new Color(49,75,94));UIManager.put("Table.selectionForeground",TEXTO);UIManager.put("TextField.background",PANEL);UIManager.put("TextField.foreground",TEXTO);UIManager.put("PasswordField.background",PANEL);UIManager.put("PasswordField.foreground",TEXTO);UIManager.put("TabbedPane.background",PANEL);UIManager.put("TabbedPane.foreground",DORADO);}
 public static JButton boton(String texto){var b=new JButton(texto);b.setBackground(DORADO);b.setForeground(FONDO);b.setFont(new Font("Segoe UI",Font.BOLD,13));b.setFocusPainted(false);b.setMargin(new Insets(10,16,10,16));return b;}
 public static JPanel barra(){var p=new JPanel(new FlowLayout(FlowLayout.LEFT,12,10));p.setBackground(PANEL);return p;}
 public static JLabel titulo(String texto){var l=new JLabel(texto);l.setForeground(DORADO);l.setFont(new Font("Segoe UI",Font.BOLD,26));l.setBorder(BorderFactory.createEmptyBorder(12,16,12,16));return l;}
 public static JLabel imagen(String archivo,int w,int h){var url=TemaTicket.class.getResource("/imagenes/"+archivo);return url==null?new JLabel():new JLabel(new ImageIcon(new ImageIcon(url).getImage().getScaledInstance(w,h,Image.SCALE_SMOOTH)));}
 private static final Map<String,Icon> BANDERAS=new HashMap<>();public static Icon bandera(String nombre){String code=ec.edu.monster.modelos.Banderas.codigo(nombre);if(code==null)return null;return BANDERAS.computeIfAbsent(code,k->{var u=TemaTicket.class.getResource("/imagenes/banderas/"+k+".png");return u==null?null:new ImageIcon(new ImageIcon(u).getImage().getScaledInstance(28,21,Image.SCALE_SMOOTH));});}
 public static JTable tabla(){var t=new JTable();t.setRowHeight(40);t.setFont(new Font("Segoe UI",Font.PLAIN,13));t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);t.setAutoCreateRowSorter(true);t.getTableHeader().setBackground(PANEL);t.getTableHeader().setForeground(DORADO);return t;}
 public static void error(Component parent,Exception e){JOptionPane.showMessageDialog(parent,e.getMessage(),"TicketPremium",JOptionPane.WARNING_MESSAGE);}
 private TemaTicket(){}
}

