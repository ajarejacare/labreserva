
package br.edu.ifsp.labreserva.listener;

import java.util.concurrent.atomic.AtomicInteger;

public class ContadorSessoes {

    private static final AtomicInteger ONLINE = new AtomicInteger(0);

    public static void entrou() {
        ONLINE.incrementAndGet();
    }

    public static void saiu() {
        ONLINE.updateAndGet(valor -> Math.max(0, valor - 1));
    }

    public static int totalOnline() {
        return ONLINE.get();
    }
}
