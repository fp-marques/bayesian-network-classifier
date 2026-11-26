package treino;

import java.io.BufferedReader;      // Para ler ficheiros linha a linha
import java.io.FileNotFoundException; // Exceção se ficheiro não existir
import java.io.FileReader;           // Para abrir ficheiros
import java.io.IOException;          // Exceções de input/output
import java.util.ArrayList;          // Lista dinâmica
import java.util.Arrays;             // Utilitários para arrays
import java.util.LinkedList;         // Lista ligada (não usada nesta classe)

public class Amostra {
	// Amostra serve para guardar os dados do CSV em memória
	
	ArrayList<int []> lista;   // Lista de vetores (cada linha do CSV)
	
	private int [] maximos;  // Array com valor MÁXIMO de cada coluna

	// 1º Construtor: Amostra vazia
	
	public Amostra() {
		this.lista = new ArrayList<int []>();   // Cria lista vazia
												// maximos continua null (será preenchido quando adicionar primeiro vetor)
	}

	// Convert: Converte linha CSV em array de ints (Auxiliar)
	static int [] convert (String line) {
			
			String cvsSplitBy = ",";  // Separador CSV
			
			String[] strings = line.split(cvsSplitBy); // Divide a linha pelos separadores
			
			int[] stringToIntVec = new int[strings.length]; // Cria array de inteiros do mesmo tamanho
			
			for (int i = 0; i < strings.length; i++) // Converte cada string em int
				stringToIntVec[i] = Integer.parseInt(strings[i]);

			return stringToIntVec;
		}
	
