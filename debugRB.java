import java.util.Arrays;
import java.util.Scanner;


class ArvoreRubroNegra {
    private static final boolean RUBRO = true;
    private static final boolean NEGRO = false;

    protected class No {
        int chave;
        boolean cor;
        No esquerda, direita, pai;

        No(int chave) {
            this.chave = chave;
            this.cor = RUBRO; // nó nasce vermelho
        }
    }

    private No raiz;
    private final No NULO; 

    public ArvoreRubroNegra() {
        NULO = new No(0);
        NULO.cor = NEGRO;
        raiz = NULO;
    }

    

    public No buscar(int chave) {
        No atual = raiz;
        while (atual != NULO) {
            if (chave == atual.chave) return atual;
            atual = (chave < atual.chave) ? atual.esquerda : atual.direita;
        }
        return null;
    }

    public void inserir(int chave) {
        No novo = new No(chave);
        novo.esquerda = NULO;
        novo.direita = NULO;

        No y = null;
        No x = raiz;

        while (x != NULO) {
            y = x;
            if (novo.chave < x.chave) x = x.esquerda;
            else x = x.direita;
        }

        novo.pai = y;
        if (y == null) raiz = novo;
        else if (novo.chave < y.chave) y.esquerda = novo;
        else y.direita = novo;

        if (novo.pai == null) {
            novo.cor = NEGRO;
            return;
        }

        if (novo.pai.pai == null) return;

        consertarInsercao(novo);
    }


    private void consertarInsercao(No v) {
        while (v.pai.cor == RUBRO) {
            if (v.pai == v.pai.pai.direita) {
                No u = v.pai.pai.esquerda; // tio
                if (u.cor == RUBRO) { // caso 2 tio vermelho
                    u.cor = NEGRO;
                    v.pai.cor = NEGRO;
                    v.pai.pai.cor = RUBRO;
                    v = v.pai.pai;
                } else {
                    if (v == v.pai.esquerda) { // caso 3c/3d rotação Dupla 
                        v = v.pai;
                        rotarDireita(v);
                    }
                    // caso 3b
                    v.pai.cor = NEGRO;
                    v.pai.pai.cor = RUBRO;
                    rotarEsquerda(v.pai.pai);
                }
            } else {
                No u = v.pai.pai.direita;
                if (u.cor == RUBRO) {
                    u.cor = NEGRO;
                    v.pai.cor = NEGRO;
                    v.pai.pai.cor = RUBRO;
                    v = v.pai.pai;
                } else {
                    if (v == v.pai.direita) {
                        v = v.pai;
                        rotarEsquerda(v);
                    }
                    v.pai.cor = NEGRO;
                    v.pai.pai.cor = RUBRO;
                    rotarDireita(v.pai.pai);
                }
            }
            if (v == raiz) break;
        }
        raiz.cor = NEGRO; // criterio 2 ok
    }

    public void remover(int chave) {
        No v = buscar(chave);
        if (v == null) return;
        removerNo(v);
    }

    private void removerNo(No v) {
        No x, y;
        y = v;
        boolean corOriginalY = y.cor;
        if (v.esquerda == NULO) {
            x = v.direita;
            transplantar(v, v.direita);
        } else if (v.direita == NULO) {
            x = v.esquerda;
            transplantar(v, v.esquerda);
        } else {
            y = minimo(v.direita);
            corOriginalY = y.cor;
            x = y.direita;
            if (y.pai == v) x.pai = y;
            else {
                transplantar(y, y.direita);
                y.direita = v.direita;
                y.direita.pai = y;
            }
            transplantar(v, y);
            y.esquerda = v.esquerda;
            y.esquerda.pai = y;
            y.cor = v.cor;
        }
        if (corOriginalY == NEGRO) consertarRemocao(x); // duplo negro
    }
// duplo negro
    private void consertarRemocao(No x) {
        while (x != raiz && x.cor == NEGRO) {
            if (x == x.pai.esquerda) {
                No w = x.pai.direita; // irmão
                if (w.cor == RUBRO) { // situação 3 caso 1 
                    w.cor = NEGRO;
                    x.pai.cor = RUBRO;
                    rotarEsquerda(x.pai);
                    w = x.pai.direita;
                }
                if (w.esquerda.cor == NEGRO && w.direita.cor == NEGRO) { // caso 2a/2b
                    w.cor = RUBRO;
                    x = x.pai;
                } else {
                    if (w.direita.cor == NEGRO) { // caso 3
                        w.esquerda.cor = NEGRO;
                        w.cor = RUBRO;
                        rotarDireita(w);
                        w = x.pai.direita;
                    }
                    // caso 4
                    w.cor = x.pai.cor;
                    x.pai.cor = NEGRO;
                    w.direita.cor = NEGRO;
                    rotarEsquerda(x.pai);
                    x = raiz;
                }
            } else { //lado direito
                No w = x.pai.esquerda;
                if (w.cor == RUBRO) {
                    w.cor = NEGRO;
                    x.pai.cor = RUBRO;
                    rotarDireita(x.pai);
                    w = x.pai.esquerda;
                }
                if (w.direita.cor == NEGRO && w.esquerda.cor == NEGRO) {
                    w.cor = RUBRO;
                    x = x.pai;
                } else {
                    if (w.esquerda.cor == NEGRO) {
                        w.direita.cor = NEGRO;
                        w.cor = RUBRO;
                        rotarEsquerda(w);
                        w = x.pai.esquerda;
                    }
                    w.cor = x.pai.cor;
                    x.pai.cor = NEGRO;
                    w.esquerda.cor = NEGRO;
                    rotarDireita(x.pai);
                    x = raiz;
                }
            }
        }
        x.cor = NEGRO;
    }


