package sincronizacion;

public class HiloReserva extends Thread {

    private final Reserva reserva;

    // La dependecia del recurso compartido
    public HiloReserva(String nombre, Reserva reserva) {
        super(nombre);
        this.reserva = reserva;

    }

    @Override
    public void run() {
        //todos los hilos utilizan rescuerso compartidos
        boolean resultado = reserva.reservar();
        System.out.println(getName() + "->Resultado " + (resultado ? " Completado" : "Sin completar"));
    }

}