# RiskSim

Petite app de simulation de risques financiers pour l'industrie. L'idée c'est de lancer des **simulations Monte Carlo** pour voir ce qui peut casser et combien ça va coûter en cas de pépin.

## Contenu

- **Moteur Monte Carlo** : On fait tourner +10,000 itérations en parallèle. C'est rapide et précis.
- **Gestion des Risques** : On gère les lois Normales (classique) et Pareto (pour les gros crashs type Cyber Attaque).
- **Interface Sympa** : Dashboard en temps réel, graphiques interactifs et évidemment un **Mode Sombre**.
- **Code Solide** : C'est du Java 17 avec JavaFX. L'architecture est propre (MVC + Strategy), tout est modulable.

## Pour tester

```bash
git clone https://github.com/kirolosramyfahmy/RiskSIM.git
mvn clean install
mvn javafx:run
```

C'est surtout une démo technique pour montrer du code performant et bien architecturé.
