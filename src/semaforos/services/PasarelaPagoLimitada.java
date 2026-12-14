package semaforos.services;

import java.util.concurrent.Semaphore;

import semaforos.models.Pedido;

public class PasarelaPagoLimitada extends PasarelaPago {
    private final Semaphore semaforo;

    public PasarelaPagoLimitada(int capacidad) {
        semaforo = new Semaphore(capacidad);
    }

    @Override
    public boolean procesar(Pedido pedido) throws InterruptedException {
        System.out.println(pedido + "-> Solicita permiso");

        semaforo.acquire();

        try {
            System.out.println(pedido + "-> Permiso adquirido");
            return super.procesar(pedido);
        } finally {
            semaforo.release();
            System.out.println(pedido + "-> Permiso devuelto");
        }
    }
    public int getPermisosDisponibles() {
        return semaforo.availablePermits();
    }

    
    
}