    private void rotarEsquerda(No x) {
        No y = x.direita;
        x.direita = y.esquerda;
        if (y.esquerda != NULO) y.esquerda.pai = x;
        y.pai = x.pai;
        if (x.pai == null) raiz = y;
        else if (x == x.pai.esquerda) x.pai.esquerda = y;
        else x.pai.direita = y;
        y.esquerda = x;
        x.pai = y;
    }

    private void rotarDireita(No y) {
        No x = y.esquerda;
        y.esquerda = x.direita;
        if (x.direita != NULO) x.direita.pai = y;
        x.pai = y.pai;
        if (y.pai == null) raiz = x;
        else if (y == y.pai.direita) y.pai.direita = x;
        else y.pai.esquerda = x;
        x.direita = y;
        y.pai = x;
    }

    private void transplantar(No u, No v) {
        if (u.pai == null) raiz = v;
        else if (u == u.pai.esquerda) u.pai.esquerda = v;
        else u.pai.direita = v;
        v.pai = u.pai;
    }

    private No minimo(No no) {
        while (no.esquerda != NULO) no = no.esquerda;
        return no;
    }



    public void exibirArvore() {
        if (raiz == NULO) {
            System.out.println("Árvore vazia.");
            return;
        }
        int maxNiveis = calcularAltura(raiz);
        int largura = (int) Math.pow(2, maxNiveis + 1) * 5;
        String[][] matriz = new String[maxNiveis * 2][largura];
        for (String[] linha : matriz) Arrays.fill(linha, " ");

        preencherMatriz(raiz, 0, 0, largura - 1, matriz);

        System.out.println("\nEstrutura da Árvore Rubro-Negra (N=Negro, R=Rubro):");
        for (String[] linha : matriz) {
            StringBuilder sb = new StringBuilder();
            for (String s : linha) sb.append(s);
            if (!sb.toString().trim().isEmpty()) System.out.println(sb);
        }
    }

    private int calcularAltura(No no) {
        if (no == NULO) return 0;
        return 1 + Math.max(calcularAltura(no.esquerda), calcularAltura(no.direita));
    }

    private void preencherMatriz(No no, int nivel, int esq, int dir, String[][] matriz) {
        if (no == NULO) return;
        int meio = (esq + dir) / 2;
        String rotulo = no.chave + (no.cor == RUBRO ? "(R)" : "(N)");
        int inicio = meio - (rotulo.length() / 2);
        for (int i = 0; i < rotulo.length(); i++) {
            if (inicio + i >= 0 && inicio + i < matriz[0].length)
                matriz[nivel][inicio + i] = String.valueOf(rotulo.charAt(i));
        }
        preencherMatriz(no.esquerda, nivel + 2, esq, meio - 1, matriz);
        preencherMatriz(no.direita, nivel + 2, meio + 1, dir, matriz);
    }
}


public class debugRB {
    public static void main(String[] args) {
        ArvoreRubroNegra arn = new ArvoreRubroNegra();
        Scanner sc = new Scanner(System.in);
        int opcao;

        do {
            System.out.println("\n--- MENU ÁRVORE RUBRO-NEGRA ---");
            System.out.println("1. Inserir");
            System.out.println("2. Remover");
            System.out.println("3. Buscar");
            System.out.println("4. Mostrar Árvore");
            System.out.println("0. Sair");
            System.out.print("Escolha: ");
            opcao = sc.nextInt();

            switch (opcao) {
                case 1 -> {
                    System.out.print("Valor: ");
                    arn.inserir(sc.nextInt());
                }
                case 2 -> {
                    System.out.print("Valor: ");
                    arn.remover(sc.nextInt());
                }
                case 3 -> {
                    System.out.print("Valor: ");
                    var result = arn.buscar(sc.nextInt());
                    System.out.println(result != null ? "Encontrado!" : "Não encontrado.");
                }
                case 4 -> arn.exibirArvore();
            }
        } while (opcao != 0);
        sc.close();
    }
}