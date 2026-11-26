package treino;
import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.HashMap;

public class Graphoo {
	int dim;  // Número de nós no grafo
	          // Se tiver 11 variáveis, grafo tem 10 nós (sem classe)
	
	LinkedList<Integer>[] la;  // la[i] = lista dos PAIS do nó i
	
	private java.util.HashMap<String, Double> cacheI;
	// Construtor: Cria grafo vazio (apenas com nós)
	public Graphoo(int dimensão) {
		super();
		this.dim = dimensão;
		this.la = new LinkedList[dimensão];  // Cria array de listas (lista do array vai ter o os pais do nó) [{}, {}, {}, {}]
		
		// Inicializa cada posição com uma lista vazia
		for (int i = 0; i < la.length; i++) {
			this.la[i] = new LinkedList<Integer>();
		}
		this.cacheI = new java.util.HashMap<>();
		// Exemplo: Graphoo(4) cria grafo:
		// 0  1  2  3  (4 nós isolados)
	}
	// Método auxiliar: Remove último caractere de string
	static String removeLastChar(String s) {
		// Usado para remover vírgula final em "(1,2),(3,4),"
		return (s == null || s.length() == 0)
		      ? ""  // String vazia se null ou vazia
		      : (s.substring(0, s.length() - 1));  // Remove último char
	}
	// Método auxiliar: Converte grafo em string de arestas
	String toStringaux() {
		String s = "";
		
		// Percorre todos os pares (i,j)
		for (int i = 0; i < dim; i++) {
			for (int j = 0; j < dim; j++) {
				// Se existe aresta i→j
				if (edgeQ(i, j)) {
					s = s + "(" + i + "," + j + ")" + ",";
				}
			}
		}
		// Remove última vírgula e adiciona { }
		return "{" + removeLastChar(s) + "}";
		// Exemplo: "{(0,1),(0,2),(1,3)}"
	}
	// Método: toString - representação do grafo
	@Override
	public String toString() {
		return "Graph [dim=" + dim + ", V=" + toStringaux() + "]";
	}
	
	// Método: Adicionar aresta origem→destino
	public void addEdge(int o, int d) {
		// Adiciona 'o' à lista de pais de 'd'
		this.la[d].add(o); // Não valida ciclos nem grau máximo!
	}

	// Método: Remover aresta origem→destino
	public void removeEdge(int o, int d) {
		// Remove 'o' da lista de pais de 'd'
		this.la[d].remove((Integer)o); // Integer serve para remover o valor 0 e não a posição 0
	}
	
