import java.util.Scanner;


class NoB {
    int[]   chaves;
    int     t;
    NoB[]   filhos;
    int     numChaves;
    boolean folha;

    public NoB(int t, boolean folha) {
        this.t         = t;
        this.folha     = folha;
        this.chaves    = new int[2 * t - 1];
        this.filhos    = new NoB[2 * t];
        this.numChaves = 0;
    }
}


class ArvoreB {

    private NoB raiz;
    private final int t;

    public ArvoreB(int t) {
        this.t = t;
        raiz   = new NoB(t, true);
    }

    
    public NoB buscar(int chave) {
        return buscarRec(raiz, chave);
    }

    private NoB buscarRec(NoB no, int chave) {
        int i = 0;
        while (i < no.numChaves && chave > no.chaves[i]) i++;

        if (i < no.numChaves && chave == no.chaves[i]) return no;
        if (no.folha) return null;
        return buscarRec(no.filhos[i], chave);
    }

    
    public void inserir(int chave) {
        NoB r = raiz;
        if (r.numChaves == 2 * t - 1) {
            NoB novaRaiz = new NoB(t, false);
            novaRaiz.filhos[0] = r;
            dividirFilho(novaRaiz, 0, r);
            raiz = novaRaiz;
            inserirNaoCheio(novaRaiz, chave);
        } else {
            inserirNaoCheio(r, chave);
        }
    }

    private void dividirFilho(NoB pai, int i, NoB filho) {
        NoB novo = new NoB(t, filho.folha);
        novo.numChaves = t - 1;

        for (int j = 0; j < t - 1; j++)
            novo.chaves[j] = filho.chaves[j + t];

        if (!filho.folha)
            for (int j = 0; j < t; j++)
                novo.filhos[j] = filho.filhos[j + t];

        filho.numChaves = t - 1;

        for (int j = pai.numChaves; j >= i + 1; j--)
            pai.filhos[j + 1] = pai.filhos[j];
        pai.filhos[i + 1] = novo;

        for (int j = pai.numChaves - 1; j >= i; j--)
            pai.chaves[j + 1] = pai.chaves[j];
        pai.chaves[i] = filho.chaves[t - 1];
        pai.numChaves++;
    }

    private void inserirNaoCheio(NoB no, int chave) {
        int i = no.numChaves - 1;
        if (no.folha) {
            while (i >= 0 && chave < no.chaves[i]) {
                no.chaves[i + 1] = no.chaves[i];
                i--;
            }
            no.chaves[i + 1] = chave;
            no.numChaves++;
        } else {
            while (i >= 0 && chave < no.chaves[i]) i--;
            i++;
            if (no.filhos[i].numChaves == 2 * t - 1) {
                dividirFilho(no, i, no.filhos[i]);
                if (chave > no.chaves[i]) i++;
            }
            inserirNaoCheio(no.filhos[i], chave);
        }
    }

    
    public void remover(int chave) {
        if (raiz == null || raiz.numChaves == 0) {
            System.out.println("Árvore vazia.");
            return;
        }
        removerRec(raiz, chave);
        if (raiz.numChaves == 0 && !raiz.folha)
            raiz = raiz.filhos[0];
    }

    private void removerRec(NoB no, int chave) {
        int i = encontrarChave(no, chave);

        if (i < no.numChaves && no.chaves[i] == chave) {
            if (no.folha) removerDaFolha(no, i);       // Caso 1
            else          removerDeInterior(no, i);     // Caso 2
        } else {
            if (no.folha) {
                System.out.println("Chave " + chave + " não encontrada.");
                return;
            }
            boolean ultimo = (i == no.numChaves);
            if (no.filhos[i].numChaves < t)
                preencher(no, i);                       // Caso 3
            if (ultimo && i > no.numChaves)
                removerRec(no.filhos[i - 1], chave);
            else
                removerRec(no.filhos[i], chave);
        }
    }

    // caso 1 chave está em folha
    private void removerDaFolha(NoB no, int i) {
        for (int j = i + 1; j < no.numChaves; j++)
            no.chaves[j - 1] = no.chaves[j];
        no.numChaves--;
    }

    // caso 2 chave está em nó interno
    private void removerDeInterior(NoB no, int i) {
        int chave = no.chaves[i];
        if (no.filhos[i].numChaves >= t) {
            // 2a: predecessor
            int pred = obterPredecessor(no, i);
            no.chaves[i] = pred;
            removerRec(no.filhos[i], pred);
        } else if (no.filhos[i + 1].numChaves >= t) {
            // 2b: sucessor
            int suc = obterSucessor(no, i);
            no.chaves[i] = suc;
            removerRec(no.filhos[i + 1], suc);
        } else {
            // 2c: fusão
            juntar(no, i);
            removerRec(no.filhos[i], chave);
        }
    }

    private int obterPredecessor(NoB no, int i) {
        NoB cur = no.filhos[i];
        while (!cur.folha) cur = cur.filhos[cur.numChaves];
        return cur.chaves[cur.numChaves - 1];
    }

    private int obterSucessor(NoB no, int i) {
        NoB cur = no.filhos[i + 1];
        while (!cur.folha) cur = cur.filhos[0];
        return cur.chaves[0];
    }