	// 2º Construtor: Carregar diretamente de ficheiro CSV
	public Amostra(String csvFile) {
		
		this.lista = new ArrayList<int []>();  // Inicializa lista vazia
		this.maximos = null;
		
		BufferedReader br = null;  // Objeto para ler ficheiro
		String line = "";          // Variável para guardar cada linha

		try {
			// Abre o ficheiro
			br = new BufferedReader(new FileReader(csvFile));
			
			// Lê linha a linha até acabar (readLine() retorna null no fim)
			while ((line = br.readLine()) != null) {	
				add(convert(line));  // Converte linha e adiciona à amostra
			}

		} catch (FileNotFoundException e) {
			e.printStackTrace();  // Se ficheiro não existir
		} catch (IOException e) {
			e.printStackTrace();  // Se houver erro ao ler
		} finally {
			// SEMPRE executa, mesmo com erros
			if (br != null) {
				try {
					br.close();  // Fecha o ficheiro
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
		}
	}

	// Método: Retorna o número de variáveis (dimensão)
	public int dim() {
		return maximos.length; // Número de variáveis/colunas (Contando com a classe)
	}

	// Método: Adicionar um vetor à amostra e cálcula os maximos
	public void add (int[] v) {	
		if (maximos == null) {
			// Primeiro vetor - inicializar maximos
			maximos = new int[v.length];  // Cria array do mesmo tamanho
			
			System.arraycopy(v, 0, maximos, 0, v.length); // Copia vetor para maximos
		}
		else {
			// Vetores seguintes - atualizar máximos
			for (int i = 0; i < maximos.length; i++) {
				if (maximos[i] < v[i]) {
					maximos[i] = v[i];  // Atualiza se encontrar valor maior
				}
			}
		}
		lista.add(v);  // Adiciona o vetor à lista
	}

	// Método: Número de observações (linhas)
	public int length() {
		return lista.size(); // Se há 683 linhas no CSV, length() = 683
	}
	// Método: Obter vetor na posição i
	public int[] element(int i) {
		return lista.get(i); // element(0) retorna primeiro vetor
	}
	// Método privado: Verificar se linha j satisfaz condição
	private boolean equalQ(int[] var, int[] val, int j) {
		// Exemplo: equalQ([0, 2], [1, 3], 5)
		// var = colunas; val = valores;  j = linha
		// Pergunta: "A linha 5 tem X0=1 E X2=3?"
		
		boolean r = true;  // Assume que é verdade
		
		if (var != null) {
			int v[] = lista.get(j);  // Pega linha j
			
			// Verifica cada condição
			for (int i = 0; i < var.length && r; i++) {
				if (v[var[i]] != val[i]) {
					r = false;  // Se alguma não bater, retorna false
				}
			}
		}
		return r;
	}
	// Método: Contar ocorrências (versão genérica)
	public int count(int[] var, int[] val) {
		// Exemplo: count([0, 2], [1, 3])
		// Pergunta: "Quantas linhas têm X0=1 E X2=3?"
		
		int r = 0;  // Contador
		
		// Percorre todas as linhas
		for (int j = 0; j < length(); j++) {
			if (equalQ(var, val, j)) {  // Se linha j satisfaz condições
				r += 1;                  // Incrementa contador
			}
		}
		return r;
	}

	// Método: Domínio (quantas combinações possíveis)
	public int domain(int var[]) {
		// Exemplo: domain([0, 1])
		// Se X0 tem valores {0,1,2} (máximo=2, então 3 valores)
		// E X1 tem valores {0,1} (máximo=1, então 2 valores)
		// Domínio = 3 × 2 = 6 combinações possíveis
		
		if (var == null)
			return 0;
		else {
			int r = 1;  // Número de combinações inicializada a 1
			
			for (int i = 0; i < var.length; i++) {
				// Para cada variável, multiplica pelo número de valores
				r *= (maximos[var[i]] + 1);
				// +1 porque se máximo é 2, há valores {0,1,2} = 3 valores
			}
			return r;
		}
	}
	// Método: Domínio para LinkedList (sobrecarga)
	public int domain(LinkedList<Integer> var) { // Mesma lógica mas aceita LinkedList em vez de array
		if (var == null)
			return 0;
		else {
			int r = 1;
			for (int i = 0; i < var.size(); i++)
				r *= (maximos[var.get(i)] + 1);
			return r;
		}
	}
	// Método: Domínio para uma variável só
	public int domain(int v) {
		return maximos[v] + 1;
	}
	// Métodos: Count sobrecarregados (atalhos)
	public int count(int var, int val) { 	// Contar com 1 variável
		// Atalho para: count([var], [val])
		int r = 0;
		int vars[] = {var};
		int vals[] = {val};
		for (int j = 0; j < lista.size(); j++)
			if (equalQ(vars, vals, j)) r += 1;
		return r;
	}
	
	// Contar com 2 variáveis
	public int count(int var1, int var2, int val1, int val2) {
		// Atalho para: count([var1, var2], [val1, val2])
		int r = 0;
		int vars[] = {var1, var2};
		int vals[] = {val1, val2};
		for (int j = 0; j < lista.size(); j++)
			if (equalQ(vars, vals, j)) r += 1;
		return r;
	}
	
	// Contar com 3 variáveis
	public int count(int var1, int var2, int var3, int val1, int val2, int val3) {
		int r = 0;
		int vars[] = {var1, var2, var3};
		int vals[] = {val1, val2, val3};
		for (int j = 0; j < lista.size(); j++)
			if (equalQ(vars, vals, j)) r += 1;
		return r;
	}
	
	// Contar com 4 variáveis
	public int count(int var1, int var2, int var3, int var4, 
	                 int val1, int val2, int val3, int val4) {
		int r = 0;
		int vars[] = {var1, var2, var3, var4};
		int vals[] = {val1, val2, val3, val4};
		for (int j = 0; j < lista.size(); j++)
			if (equalQ(vars, vals, j)) r += 1;
		return r;
	}
	// Método: toString - representação em texto
	@Override
	public String toString() {
		// Constrói string com os dados
		String s = "\n[\n";
		if (lista.size() > 0) 
			s += Arrays.toString(lista.get(0));  // Primeira linha
		
		for (int i = 1; i < lista.size(); i++)
			s += "\n" + Arrays.toString(lista.get(i));  // Outras linhas
		s += "\n]";
		
		// Calcula domínios (número de valores de cada variável)
		int [] mydomain = new int[maximos.length];
		for (int i = 0; i < maximos.length; i++)
			mydomain[i] = maximos[i] + 1;  // +1 porque inclui 0
			
		return "Domínios    \n" + Arrays.toString(mydomain) + 
		       "\n" + "Amostra " + s;
	}
}