	// Método: Inverter aresta
	public void invertEdge(int o, int d) {
		this.la[d].remove((Integer)o);  // Remove aresta o→d
		this.la[o].add(d);   			// Adiciona aresta d→o
	}
	// Método: Verificar se existe aresta origem→destino
	public boolean edgeQ(int o, int d) {
		// Verifica se 'o' está na lista de pais de 'd'
		return la[d].contains(o);
	}
	// Método: Obter pais de um nó (referência direta)
	public LinkedList<Integer> parents(int d) { // Retorna a lista original
		return la[d];
	}
	// Método: Obter cópia dos pais (seguro)
	public LinkedList<Integer> parentsCopy(int d) {
		return new LinkedList<Integer>(la[d]); // Retorna uma cópia da lista
	}
	// Método: BFS (Breadth-First Search) - Encontrar ancestrais
	public LinkedList<Integer> BFSParents(int d) {
		// Encontra todos os ancestrais de 'd' (pais, avós, etc.)
		
		LinkedList<Integer> visited = new LinkedList<Integer>(); // Lista vazia
		boolean v[] = new boolean[dim];  // Marca nós visitados
		LinkedList<Integer> toProcess = new LinkedList<Integer>();  // Fila vazia
		
		toProcess.add(d);  // Começa por 'd'
		
		while (!toProcess.isEmpty()) {
			int n = toProcess.remove();  // Tira da fila e guarda-a
			
			if (!v[n]) {  // Se ainda não visitado
				visited.add(n);  // Marca como visitado
				v[n] = true;
				toProcess.addAll(parents(n));  // Adiciona pais à fila
			}
		}
		return visited;
		// Grafo: 0→1→2→3
		// BFSParents(3) retorna {3, 2, 1, 0}
	}
	// Método: Verificar se existe caminho origem→destino
	public boolean pathQ(int o, int d) {
		// Pergunta: "Há caminho de o até d?"
		// Faz BFS a partir de 'd' procurando 'o'
		
		boolean v[] = new boolean[dim];  // Nós visitados
		boolean found = false;
		LinkedList<Integer> toProcess = new LinkedList<Integer>();
		
		toProcess.add(d);  // Começa de 'd'
		
		while (!toProcess.isEmpty() && !found) {
			int n = toProcess.remove();
			
			if (n == o) {  // Encontrou
				found = true;
			}
			
			if (!v[n] && !found) {
				v[n] = true;
				toProcess.addAll(parents(n));  // Explora pais
			}
		}
		return found;
		// Grafo: 0→1→2→3
		// pathQ(0, 3) = true  (há caminho 0→1→2→3)
		// pathQ(3, 0) = false (não há caminho inverso)
	}
	// Método: Verificar se há ciclo a partir de um nó
	public boolean cycleQ(int d) {
		// Verifica se 'd' faz parte de um ciclo
		
		boolean b = false;  // Encontrou ciclo?
		boolean v[] = new boolean[dim];  // Nós visitados
		LinkedList<Integer> toProcess = new LinkedList<Integer>();
		
		toProcess.add(d);
		
		while (!toProcess.isEmpty() && !b) {
			int n = toProcess.remove();
			
			if (!v[n]) {  // Na lista de posições o v[n] está true
				v[n] = true;
				toProcess.addAll(parents(n));
			}
			else {  // Já visitou = CICLO!
				b = true;
			}
		}
		return b;
	}

	// Logaritmo base 2
	public double log2(double v) {
		// Calcula log₂(v)
		// Fórmula: log₂(v) = ln(v) / ln(2)
		return Math.log(v) / Math.log(2);
	}
	
	// Método: Calcular Informação Mútua Condicional
	double I(int i, Amostra a) {
	    // Cache: Verificar se já calculámos este I()
	    
	    // Criar chave única para este cálculo
	    String chave = "I_" + i + "_pais" + parents(i).toString();
	    
	    // Verificar se está no cache
	    if (cacheI.containsKey(chave)) {
	        return cacheI.get(chave);  //
	    }
	    
	    // Se não está no cache, CALCULAR (código original)
	    
	    int classe = a.dim() - 1;
	    LinkedList<Integer> pars = parents(i);
	    double m = a.length();
	    double s = 0.0;
	    
	    // CASO 1: Sem pais
	    if (pars.size() == 0) {
	        // I(Xi; ∅ | C) = 0
	    }
	    
	    // CASO 2: 1 pai
	    if (pars.size() == 1) {
	        int pai = pars.get(0);
	        
	        for (int di = 0; di < a.domain(i); di++)
	            for (int pi = 0; pi < a.domain(pai); pi++)
	                for (int c = 0; c < a.domain(classe); c++) {
	                    
	                    double Prtc = a.count(classe, c);
	                    double Prtwc = a.count(pai, classe, pi, c);
	                    double Prtdc = a.count(i, classe, di, c);
	                    double Prtdwc = a.count(i, pai, classe, di, pi, c);
	                    
	                    if (Prtdwc > 0) {
	                        double Paux = (Prtdwc * Prtc) / (Prtdc * Prtwc);
	                        s = s + Prtdwc * log2(Paux);
	                    }
	                }
	    }
	    
	    // CASO 3: 2 pais
	    if (pars.size() == 2) {
	        int pai0 = pars.get(0);
	        int pai1 = pars.get(1);
	        
	        for (int di = 0; di < a.domain(i); di++)
	            for (int pi = 0; pi < a.domain(pai0); pi++)
	                for (int pi1 = 0; pi1 < a.domain(pai1); pi1++)
	                    for (int c = 0; c < a.domain(classe); c++) {
	                        
	                        double Prtc = a.count(classe, c);
	                        double Prtwc = a.count(pai0, pai1, classe, pi, pi1, c);
	                        double Prtdc = a.count(i, classe, di, c);
	                        double Prtdwc = a.count(i, pai0, pai1, classe, di, pi, pi1, c);
	                        
	                        if (Prtdwc > 0) {
	                            double Paux = (Prtdwc * Prtc) / (Prtdc * Prtwc);
	                            s = s + Prtdwc * log2(Paux);
	                        }
	                    }	
	    } 
	    double resultado = s / m;
	    
	    cacheI.put(chave, resultado);  // Guardamos o resultado
	    
	    return resultado;
	}
	
