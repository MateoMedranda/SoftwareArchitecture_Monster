package ec.edu.monster;
import ec.edu.monster.controladores.*;import ec.edu.monster.vistas.ConsolaVista;
public class TicketPremiumConsola{public static void main(String[]args){new ConsolaControlador(new TicketControlador(),new ConsolaVista()).ejecutar();}}