    // caso 3 filho com t-1 chaves: reequilibra antes de descer
    private void preencher(NoB no, int i) {
        if (i != 0 && no.filhos[i - 1].numChaves >= t)
            emprestarDoAnterior(no, i);
        else if (i != no.numChaves && no.filhos[i + 1].numChaves >= t)
            emprestarDoProximo(no, i);
        else
            juntar(no, i != no.numChaves ? i : i - 1);
    }

    private void emprestarDoAnterior(NoB no, int i) {
        NoB filho = no.filhos[i];
        NoB irmao = no.filhos[i - 1];
        for (int j = filho.numChaves - 1; j >= 0; j--)
            filho.chaves[j + 1] = filho.chaves[j];
        if (!filho.folha)
            for (int j = filho.numChaves; j >= 0; j--)
                filho.filhos[j + 1] = filho.filhos[j];
        filho.chaves[0] = no.chaves[i - 1];
        if (!filho.folha)
            filho.filhos[0] = irmao.filhos[irmao.numChaves];
        no.chaves[i - 1] = irmao.chaves[irmao.numChaves - 1];
        filho.numChaves++;
        irmao.numChaves--;
    }

    private void emprestarDoProximo(NoB no, int i) {
        NoB filho = no.filhos[i];
        NoB irmao = no.filhos[i + 1];
        filho.chaves[filho.numChaves] = no.chaves[i];
        if (!filho.folha)
            filho.filhos[filho.numChaves + 1] = irmao.filhos[0];
        no.chaves[i] = irmao.chaves[0];
        for (int j = 1; j < irmao.numChaves; j++)
            irmao.chaves[j - 1] = irmao.chaves[j];
        if (!irmao.folha)
            for (int j = 1; j <= irmao.numChaves; j++)
                irmao.filhos[j - 1] = irmao.filhos[j];
        filho.numChaves++;
        irmao.numChaves--;
    }

    
    private void juntar(NoB no, int i) {
        NoB filho = no.filhos[i];
        NoB irmao = no.filhos[i + 1];
        filho.chaves[t - 1] = no.chaves[i];
        for (int j = 0; j < irmao.numChaves; j++)
            filho.chaves[j + t] = irmao.chaves[j];
        if (!filho.folha)
            for (int j = 0; j <= irmao.numChaves; j++)
                filho.filhos[j + t] = irmao.filhos[j];
        filho.numChaves += irmao.numChaves + 1;
        for (int j = i + 1; j < no.numChaves; j++)
            no.chaves[j - 1] = no.chaves[j];
        for (int j = i + 2; j <= no.numChaves; j++)
            no.filhos[j - 1] = no.filhos[j];
        no.numChaves--;
    }

    private int encontrarChave(NoB no, int chave) {
        int i = 0;
        while (i < no.numChaves && no.chaves[i] < chave) i++;
        return i;
    }

    
    public void exibir() {
        if (raiz == null || raiz.numChaves == 0) {
            System.out.println("Árvore vazia.");
            return;
        }
        exibirRec(raiz, 0);
        System.out.println();
    }

    private void exibirRec(NoB no, int nivel) {
        System.out.print("Nível " + nivel + ": [");
        for (int i = 0; i < no.numChaves; i++) {
            System.out.print(no.chaves[i]);
            if (i < no.numChaves - 1) System.out.print(", ");
        }
        System.out.println("]");
        if (!no.folha)
            for (int i = 0; i <= no.numChaves; i++)
                exibirRec(no.filhos[i], nivel + 1);
    }
}


public class debugB {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.print("Informe o grau mínimo t da Árvore B (ex: 3): ");
        int t = sc.nextInt();
        ArvoreB arvore = new ArvoreB(t);

        int opcao;
        do {
            System.out.println("\n===== MENU ÁRVORE B (t=" + t + ") =====");
            System.out.println("1 - Inserir chave");
            System.out.println("2 - Remover chave");
            System.out.println("3 - Buscar chave");
            System.out.println("4 - Exibir árvore");
            System.out.println("0 - Sair");
            System.out.print("Opção: ");
            opcao = sc.nextInt();

            switch (opcao) {
                case 1:
                    System.out.print("Chave a inserir: ");
                    int ins = sc.nextInt();
                    arvore.inserir(ins);
                    System.out.println("Chave " + ins + " inserida.");
                    break;
                case 2:
                    System.out.print("Chave a remover: ");
                    int rem = sc.nextInt();
                    arvore.remover(rem);
                    System.out.println("Operação de remoção concluída.");
                    break;
                case 3:
                    System.out.print("Chave a buscar: ");
                    int bus = sc.nextInt();
                    NoB resultado = arvore.buscar(bus);
                    System.out.println(resultado != null
                        ? "Chave " + bus + " ENCONTRADA."
                        : "Chave " + bus + " NÃO encontrada.");
                    break;
                case 4:
                    System.out.println("--- Estrutura da Árvore ---");
                    arvore.exibir();
                    break;
                case 0:
                    System.out.println("Encerrando...");
                    break;
                default:
                    System.out.println("Opção inválida.");
            }
        } while (opcao != 0);

        sc.close();
    }
}

