import java.util.Arrays;
import java.util.Scanner;

class ABP {
    
    protected class No {
        int chave;
        No esquerda;
        No direita;

        No(int chave) {
            this.chave = chave;
        }
    }

    protected No raiz;

    public boolean isEmpty() {
        return raiz == null;
    }

    public No buscarNo(int chave) {
        No atual = raiz;
        while (atual != null) {
            if (chave < atual.chave) atual = atual.esquerda;
            else if (chave > atual.chave) atual = atual.direita;
            else return atual;
        }
        return null;
    }

    public boolean inserir(int chave) {
        if (buscarNo(chave) != null) return false;
        raiz = inserirABP(raiz, chave);
        return true;
    }

    protected No inserirABP(No no, int chave) {
        if (no == null) return new No(chave);
        if (chave < no.chave) no.esquerda = inserirABP(no.esquerda, chave);
        else if (chave > no.chave) no.direita = inserirABP(no.direita, chave);
        return no;
    }

    public boolean remover(int chave) {
        if (buscarNo(chave) == null) return false;
        raiz = removerABP(raiz, chave);
        return true;
    }

    protected No removerABP(No no, int chave) {
        if (no == null) return null;

        if (chave < no.chave) {
            no.esquerda = removerABP(no.esquerda, chave);
        } else if (chave > no.chave) {
            no.direita = removerABP(no.direita, chave);
        } else {
            if (no.esquerda == null) return no.direita;
            else if (no.direita == null) return no.esquerda;

            No sucessor = minimo(no.direita);
            no.chave = sucessor.chave;
            no.direita = removerABP(no.direita, sucessor.chave);
        }
        return no;
    }

    protected No minimo(No no) {
        while (no.esquerda != null) no = no.esquerda;
        return no;
    }

    protected int alturaParaExibicao(No no) {
        if (no == null) return 0;
        return 1 + Math.max(alturaParaExibicao(no.esquerda), alturaParaExibicao(no.direita));
    }

    
    protected String formatarNo(No no) {
        return String.valueOf(no.chave);
    }

    public void exibirArvore() {
        if (raiz == null) {
            System.out.println("Árvore vazia.");
            return;
        }

        int maxNiveis = alturaParaExibicao(raiz);
        int larguraColunas = (int) Math.pow(2, maxNiveis + 1) * 2;
        int linhas = maxNiveis * 2;
        String[][] matriz = new String[linhas][larguraColunas];

        for (int i = 0; i < linhas; i++) {
            Arrays.fill(matriz[i], " ");
        }

        preencherMatriz(raiz, 0, 0, larguraColunas - 1, matriz);

        System.out.println("\nEstrutura da Árvore:");
        for (int i = 0; i < linhas; i++) {
            StringBuilder sb = new StringBuilder();
            boolean linhaVazia = true;
            for (int j = 0; j < larguraColunas; j++) {
                sb.append(matriz[i][j]);
                if (!matriz[i][j].equals(" ")) {
                    linhaVazia = false;
                }
            }
            if (!linhaVazia) System.out.println(sb.toString());
        }
    }

    protected void preencherMatriz(No no, int linha, int esq, int dir, String[][] matriz) {
        if (no == null) return;

        int meio = (esq + dir) / 2;
        String texto = formatarNo(no); 
        int inicioTexto = meio - (texto.length() / 2);

        for (int i = 0; i < texto.length(); i++) {
            if (inicioTexto + i >= 0 && inicioTexto + i < matriz[0].length) {
                matriz[linha][inicioTexto + i] = String.valueOf(texto.charAt(i));
            }
        }

        preencherMatriz(no.esquerda, linha + 2, esq, meio - 1, matriz);
        preencherMatriz(no.direita, linha + 2, meio + 1, dir, matriz);
    }
}

class AVL extends ABP {
    
    protected class NoAVL extends No {
        int fb;
        NoAVL(int chave) {
            super(chave);
            this.fb = 0;
        }
    }

    private boolean h; 

    private No rotacaoDireita(No y) {
        No x = y.esquerda;
        No t2 = x.direita;

        x.direita = y;
        y.esquerda = t2;

        NoAVL nY = (NoAVL) y;
        NoAVL nX = (NoAVL) x;

        int fbY = nY.fb;
        int fbX = nX.fb;
        nY.fb = fbY - 1 - Math.max(fbX, 0);
        nX.fb = fbX - 1 + Math.min(nY.fb, 0);

        return x;
    }

    private No rotacaoEsquerda(No x) {
        No y = x.direita;
        No t2 = y.esquerda;

        y.esquerda = x;
        x.direita = t2;

        NoAVL nX = (NoAVL) x;
        NoAVL nY = (NoAVL) y;

        int fbX = nX.fb;
        int fbY = nY.fb;
        nX.fb = fbX + 1 - Math.min(fbY, 0);
        nY.fb = fbY + 1 + Math.max(nX.fb, 0);

        return y;
    }

    // sobreescreve a inserção
    @Override
    public boolean inserir(int chave) {
        if (buscarNo(chave) != null) return false;
        h = false;
        raiz = inserirAVL(raiz, chave);
        return true;
    }

