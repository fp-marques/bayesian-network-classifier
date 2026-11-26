package treino;

public class GreedyHillClimber {
    
    // Cria um grafo aleatório com no máximo k pais por nó
    public static Graphoo graphoo_random(Amostra a, int k) {
        int N = a.dim();
        Graphoo novo = new Graphoo(N-1);
        
        // Para cada nó (exceto a classe)
        for(int i = 0; i <= N-2; i++) {
            // Define número aleatório de pais (entre 0 e k)
            int pais = (int)(Math.random() * (k+1));
            
            // Tenta adicionar os pais
            for(int j = 0; j<pais; j++) {
                int aleatorio = (int)(Math.random() * (N-1));
                
                // Verifica se aresta já existe
                if (novo.edgeQ(aleatorio, i)) {
                }
                // Verifica se é o próprio nó
                else if (aleatorio == i) {
                }
                // Verifica se criaria ciclo
                else if (novo.pathQ(i, aleatorio)) {
                }
                // Se passou nas validações, adiciona aresta
                else {
                    novo.addEdge(aleatorio, i);
                }
            }
        }
        return novo;
    }

    // Otimiza o grafo usando hill climbing
    public static Graphoo otimizar(Graphoo novo, Amostra a, int k) {
        int N = a.dim();
        boolean melhorou = true;
        
        // Continua enquanto houver melhorias
        while(melhorou) {
            melhorou = false;
            double melhor_delta = 0;
            int melhor_op = -1, melhor_o = -1, melhor_d = -1;
            
            // Testa todas as operações possíveis em todas as arestas
            for(int o=0; o<=N-2; o++) {
                for(int d=0; d<=N-2; d++) {
                    if(o == d) {
                        continue;
                    }
                    
                    // Testa as 3 operações: remover (0), inverter (1), adicionar (2)
                    for(int op=0; op<=2; op++) {
                        double delta = novo.MDLdelta(a, o, d, op, k);
                        
                        // Guarda a melhor operação encontrada
                        if(delta>melhor_delta) {
                            melhor_delta = delta;
                            melhor_op = op;
                            melhor_d = d;
                            melhor_o = o;
                        }
                    }
                }
            }
            
            // Se encontrou melhoria, aplica a operação
            if(melhor_op != -1) {
                melhorou = true;
            }
            if(melhor_op==2) {
                novo.addEdge(melhor_o, melhor_d);
            } else if(melhor_op==1) {
                novo.invertEdge(melhor_o, melhor_d);
            } else if(melhor_op==0){
                novo.removeEdge(melhor_o, melhor_d);
            } 
        }
        return novo;
    }

    // Executa o algoritmo completo com várias tentativas
    public static Graphoo learn(Amostra a, int k, int numTentativas) {
        double best_MDL = Double.NEGATIVE_INFINITY;
        Graphoo best_graphoo = null;
        
        // Executa numTentativas vezes e fica com o melhor resultado
        for(int i=1; i<= numTentativas; i++) {
            // Cria grafo aleatório
            Graphoo random = graphoo_random(a, k); 
            random.clearCache();
            
            // Otimiza o grafo
            Graphoo random_otimizado = otimizar(random, a, k);
            double MDL = random_otimizado.MDLs(a);
            
            // Atualiza o melhor grafo se este for superior
            if(MDL>best_MDL) {
                best_MDL = MDL;
                best_graphoo = random_otimizado;
            }
        }
        return best_graphoo;
    }
}
