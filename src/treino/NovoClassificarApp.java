package treino;

import java.awt.EventQueue;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.JButton;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.File;
import java.io.BufferedReader;
import java.io.FileReader;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

public class NovoClassificarApp {

	private JFrame frame;
	private JTextField txtRede;
	private JTextField txtDados;
	private JTextField[] camposVariaveis;
	private JPanel painelVariaveis;
	private int numVariaveis = 0;
	private JLabel lblResultado;

	// Inicializa a aplicação
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					NovoClassificarApp window = new NovoClassificarApp();
					window.frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	// Construtor
	public NovoClassificarApp() {
		initialize();
	}

	// Cria a interface gráfica
	private void initialize() {
		frame = new JFrame();
		frame.setBounds(100, 100, 500, 400);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.getContentPane().setLayout(null);
		
		// Título
		JLabel Title = new JLabel("Classificar com Rede Bayesiana");
		Title.setBounds(10, 10, 450, 20);
		frame.getContentPane().add(Title);
		
		// Label e campo para ficheiro da rede
		JLabel lblNewLabel_FR = new JLabel("Ficheiro Rede:");
		lblNewLabel_FR.setBounds(10, 40, 100, 15);
		frame.getContentPane().add(lblNewLabel_FR);
		
		txtRede = new JTextField();
		txtRede.setBounds(10, 60, 200, 20);
		frame.getContentPane().add(txtRede);
		txtRede.setColumns(20);
		
		// Botão para escolher ficheiro da rede
		JButton btnEscolherRede = new JButton("Escolher rede");
		btnEscolherRede.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
		        JFileChooser fileChooser = new JFileChooser();
		        fileChooser.setFileFilter(new FileNameExtensionFilter("Rede files", "txt"));
		        
		        int resultado = fileChooser.showOpenDialog(null);
		        
		        if (resultado == JFileChooser.APPROVE_OPTION) {
		            File ficheiro = fileChooser.getSelectedFile();
		            txtRede.setText(ficheiro.getAbsolutePath());
		        }
			}
		});
		btnEscolherRede.setBounds(220, 59, 120, 22);
		frame.getContentPane().add(btnEscolherRede);
		
		// Label e campo para ficheiro de dados
		JLabel lblNewLabel_FD = new JLabel("Ficheiro Dados:");
		lblNewLabel_FD.setBounds(10, 90, 100, 15);
		frame.getContentPane().add(lblNewLabel_FD);
		
		txtDados = new JTextField();
		txtDados.setColumns(20);
		txtDados.setBounds(10, 110, 200, 20);
		frame.getContentPane().add(txtDados);
		
		// Botão para escolher ficheiro de dados
		JButton btnEscolherDados = new JButton("Escolher dados");
		btnEscolherDados.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
		        JFileChooser fileChooser = new JFileChooser();
		        fileChooser.setFileFilter(new FileNameExtensionFilter("CSV files", "csv"));
		        
		        int resultado = fileChooser.showOpenDialog(null);
		        
		        if (resultado == JFileChooser.APPROVE_OPTION) {
		            File ficheiro = fileChooser.getSelectedFile();
		            txtDados.setText(ficheiro.getAbsolutePath());
		            
		            // Cria campos dinamicamente baseado no número de variáveis
		            try {
		                criarCamposDinamicos(ficheiro.getAbsolutePath());
		            } catch (Exception ex) {
		                lblResultado.setText("Erro ao ler ficheiro: " + ex.getMessage());
		            }
		        }
			}
		});
		btnEscolherDados.setBounds(220, 109, 120, 22);
		frame.getContentPane().add(btnEscolherDados);
		
		// Painel rolável para campos de entrada das variáveis
		painelVariaveis = new JPanel();
		painelVariaveis.setLayout(null);
		
		JScrollPane scrollPane = new JScrollPane(painelVariaveis);
		scrollPane.setBounds(10, 145, 460, 150);
		frame.getContentPane().add(scrollPane);
		
		// Botão para executar classificação
		JButton btnClassificar = new JButton("Classificar");
		btnClassificar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				// Obtém caminhos dos ficheiros
		        String caminhoRede = txtRede.getText();
		        String caminhoDados = txtDados.getText();
		        
		        // Valida se ficheiros foram escolhidos
		        if (caminhoRede.isEmpty() || caminhoDados.isEmpty()) {
		            lblResultado.setText("Resultado: Erro - Escolha os ficheiros!");
		            return;
		        }
		        
		        if (numVariaveis == 0) {
		            lblResultado.setText("Resultado: Erro - Escolha ficheiro de dados primeiro!");
		            return;
		        }
		        
		        try {
		            // Lê valores inseridos pelo utilizador
		            int[] valores = new int[numVariaveis];
		            
		            for (int i = 0; i < numVariaveis; i++) {
		                String texto = camposVariaveis[i].getText();
		                if (texto.isEmpty()) {
		                    lblResultado.setText("Resultado: Erro - Preencha todas as variáveis!");
		                    return;
		                }
		                valores[i] = Integer.parseInt(texto);
		            }
		            
		            // Carrega amostra para obter domínios
		            Amostra amostra = new Amostra(caminhoDados);
		            
		            // Carrega estrutura da rede
		            Graphoo grafo = carregarRede(caminhoRede);
		            
		            // Cria a rede bayesiana
		            BN rede = new BN(amostra, grafo, 0.5);
		            
		            // Executa classificação
		            int classe = rede.classify(valores);
		            
		            // Mostra resultado
		            String resultado = "Classe: " + classe;
		            lblResultado.setText("Resultado: " + resultado);
		            
		        } catch (NumberFormatException ex) {
		            lblResultado.setText("Resultado: Erro - Valores inválidos!");
		            return;
		        } catch (Exception ex) {
		            lblResultado.setText("Resultado: Erro - " + ex.getMessage());
		            ex.printStackTrace();
		        }
			}
		});
		btnClassificar.setBounds(10, 310, 120, 25);
		frame.getContentPane().add(btnClassificar);
		
		// Label para mostrar resultado
		lblResultado = new JLabel("Resultado: Aguardando...");
		lblResultado.setBounds(10, 340, 460, 20);
		frame.getContentPane().add(lblResultado);
	}
	
	// Cria campos de entrada dinamicamente baseado no ficheiro CSV
	private void criarCamposDinamicos(String ficheiro) throws Exception {
	    // Remove campos anteriores
	    painelVariaveis.removeAll();
	    
	    // Lê primeira linha do CSV para contar variáveis
	    BufferedReader reader = new BufferedReader(new FileReader(ficheiro));
	    String primeiraLinha = reader.readLine();
	    reader.close();
	    
	    if (primeiraLinha == null) {
	        throw new Exception("Ficheiro vazio!");
	    }
	    
	    // Conta colunas (última é a classe, não conta)
	    String[] colunas = primeiraLinha.split(",");
	    numVariaveis = colunas.length - 1;
	    
	    // Cria array de campos de texto
	    camposVariaveis = new JTextField[numVariaveis];
	    
	    // Cria labels e campos em layout de 2 colunas
	    int coluna = 0;
	    int linha = 0;
	    
	    for (int i = 0; i < numVariaveis; i++) {
	        // Cria label
	        JLabel label = new JLabel("Variável " + i + ":");
	        label.setBounds(10 + (coluna * 230), 10 + (linha * 30), 100, 20);
	        painelVariaveis.add(label);
	        
	        // Cria campo de entrada
	        camposVariaveis[i] = new JTextField();
	        camposVariaveis[i].setBounds(120 + (coluna * 230), 10 + (linha * 30), 100, 20);
	        camposVariaveis[i].setColumns(5);
	        painelVariaveis.add(camposVariaveis[i]);
	        
	        // Calcula posição do próximo campo
	        coluna++;
	        if (coluna >= 2) {
	            coluna = 0;
	            linha++;
	        }
	    }
	    
	    // Define altura do painel para scroll funcionar corretamente
	    int altura = ((numVariaveis + 1) / 2) * 30 + 20;
	    painelVariaveis.setPreferredSize(new java.awt.Dimension(450, altura));
	    
	    // Atualiza interface
	    painelVariaveis.revalidate();
	    painelVariaveis.repaint();
	    
	    lblResultado.setText("Campos criados: " + numVariaveis + " variáveis");
	}
	
	// Lê ficheiro da rede e constrói o grafo
    private Graphoo carregarRede(String ficheiro) throws Exception {
        BufferedReader reader = new BufferedReader(new FileReader(ficheiro));
        
        // Primeira linha contém a dimensão do grafo
        int dim = Integer.parseInt(reader.readLine());
        Graphoo grafo = new Graphoo(dim);
        
        // Linhas seguintes contêm as arestas no formato: origem,destino
        String linha;
        while ((linha = reader.readLine()) != null) {
            String[] partes = linha.split(",");
            int origem = Integer.parseInt(partes[0]);
            int destino = Integer.parseInt(partes[1]);
            grafo.addEdge(origem, destino);
        }
        
        reader.close();
        return grafo;
    }
}