    private No inserirAVL(No no, int chave) {
    if (no == null) {
        h = true;
        return new NoAVL(chave);
    }

    NoAVL nAtual = (NoAVL) no;

    if (chave < no.chave) {
        no.esquerda = inserirAVL(no.esquerda, chave);
        if (h) {
            nAtual.fb += 1;
            if (nAtual.fb == 0) h = false;
            else if (nAtual.fb == 2) {
                NoAVL nEsq = (NoAVL) no.esquerda;
                if (nEsq.fb < 0) 
                    no.esquerda = rotacaoEsquerda(no.esquerda); // Caso 2 (fb+2, filho fb<0): rotação dupla esq-dir
                no = rotacaoDireita(no);                                       // Caso 1 (fb+2, filho fb>=0): rotação simples direita
                h = false;
            }
        }
    } else if (chave > no.chave) {
        no.direita = inserirAVL(no.direita, chave);
        if (h) {
            nAtual.fb -= 1;
            if (nAtual.fb == 0) h = false;
            else if (nAtual.fb == -2) {
                NoAVL nDir = (NoAVL) no.direita;
                if (nDir.fb > 0) 
                    no.direita = rotacaoDireita(no.direita); // Caso 4 (fb-2, filho fb>0): rotação dupla dir-esq
                no = rotacaoEsquerda(no);                                  // Caso 3 (fb-2, filho fb<=0): rotação simples esquerda
                h = false;
            }
        }
    }
    return no;
}

    // sobreescreve a remoção
    @Override
    public boolean remover(int chave) {
        if (buscarNo(chave) == null) return false;
        h = false;
        raiz = removerAVL(raiz, chave);
        return true;
    }

    private No removerAVL(No no, int chave) {
        if (no == null) return null;

        if (chave < no.chave) {
            no.esquerda = removerAVL(no.esquerda, chave);
            if (h) no = balancearAposRemocaoEsq(no);
        } else if (chave > no.chave) {
            no.direita = removerAVL(no.direita, chave);
            if (h) no = balancearAposRemocaoDir(no);
        } else {
            if (no.esquerda == null || no.direita == null) {
                No temp = (no.esquerda != null) ? no.esquerda : no.direita;
                h = true;
                return temp;
            } else {
                No sucessor = minimo(no.direita);
                no.chave = sucessor.chave;
                no.direita = removerAVL(no.direita, sucessor.chave);
                if (h) no = balancearAposRemocaoDir(no);
            }
        }
        return no;
    }

    private No balancearAposRemocaoEsq(No no) {
        NoAVL n = (NoAVL) no;
        n.fb -= 1;
        if (n.fb == -1 || n.fb == 1) {
            h = false;
        } else if (n.fb == -2) {
            NoAVL nDir = (NoAVL) no.direita;
            if (nDir.fb > 0) no.direita = rotacaoDireita(no.direita);
            no = rotacaoEsquerda(no);
            if (((NoAVL)no).fb != 0) h = false;
        }
        return no;
    }

    private No balancearAposRemocaoDir(No no) {
        NoAVL n = (NoAVL) no;
        n.fb += 1;
        if (n.fb == -1 || n.fb == 1) {
            h = false;
        } else if (n.fb == 2) {
            NoAVL nEsq = (NoAVL) no.esquerda;
            if (nEsq.fb < 0) no.esquerda = rotacaoEsquerda(no.esquerda);
            no = rotacaoDireita(no);
            if (((NoAVL)no).fb != 0) h = false;
        }
        return no;
    }

    // sobreescreve a formatação do nó para exibir o FB junto com a chave
    @Override
    protected String formatarNo(No no) {
        if (no instanceof NoAVL) {
            return no.chave + "[" + ((NoAVL) no).fb + "]";
        }
        return String.valueOf(no.chave);
    }
}


public class debugAVL {
    public static void main(String[] args) {
        AVL arvore = new AVL();
        Scanner scanner = new Scanner(System.in);
        int opcao;

        do {
            System.out.println("=== Árvore AVL ===");
            System.out.println("1. Inserir nó");
            System.out.println("2. Remover nó");
            System.out.println("3. Buscar nó");
            System.out.println("4. Exibir árvore");
            System.out.println("0. Sair");
            System.out.print("Escolha uma opção: ");

            while (!scanner.hasNextInt()) {
                System.out.print("Digite um número válido: ");
                scanner.next();
            }
            opcao = scanner.nextInt();

            switch (opcao) {
                case 1:
                    System.out.print("Digite a chave para inserir: ");
                    int inserir = scanner.nextInt();
                    if (arvore.inserir(inserir)) System.out.println("Nó inserido.");
                    else System.out.println("Chave existente.");
                    break;
                case 2:
                    System.out.print("Digite a chave para remover: ");
                    int remover = scanner.nextInt();
                    if (arvore.remover(remover)) System.out.println("Nó removido.");
                    else System.out.println("Chave não encontrada.");
                    break;
                case 3:
                    System.out.print("Buscar chave: ");
                    ABP.No enc = arvore.buscarNo(scanner.nextInt()); 
                    if (enc != null) System.out.println("Encontrado: " + enc.chave);
                    else System.out.println("Não encontrada.");
                    break;
                case 4:
                    arvore.exibirArvore();
                    break;
                case 0:
                    System.out.println("Encerrando...");
                    break;
                default:
                    System.out.println("Opção inválida.");
            }
        } while (opcao != 0);
        scanner.close();
    }
}