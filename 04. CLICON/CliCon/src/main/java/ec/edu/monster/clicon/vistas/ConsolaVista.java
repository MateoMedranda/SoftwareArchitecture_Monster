package ec.edu.monster.clicon.vistas;
import java.util.Scanner;
public class ConsolaVista{private final Scanner in=new Scanner(System.in);
public String ask(String s){System.out.print(s);return in.nextLine().trim();}
public void show(String s){System.out.println(s);}public void heading(String s)
{System.out.println("\n=== "+s+" ===");}}
