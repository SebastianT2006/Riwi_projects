import com.startup.documentacion.Documentacion;
import com.startup.models.*;
import com.startup.utils.*;
import java.util.Scanner;


public class Main {
    public static void main(String[] args) {
                // 5. documentacion
        Documentacion.documentacion();
        Scanner sc = new Scanner(System.in);
        // 1. Representación Visual con Text Block (Día 2)
        String banner = """
            ******************************************
            * CORPORATE TALENT HUB v1.0              *
            * Gestionando el futuro del código       *
            ******************************************
            """;
        System.out.println(banner);

        // 2. Instanciación y Lógica de Cortocircuito (Día 3)

        //2.1 Prueba Scanner

        System.out.println("por favor Digite el nombre del empleado");
        String nombre = sc.nextLine();
        System.out.println("por favor Digite su ID");
        int id = sc.nextInt();
        System.out.println("por favor Digite Su salario base");
        double salario = sc.nextDouble();
        sc.nextLine();
        
        Empleado dev = new Empleado(nombre, id, salario, true);
        boolean Validacion = ValidarElegibilidad.complejo(86, 30, 1, false);
        System.out.println(Validacion);

        
        // Ejemplo de Cortocircuito: Si no es remoto, ni siquiera evalúa el ID
        if (dev.esRemoto() && dev.id() % 2 == 0) {
            System.out.println("Empleado " + dev.nombre() + " asignado a Sede Virtual Par.");
        }


        //6. salarioBase
        double Salario = CalculadoraSalario.calcular(dev.id(),dev.salarioBase(),500);
        System.out.println("Salario base final es: "+Salario);
        
    }
}