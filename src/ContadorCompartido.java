public class ContadorCompartido {
    private int value;

    

    public ContadorCompartido() {
        this.value = 1;
    }

    public synchronized void incrementar() {
        value++;
    }

    public synchronized int getValue() {
        return value;
    }
}
