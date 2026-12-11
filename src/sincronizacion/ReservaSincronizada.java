package sincronizacion;

public class ReservaSincronizada extends Reserva {

    public ReservaSincronizada(int disponibles) {
        super(disponibles);
    }

    @Override
    public synchronized boolean reservar() {
        // El hilo adquiere automaticamente el monitor this ningun otro puede adquirirlo
        // mientras el primero lo usa
        // Es decir mientras este metodo esta en ejucucion si logra adicionando
        // sincronized a metodo

        return super.reservar();
    }

}