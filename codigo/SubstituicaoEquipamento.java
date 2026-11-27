import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Problema da substituição de equipamentos resolvido por Programação Dinâmica,
 * seguindo o modelo "DP" (sem redução simples) de Borrego et al. (2024), DPGraphJ.
 *
 * Vértice (i, j, k): custo mínimo de operar o equipamento por k anos, começando
 * com uma peça de idade i e terminando com uma peça de idade j. O vértice
 * especial (e0, 0, n) representa o problema inicial: a idade final é livre e o
 * valor de venda da peça ao fim do horizonte é descontado.
 *
 * Também implementa uma PD clássica bottom-up (ano a ano) e uma força bruta,
 * usadas para validação e comparação empírica.
 */
public class SubstituicaoEquipamento {

    static final long INF = Long.MAX_VALUE / 4;

    final int m;          // idade máxima da peça
    final long[] c;       // c[i]: custo de manutenção anual de uma peça de idade i (0..m-1)
    final long[] t;       // t[i]: preço de compra (i=0) / venda (i>0) de uma peça de idade i (0..m)

    /** Solução parcial (PS) armazenada para cada vértice: peso e alternativa ótima. */
    record PS(long peso, int alternativa) {}

    final Map<Long, PS> memo = new HashMap<>();

    SubstituicaoEquipamento(int m, long[] c, long[] t) {
        this.m = m;
        this.c = c;
        this.t = t;
    }

    static long chave(int i, int j, int k) {
        return ((long) k << 20) | ((long) i << 10) | j;
    }

    // ------------------------------------------------------------------
    // Modelo DP (top-down com memoização, horizonte dividido ao meio)
    // ------------------------------------------------------------------

    /** f(v): peso da solução ótima do vértice v = (i, j, k). */
    long f(int i, int j, int k) {
        long key = chave(i, j, k);
        PS ps = memo.get(key);
        if (ps != null) return ps.peso();

        long melhor = INF;
        int opA = -1;
        if (k == 1) {                                   // caso base: A_v vazio
            if (j == 1) melhor = t[0] - t[i] + c[0];    // substituir a peça
            else if (j == i + 1 && i < m) melhor = c[i]; // manter a peça
        } else {                                        // A_v = {1, ..., m}
            for (int a = 1; a <= m; a++) {
                long g;
                if (j == 0) {                           // vértice inicial: vende a peça de idade a
                    long fa = f(i, a, k);
                    g = fa >= INF ? INF : fa - t[a];
                } else {                                // divide o horizonte: idade a no meio
                    int h = k / 2;
                    long f1 = f(i, a, h), f2 = f(a, j, k - h);
                    g = (f1 >= INF || f2 >= INF) ? INF : f1 + f2;
                }
                if (g < melhor) { melhor = g; opA = a; }
            }
        }
        memo.put(key, new PS(melhor, opA));
        return melhor;
    }

    /** s(tree): reconstrói a sequência de idades ao fim de cada ano. */
    String solucao(int i, int j, int k) {
        if (f(i, j, k) >= INF) return null;
        if (k == 1) return String.valueOf(j);
        int a = memo.get(chave(i, j, k)).alternativa();
        if (j == 0) return solucao(i, a, k);
        int h = k / 2;
        return solucao(i, a, h) + "->" + solucao(a, j, k - h);
    }

    long resolverDP(int e0, int n) {
        memo.clear();
        return f(e0, 0, n);
    }

    // ------------------------------------------------------------------
    // PD clássica bottom-up: F[y][a] = custo mínimo dos anos y..n-1 com peça de idade a
    // ------------------------------------------------------------------
    long resolverBottomUp(int e0, int n) {
        long[] prox = new long[m + 1];
        for (int a = 1; a <= m; a++) prox[a] = -t[a];   // fim do horizonte: vende a peça
        prox[0] = -t[0];
        long[] atual = new long[m + 1];
        for (int y = n - 1; y >= 0; y--) {
            for (int a = 0; a <= m; a++) {
                long substituir = t[0] - t[a] + c[0] + prox[1];
                long manter = a < m ? c[a] + prox[a + 1] : INF;
                atual[a] = Math.min(substituir, manter);
            }
            long[] tmp = prox; prox = atual; atual = tmp;
        }
        return prox[e0];
    }

