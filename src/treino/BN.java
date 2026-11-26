package treino;
import java.util.LinkedList;

public class BN {
	// Atributos:
	
	Amostra a;   // Dados de treino (para calcular probabilidades)
	Graphoo g;   // Estrutura do grafo (dependências entre variáveis)
	double S;    // Pseudo-contagem (smoothing para evitar P=0)
	             // Tipicamente S = 0.5
	// Construtor: Criar Rede Bayesiana
	public BN(Amostra a, Graphoo g, double s) {
		super();
		this.a = a;  
		this.g = g;  
		S = s;       

	}
	// toString: Representação da rede
	@Override
	public String toString() {
		return "BN [a=" + a + ", g=" + g + ", S=" + S + "]";
	}
	// Método: Calcular θ (Theta) = P(Xi | pais, classe)
	double theta(int i, int v[]) {
		// Calcula: P(Xi = v[i] | pais = v[pais], C = v[classe])
		// Com pseudo-contagem S para evitar probabilidade 0
		
		LinkedList<Integer> pais = g.parents(i);  // Pais de Xi
		int classe = v.length - 1;  // Índice da classe (última posição)
		
		// 1º Caso: Sem pais (só depende da classe)
		if (pais.size() == 0) {
			// P(Xi = v[i] | C = v[classe])
			
			// Numerador: quantas vezes Xi=v[i] E C=v[classe]
			double numerador = a.count(i, classe, v[i], v[classe]) + S;
			
			// Denominador: quantas vezes C=v[classe]
			// Multiplicado por número de valores possíveis de Xi
			double denominador = a.count(classe, v[classe]) + S * a.domain(i);
			
			return numerador / denominador;
		}
		// 2º Caso: 1 pai
		if (pais.size() == 1) {
			int pai = pais.getFirst();  // Índice do pai
			// Numerador: count(Xi=v[i], pai=v[pai], C=v[classe])
			double numerador = a.count(i, pai, classe, v[i], v[pai], v[classe]) + S;
			
			// Denominador: count(pai=v[pai], C=v[classe])
			double denominador = a.count(pai, classe, v[pai], v[classe]) + S * a.domain(i);
			
			return numerador / denominador;

		}
		// 3º Caso: 2 pais
		if (pais.size() == 2) {
			int pai1 = pais.getFirst();  // Primeiro pai
			int pai2 = pais.getLast();   // Segundo pai
			
			// Numerador: count(Xi=v[i], pai1=v[pai1], pai2=v[pai2], C=v[classe])
			double numerador = a.count(i, pai1, pai2, classe, 
			                          v[i], v[pai1], v[pai2], v[classe]) + S;
			
			// Denominador: count(pai1=v[pai1], pai2=v[pai2], C=v[classe])
			double denominador = a.count(pai1, pai2, classe, 
			                             v[pai1], v[pai2], v[classe]) + S * a.domain(i);
			
			return numerador / denominador;
		}
		
		return 0;  // Caso não tenha 0, 1 ou 2 pais
	}
	
	// Método: Calcular probabilidade P(v) usando a rede
	public double prob(int v[]) {
		// Calcula: P(X1=v[0], X2=v[1], ..., Xn=v[n-1], C=v[classe])
		// Usando fatorização da rede Bayesiana
		
		int classe = v.length - 1;
		
		// Começa com P(C = v[classe])
		double p = (double) a.count(classe, v[classe]) / a.length();
		
		// Multiplica por cada P(Xi | pais, classe)
		for (int i = 0; i < classe; i++) {
			p = p * theta(i, v);
		}
		
		return p;
		// FÓRMULA DA REDE BAYESIANA:
		// P(X1,...,Xn,C) = P(C) × ∏ P(Xi | pais(Xi), C)
		//
		// Exemplo com grafo: C → X1 → X2
		// P(X1,X2,C) = P(C) × P(X1|C) × P(X2|X1,C)
	}

	// Método: Classificar novo exemplo (SEM classe)
	public int classify(int m[]) {
		// Recebe: vetor SEM classe [x1, x2, ..., xn]
		// Retorna: classe mais provável
		
		int classe = a.dim() - 1;  // Índice da classe
		
		// Cria vetor completo (com espaço para classe)
		int na[] = new int[m.length + 1];
		
		// Copia valores conhecidos
		for (int i = 0; i < m.length; i++)
			na[i] = m[i];
		
		// Variáveis para encontrar melhor classe
		double pmax = 0;   // Maior probabilidade encontrada
		int mc = -1;       // Melhor classe
		
		// Testa cada classe possível
		for (int c = 0; c < a.domain(classe); c++) {
			na[na.length - 1] = c;  // Define classe = c
			
			// Calcula P(dados, classe=c)
			if (prob(na) > pmax) {
				pmax = prob(na);  // Atualiza máximo
				mc = c;           // Guarda melhor classe
			}
		}
		
		return mc;  // Retorna classe com maior probabilidade
	}
}


