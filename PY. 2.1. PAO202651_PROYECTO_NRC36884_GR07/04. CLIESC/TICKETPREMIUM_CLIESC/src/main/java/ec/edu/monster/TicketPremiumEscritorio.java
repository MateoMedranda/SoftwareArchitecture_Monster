package ec.edu.monster;
import javax.swing.SwingUtilities;import ec.edu.monster.controladores.TicketControlador;import ec.edu.monster.vistas.VentanaTicket;
public class TicketPremiumEscritorio{public static void main(String[]args){SwingUtilities.invokeLater(()->new VentanaTicket(new TicketControlador()).setVisible(true));}}
