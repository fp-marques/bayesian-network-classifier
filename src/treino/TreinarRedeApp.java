package treino;

import java.awt.EventQueue;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JCheckBox;
import javax.swing.DefaultComboBoxModel;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.File;
import java.io.FileWriter;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

public class TreinarRedeApp {

    private JFrame frame;
    private JTextField txtFicheiro;
    private JTextField txtTentativas;
    private JLabel lblStatus;
    private JCheckBox chkLeaveOneOut;

    // Inicializa a aplicação
    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    TreinarRedeApp window = new TreinarRedeApp();
                    window.frame.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    // Construtor
    public TreinarRedeApp() {
        initialize();
    }

    // Cria a interface gráfica
    private void initialize() {
        frame = new JFrame();
        frame.setBounds(100, 100, 450, 300);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getContentPane().setLayout(null);

        // Título da aplicação
        JLabel lblNewLabel = new JLabel("Treinar Rede Bayesiana");
        lblNewLabel.setBounds(10, 20, 150, 14);
        frame.getContentPane().add(lblNewLabel);

        // Label e campo para ficheiro CSV
        JLabel lblNewLabel_1 = new JLabel("Ficheiro CSV:");
        lblNewLabel_1.setBounds(10, 60, 100, 14);
        frame.getContentPane().add(lblNewLabel_1);

        txtFicheiro = new JTextField();
        txtFicheiro.setBounds(96, 57, 120, 20);
        frame.getContentPane().add(txtFicheiro);
        txtFicheiro.setColumns(20);

        // Botão para escolher ficheiro CSV
        JButton btnEscolher = new JButton("Escolher...");
        btnEscolher.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JFileChooser fileChooser = new JFileChooser();
                fileChooser.setFileFilter(new FileNameExtensionFilter("CSV files", "csv"));

                int resultado = fileChooser.showOpenDialog(null);

                if (resultado == JFileChooser.APPROVE_OPTION) {
                    File ficheiro = fileChooser.getSelectedFile();
                    txtFicheiro.setText(ficheiro.getAbsolutePath());

                    lblStatus.setText("Status: Ficheiro carregado. Pronto para treinar.");
                }
            }
        });
        btnEscolher.setBounds(237, 56, 161, 22);
        frame.getContentPane().add(btnEscolher);

        // Label e combo box para grau máximo
        JLabel lblNewLabel_2 = new JLabel("Grau máximo (k):");
        lblNewLabel_2.setBounds(10, 100, 130, 14);
        frame.getContentPane().add(lblNewLabel_2);

        JComboBox comboK = new JComboBox();
        comboK.setModel(new DefaultComboBoxModel(new String[] {"0", "1", "2"}));
        comboK.setBounds(120, 96, 50, 22);
        frame.getContentPane().add(comboK);

        // Label e campo para número de tentativas
        JLabel lblNewLabel_3 = new JLabel("Nº tentativas:");
        lblNewLabel_3.setBounds(10, 140, 120, 14);
        frame.getContentPane().add(lblNewLabel_3);

        txtTentativas = new JTextField();
        txtTentativas.setBounds(96, 137, 96, 20);
        frame.getContentPane().add(txtTentativas);
        txtTentativas.setColumns(5);

        // Checkbox para ativar leave-one-out
        chkLeaveOneOut = new JCheckBox("Avaliar com Leave-One-Out");
        chkLeaveOneOut.setBounds(10, 180, 250, 23);
        frame.getContentPane().add(chkLeaveOneOut);

        // Botão para iniciar treino
        JButton btnTreinar = new JButton("Treinar Rede");
        btnTreinar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                // Obtém valores dos campos
                String caminhoFicheiro = txtFicheiro.getText();
                String tentativasTexto = txtTentativas.getText();
                int k = Integer.parseInt((String) comboK.getSelectedItem());

                // Valida se ficheiro foi escolhido
                if (caminhoFicheiro.isEmpty()) {
                    lblStatus.setText("Status: Erro - Escolha um ficheiro!");
                    return;
                }

                // Valida se número de tentativas foi inserido
                if (tentativasTexto.isEmpty()) {
                    lblStatus.setText("Status: Erro - Insira número de tentativas!");
                    return;
                }

                // Valida número de tentativas
                int numTentativas;
                try {
                    numTentativas = Integer.parseInt(tentativasTexto);
                    if (numTentativas <= 0) {
                        lblStatus.setText("Status: Erro - Tentativas deve ser > 0!");
                        return;
                    }
                } catch (NumberFormatException ex) {
                    lblStatus.setText("Status: Erro - Tentativas inválido!");
                    return;
                }

                lblStatus.setText("Status: A treinar rede...");

                try {
                    long inicio = System.currentTimeMillis();

                    // Carrega amostra do ficheiro
                    Amostra amostra = new Amostra(caminhoFicheiro);

                    // Treina rede com progresso na consola
                    Graphoo redeOtimizada = treinarComProgressoConsole(amostra, k, numTentativas);

                    // Grava rede em ficheiro
                    String nomeFicheiroSaida = caminhoFicheiro.replace(".csv", "_rede.txt");
                    gravarRede(redeOtimizada, amostra, nomeFicheiroSaida);

                    long duracao = (System.currentTimeMillis() - inicio) / 1000;

                    String msgFinal = "Status: Rede treinada! (" + duracao + "s)";

                    // Se leave-one-out estiver ativado, executa avaliação
                    if (chkLeaveOneOut.isSelected()) {
                        lblStatus.setText("Status: A avaliar (Leave-One-Out)...");
                        long inicioLOO = System.currentTimeMillis();

                        double precisao = leaveOneOut(amostra, k, numTentativas);

                        long duracaoLOO = (System.currentTimeMillis() - inicioLOO) / 1000;
                        msgFinal = "Status: Precisão: " + String.format("%.2f", precisao) +
                                  "% | Treino: " + duracao + "s | LOO: " + duracaoLOO + "s";
                    }

                    lblStatus.setText(msgFinal);

                } catch (Exception ex) {
                    lblStatus.setText("Status: Erro - " + ex.getMessage());
                    ex.printStackTrace();
                }
            }
        });

        btnTreinar.setBounds(10, 215, 130, 30);
        frame.getContentPane().add(btnTreinar);

        // Label para mostrar estado da operação
        lblStatus = new JLabel("Status: Pronto.");
        lblStatus.setBounds(10, 250, 414, 14);
        frame.getContentPane().add(lblStatus);
    }
    
    // Treina rede mostrando progresso na consola
    private Graphoo treinarComProgressoConsole(Amostra dados, int k, int numTentativas) {
        System.out.println("=== TREINO SEM LOO ===");
        System.out.println("Tentativas: " + numTentativas);
        System.out.println();

        Graphoo melhorRede = null;
        double melhorMDL = Double.NEGATIVE_INFINITY;

        // Executa múltiplas tentativas e guarda a melhor
        for (int t = 1; t <= numTentativas; t++) {
            // Uma tentativa de treino
            Graphoo cand = GreedyHillClimber.learn(dados, k, 1);
            double mdl = cand.MDLs(dados);

            // Atualiza melhor resultado se necessário
            if (mdl > melhorMDL) {
                melhorMDL = mdl;
                melhorRede = cand;
            }

            // Mostra progresso de 10 em 10 tentativas
            if (t % 10 == 0 || t == numTentativas) {
                System.out.println("Tentativa " + t + "/" + numTentativas);
            }
        }

        System.out.println();
        System.out.println("Melhor MDL final = " + melhorMDL);
        System.out.println("=== FIM TREINO SEM LOO ===");

        return melhorRede;
    }

    // Grava estrutura da rede em ficheiro
    private void gravarRede(Graphoo g, Amostra a, String nomeFicheiro) throws Exception {
        FileWriter writer = new FileWriter(nomeFicheiro);

        // Primeira linha: dimensão do grafo
        writer.write(g.dim + "\n");

        // Linhas seguintes: arestas no formato origem,destino
        for (int d = 0; d < g.dim; d++) {
            for (int pai : g.parents(d)) {
                writer.write(pai + "," + d + "\n");
            }
        }

        writer.close();
    }
    
    // Avaliação leave-one-out: treina sem cada exemplo e testa nele
    private double leaveOneOut(Amostra dados, int k, int numTentativas) {
        int total = dados.length();
   
        // Usa apenas 1 tentativa no leave-one-out para ser mais rápido
        int Tentativas = 1;
        
        System.out.println("=== LEAVE-ONE-OUT ===");
        System.out.println("Total de exemplos: " + total);
        System.out.println();
        
        AtomicInteger acertos = new AtomicInteger(0);
        AtomicInteger progresso = new AtomicInteger(0);
        
        long inicioTotal = System.currentTimeMillis();
        
        // Processa exemplos em paralelo
        IntStream.range(0, total).parallel().forEach(i -> {
            try {
                // Cria amostra sem o exemplo i
                Amostra treino = criarAmostraSemIndice(dados, i);
                
                // Treina rede sem ver o exemplo i
                Graphoo grafo = GreedyHillClimber.learn(treino, k, Tentativas);
                BN rede = new BN(treino, grafo, 0.5);
                
                // Testa classificação no exemplo i
                int[] exemplo = dados.element(i);
                int[] valores = extrairValoresSemClasse(exemplo);
                
                int classePrevisao = rede.classify(valores);
                int classeReal = exemplo[exemplo.length - 1];
                
                // Conta acerto se classificação estiver correta
                if (classePrevisao == classeReal) {
                    acertos.incrementAndGet();
                }
                
                // Mostra progresso de 50 em 50 exemplos
                int p = progresso.incrementAndGet();
                if (p % 50 == 0 || p == total) {
                    long tempoDecorrido = (System.currentTimeMillis() - inicioTotal) / 1000;
                    double precisaoAtual = (acertos.get() * 100.0) / p;
                    long tempoEstimado = (tempoDecorrido * total) / p;
                    
                    System.out.println(String.format(
                        "Progresso: %d/%d | Acertos: %d | Precisão: %.2f%% | Tempo: %ds/%ds",
                        p, total, acertos.get(), precisaoAtual, tempoDecorrido, tempoEstimado
                    ));
                }
                
            } catch (Exception ex) {
                System.err.println("Erro no exemplo " + i + ": " + ex.getMessage());
            }
        });
        
        long duracaoTotal = (System.currentTimeMillis() - inicioTotal) / 1000;
        double precisao = (acertos.get() * 100.0) / total;
        
        System.out.println();
        System.out.println("=== RESULTADO FINAL ===\n\n");
        System.out.println("Acertos: " + acertos.get() + "/" + total);
        System.out.println("Precisão: " + String.format("%.2f", precisao) + "%");
        System.out.println("Tempo total: " + duracaoTotal + "s");
        
        return precisao;
    }
    
    // Cria nova amostra excluindo um exemplo específico
    private Amostra criarAmostraSemIndice(Amostra original, int indiceExcluir) {
        Amostra nova = new Amostra();
        for (int j = 0; j < original.length(); j++) {
            if (j != indiceExcluir) {
                nova.add(original.element(j));
            }
        }
        return nova;
    }

    // Extrai valores das variáveis sem incluir a classe
    private int[] extrairValoresSemClasse(int[] exemplo) {
        int[] valores = new int[exemplo.length - 1];
        for (int v = 0; v < valores.length; v++) {
            valores[v] = exemplo[v];
        }
        return valores;
    }
}
