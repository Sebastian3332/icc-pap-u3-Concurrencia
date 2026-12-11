package sincronizacion;

public class ReservaMonitor extends Reserva {

    // Objeto privado Utilizado para monitoreo
    private final Object monitor;

    public ReservaMonitor(int disponibles) {
        super(disponibles);
        monitor = new Object();

    }

    @Override
    public boolean reservar() {
        String nombre = Thread.currentThread().getName();
        // Esta linea de codigo no necesita exclusion mutua
        System.out.println(nombre + "-> solicita una reserva");

        // el hilo 1 que se llama juan va intentar adquirir el monitor (Obj)
        synchronized (monitor) {
            // inicio de la seccion critica
            if (disponibles > 0) {
                System.out.println(nombre + "-> encuentra " + disponibles + " plazas");

                // Tiempo de simulacion de espera
                simularProceso();

                disponibles--;
                System.out.println(nombre + "->realizo la reserva ");
                return true;

            }
            System.out.println(nombre + "->no encontro la plaza ");
            return false;

        }

    }

    @Override
    public int getDisponibles() {
        synchronized (monitor) {
            return disponibles;
        }
    }

}