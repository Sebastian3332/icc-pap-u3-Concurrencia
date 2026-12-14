package semaforos.models;

import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.TimeUnit;

import java.util.concurrent.TimeoutException;
import semaforos.HiloPedido;
import semaforos.models.Pedido;
import semaforos.services.PasarelaPago;
import semaforos.services.PasarelaPagoLimitada;

public class AppSemaforos {
    public static void main(String[] args) throws Exception {

        Pedido[] pedidos = {      
                new Pedido(1, "Carlos", 85.50),
                new Pedido(2, "Ana", 120),
                new Pedido(3, "Maria", 210),
                new Pedido(4, "Pedro", 45)
        };

        runEjemplo1(pedidos);
        runEjemplo2(pedidos);
        runEjemplo3(pedidos);

    }

    // Incorporar un rpoceso de cierre por lotes, antes de enviar un lote de 
    // pedidos a procesamiento bancario, todos deben completar una pre estapa de validacion

    private static void runEjemplo3(Pedido[] pedidos) throws InterruptedException {
    System.out.println("\n Ejemplo 3 - Con Ciclos de barrera");
    PasarelaPago pasarela = new PasarelaPago();
    CyclicBarrier barrier = new CyclicBarrier(pedidos.length);
    Thread[] hilos = new Thread[pedidos.length];

    for (int i = 0; i < hilos.length; i++) {
        Pedido p = pedidos[i];
        hilos[i] = new HiloPedido("P-" + p.getId(), () -> {
            try {
                // Validar cada pedido
                p.validar();
                System.out.println(p + " -> esperando lote");
                // Esperar hasta que todos esten validados
                barrier.await(10, TimeUnit.SECONDS);

                // Fase 2: procesar el pago
                pasarela.procesar(p);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (BrokenBarrierException | TimeoutException et) {
                    System.out.println(p + "->Lote cancelado");

            }
        });
    }

    initAll(hilos);
    joinAll(hilos);
    System.out.println("E3 - Finalizado");
}

    private static void runEjemplo2(Pedido[] pedidos) throws InterruptedException {
        System.out.println("Ejemplo 2 - Con Restricciones");
        PasarelaPagoLimitada pasarela = new PasarelaPagoLimitada(2);
        Thread[] hilos = new Thread[pedidos.length];

        for (int i = 0; i < hilos.length; i++) {
            Pedido p = pedidos[i];
            hilos[i] = new HiloPedido("P-" + p.getId(), () -> {
                try {
                    pasarela.procesar(p);
                } catch (Exception e) {
                    Thread.currentThread().interrupt();
                }
            });
        }
        initAll(hilos);
        joinAll(hilos);
        System.out.println("E1 - Finalizado");
    }


    // un negcocio recibe 4 pedidos. simultaneamente todos intentan usar la misma
    // parasarela de de pagos auqnue el neg tiene contratado la pasarela solo para 2
    // ventas

    private static void runEjemplo1(Pedido[] pedidos) throws InterruptedException {

        System.out.println("Ejemplo 1 - Sin restricciones");

        // Unica pasarela de pago

        PasarelaPago pago = new PasarelaPago();
        Thread[] hilos = new Thread[pedidos.length];

        for (int i = 0; i < hilos.length; i++) {
            Pedido p = pedidos[i];
            hilos[i] = new HiloPedido("P-" + p.getId(), () -> {
                try {
                    pago.procesar(p);
                } catch (Exception e) {
                    Thread.currentThread().interrupt();
                }
            });
        }
        initAll(hilos);
        joinAll(hilos);
        System.out.println("E1 - Finalizado");
    }

    private static void initAll(Thread[] hilos) {
        for (Thread hilo : hilos) {
            hilo.start();
        }

    }

    private static void joinAll(Thread[] hilos) throws InterruptedException {
        for (Thread hilo : hilos) {
            hilo.join();
        }
    }

}