	// Método: Calcular Log-Likelihood (LL)
	public double LL(Amostra a) {
		// LL = m × Σ I(Xi; Πi⁻ | C)
		// Soma das informações mútuas de todas as variáveis a multiplicar pela quantiade de váriaveis
		
		int classe = a.dim() - 1;
		double r = 0.0;
		double m = a.length();
		
		// Soma I para cada variável (exceto classe)
		for (int i = 0; i < classe; i++) {
			r += I(i, a);
		}
		
		return r * m;
	}

	// Método: Calcular MDL (Minimum Description Length)
	double MDL(Amostra a) {
		// Objetivo: minimizar o MDL -> Menor MDL = melhor grafo
		// MDL = (log₂ m)/2 × |Θ| - LL
		// Penalização pela complexidade - Verosimilhança
		
		double theta = 0;  // Número de parâmetros
		int classe = a.dim() - 1;
		
		// Conta parâmetros para cada variável
		for (int i = 0; i < a.dim() - 1; i++) {
			// |Θi| = (ri - 1) × qi × |C|
			// ri = cardinalidade de Xi
			// qi = cardinalidade dos pais de Xi
			theta = theta + (a.domain(i) - 1) * a.domain(parents(i)) * a.domain(classe);
		}
		
		// Adiciona parâmetros da classe
		theta = theta + a.domain(classe) - 1;
		
		// Fórmula completa
		return theta * log2(a.length()) / 2 - LL(a);
	}
	// Método: MDL com sinal trocado (MAXIMIZAR)
	public double MDLs(Amostra a) {
		// Retorna -MDL
		// Útil para maximização (em vez de minimização)
		return -MDL(a);
	}
	// Método: MDLs com sinal trocado (MAXIMIZAR)
	public double MDLdelta(Amostra a, int o, int d, int op, int k) {
		if(op==2 && (edgeQ(o, d) || pathQ(d, o)  || parents(d).size()==k)) {
			return 0;
		} 
		else if(op==2) {                             //inserir
		    double mdl_antes = MDLs(a);
		    addEdge(o, d);
		    double mdl_depois = MDLs(a);
		    removeEdge(o, d);  // ← DESFAZ!
		    return mdl_depois - mdl_antes;
		}
		else if(op==1 && (!edgeQ(o, d) || parents(o).size()==k)) {
			return 0;
		}
		else if(op==1) {
		    // Testar se cria ciclo REMOVENDO primeiro
		    removeEdge(o, d);
		    boolean criaCiclo = pathQ(o, d);  // Caminho sem aresta direta?
		    addEdge(o, d);  // Volta ao normal
		    
		    if(criaCiclo) {
		        return 0;  // Bloqueia se criar ciclo
		    }                                    //inverter
			double mdl_antes = MDLs(a);
		    invertEdge(o, d);
		    double mdl_depois = MDLs(a);
		    invertEdge(d, o);  // ← DESFAZ!
		    return mdl_depois - mdl_antes;
		}
		else if(op==0 && (!edgeQ(o, d))) {           //remover
			return 0;
		}
		else if(op==0) { //remover
			double mdl_antes = MDLs(a);
		    removeEdge(o, d);
		    double mdl_depois = MDLs(a);
		    addEdge(o, d);  // ← DESFAZ!
		    return mdl_depois - mdl_antes;
		}
		return 0;
	}
	public void clearCache() {
	    this.cacheI.clear();
	}

}
