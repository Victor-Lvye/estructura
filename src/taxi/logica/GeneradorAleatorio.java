package taxi.logica;

/** Generador pseudoaleatorio propio (congruencial lineal) para no depender de java.util.Random. */
public class GeneradorAleatorio {
    private long semilla = System.nanoTime() ^ 0x5DEECE66DL;

    /** Entero en [0, limite). */
    public int siguiente(int limite) {
        semilla = semilla * 6364136223846793005L + 1442695040888963407L;
        long v = semilla >>> 33;
        return (int) (v % limite);
    }
}
