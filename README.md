# Bayesian network classifier (Java)

Coursework project for *Algorithms and Computational Modelling*, BSc in Biomedical Engineering, Instituto Superior Técnico, 2025/26. Group of 4 students. Code comments and the interface are in Portuguese.

The program learns a Bayesian network from a labelled dataset and uses it to classify new cases. Everything is written from scratch in Java, with no machine learning libraries.

## How it works

Each feature depends on the class and on at most k other features (k = 0, 1 or 2). With k = 0 the model is naive Bayes.

- **Structure learning:** greedy hill climbing over the graph of features. Each step adds, removes or reverses the edge that most improves the MDL score, and stops when no change helps. Several random starting graphs are tried and the best one is kept.
- **Parameters:** conditional probabilities are estimated from counts, with a pseudo-count of 0.5 so that unseen combinations do not get probability zero.
- **Classification:** the predicted class is the one with the highest joint probability.

| File | Role |
|---|---|
| `Amostra.java` | Loads the CSV and counts value combinations |
| `Graphoo.java` | Directed graph over the features, mutual information and MDL score |
| `GreedyHillClimber.java` | Structure search with random restarts |
| `BN.java` | Probabilities and classification |
| `TreinarRedeApp.java` | Interface to train a network, save it and run leave-one-out |
| `NovoClassificarApp.java` | Interface to classify a new case with a saved network |

## Running it

```
javac -encoding UTF-8 -d out src/treino/*.java
java -cp out treino.TreinarRedeApp
java -cp out treino.NovoClassificarApp
```

The input is a CSV with no header, integer-coded values starting at 0, and the class in the last column. Training saves the network next to the data as `<name>_rede.txt`.

The datasets were provided by the course and are not included here.

## Results

Leave-one-out accuracy, with the structure learned again for every left-out case (one random start per case). For k = 1 and k = 2 the range covers three runs.

| Dataset | Cases | Always predict the majority class | k = 0 | k = 1 | k = 2 |
|---|---|---|---|---|---|
| Breast cancer | 683 | 65.0 % | 97.4 % | 97.2–97.4 % | 97.1–97.4 % |
| Diabetes | 768 | 65.1 % | 76.7 % | 77.9–78.3 % | 77.6–78.6 % |
| Hepatitis | 80 | 83.8 % | 90.0 % | 88.8–90.0 % | 88.8–90.0 % |

The learned structure barely changes the result on breast cancer and adds about one point on diabetes. Naive Bayes is already close.

The datasets came already discretised. If that discretisation used the class labels, these numbers are a little optimistic.

**Breast cancer file:** in the version we were given, the diagnosis (444 benign, 239 malignant) is in the first column, while the program reads the class from the last one. The results above were obtained after moving that column to the end. Run on the file as it is, the program predicts a different variable.

## Limitations

- At most two parents per feature, besides the class.
- Counts are recomputed by scanning the whole dataset, so large datasets and k = 2 are slow.