    // ------------------------------------------------------------------
    // Força bruta (2^n decisões), apenas para validar instâncias pequenas
    // ------------------------------------------------------------------
    long forcaBruta(int e0, int n) {
        long melhor = INF;
        for (int mask = 0; mask < (1 << n); mask++) {
            int idade = e0;
            long custo = 0;
            boolean valido = true;
            for (int y = 0; y < n && valido; y++) {
                if ((mask >> y & 1) == 1) {            // substituir
                    custo += t[0] - t[idade] + c[0];
                    idade = 1;
                } else if (idade < m) {                 // manter
                    custo += c[idade];
                    idade++;
                } else valido = false;
            }
            if (valido) melhor = Math.min(melhor, custo - t[idade]);
        }
        return melhor;
    }

    // ------------------------------------------------------------------

    /** Instância aleatória: manutenção crescente e valor de revenda decrescente com a idade. */
    static SubstituicaoEquipamento aleatoria(int m, long seed) {
        Random r = new Random(seed);
        long[] c = new long[m];
        long[] t = new long[m + 1];
        c[0] = 10 + r.nextInt(10);
        for (int i = 1; i < m; i++) c[i] = c[i - 1] + 5 + r.nextInt(20);
        t[0] = 500 + r.nextInt(200);
        for (int i = 1; i <= m; i++) t[i] = Math.max(0, t[i - 1] - 40 - r.nextInt(60));
        return new SubstituicaoEquipamento(m, c, t);
    }

    static void validar() {
        int testes = 0;
        for (int m = 1; m <= 6; m++)
            for (int n = 2; n <= 14; n++)
                for (int e0 = 0; e0 <= m; e0++)
                    for (long seed = 0; seed < 5; seed++) {
                        SubstituicaoEquipamento p = aleatoria(m, seed * 31 + m);
                        long a = p.resolverDP(e0, n), b = p.resolverBottomUp(e0, n), fb = p.forcaBruta(e0, n);
                        if (a != fb || b != fb)
                            throw new AssertionError("divergência m=" + m + " n=" + n + " e0=" + e0
                                    + ": DP=" + a + " BU=" + b + " FB=" + fb);
                        testes++;
                    }
        System.out.println("Validação OK: " + testes + " instâncias (DP = bottom-up = força bruta)");
    }

    static void exemplo() {
        // Instância com e0 = 2, n = 8, m = 3 (mesmas dimensões do exemplo do artigo original)
        long[] c = {15, 35, 100};
        long[] t = {450, 360, 310, 280};
        SubstituicaoEquipamento p = new SubstituicaoEquipamento(3, c, t);
        long custo = p.resolverDP(2, 8);
        System.out.println("Exemplo e0=2, n=8, m=3: custo mínimo = " + custo
                + " | idades ao fim de cada ano: " + p.solucao(2, 0, 8)
                + " | vértices memorizados: " + p.memo.size()
                + " | bottom-up = " + p.resolverBottomUp(2, 8));
    }

    static double medir(Runnable r) {
        int reps = 7;
        double[] ts = new double[reps];
        for (int k = 0; k < reps; k++) {
            long t0 = System.nanoTime();
            r.run();
            ts[k] = (System.nanoTime() - t0) / 1e3;
        }
        java.util.Arrays.sort(ts);
        return ts[reps / 2];                             // mediana, em microssegundos
    }

    static void experimentos() {
        int[] ms = {3, 8, 15};
        int[] ns = {10, 100, 1_000, 10_000, 100_000, 1_000_000};
        // aquecimento da JVM
        for (int w = 0; w < 200; w++) aleatoria(8, w).resolverDP(0, 1000 + w);
        System.out.println("m;n;tempo_DP_us;vertices_DP;tempo_bottomup_us");
        for (int m : ms)
            for (int n : ns) {
                SubstituicaoEquipamento p = aleatoria(m, 42);
                double tdp = medir(() -> p.resolverDP(0, n));
                int vert = p.memo.size();
                double tbu = medir(() -> p.resolverBottomUp(0, n));
                System.out.printf("%d;%d;%.1f;%d;%.1f%n", m, n, tdp, vert, tbu);
            }
    }

    public static void main(String[] args) {
        validar();
        exemplo();
        experimentos();
    }
}
