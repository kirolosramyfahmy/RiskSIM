package com.risksim.controller;

import com.risksim.model.Client;
import com.risksim.model.Contract;
import com.risksim.model.SimulationResult;
import com.risksim.service.DataService;
import com.risksim.service.DummyDataGenerator;
import com.risksim.service.SimulationService;
import com.risksim.service.MonteCarloEngine;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.util.Duration;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.DoubleAdder;
import java.util.concurrent.atomic.LongAdder;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class MainController {

    private final DataService dataService;
    private final SimulationService simulationService;

    private ObservableList<Client> clientList;
    private ObservableList<Contract> contractList;

    @FXML private ListView<Client> clientListView;
    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private TableView<Contract> contractTableView;
    @FXML private TableColumn<Contract, String> typeCol;
    @FXML private TableColumn<Contract, Double> amountCol;
    @FXML private TableColumn<Contract, Double> premiumCol;
    
    // Partie Simu
    @FXML private ComboBox<Client> simClientCombo;
    @FXML private ComboBox<Contract> simContractCombo;
    @FXML private TextArea consoleOutput;
    
    // Les résultats ici
    @FXML private TableView<SimulationResult> resultsTableView;
    @FXML private TableColumn<SimulationResult, String> resRiskCol;
    @FXML private TableColumn<SimulationResult, Double> resProbCol;
    @FXML private TableColumn<SimulationResult, String> resOccurredCol;
    @FXML private TableColumn<SimulationResult, Double> resLossCol;
    @FXML private TableColumn<SimulationResult, String> resSeverityCol;
    
    @FXML private PieChart riskChart;
    @FXML private BorderPane chartContainer;
    
    @FXML private ProgressBar simulationProgress;
    
    // Les cartes du dashboard
    @FXML private Label cardTotalLoss;
    @FXML private Label cardEventCount;
    @FXML private Label cardMaxRisk;
    
    public MainController() {
        this.dataService = new DataService();
        this.simulationService = new SimulationService();
    }
    
    @FXML
    public void initialize() {
        // On charge la liste des clients
        clientList = FXCollections.observableArrayList();
        clientListView.setItems(clientList);
        clientListView.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldVal, newVal) -> showClientDetails(newVal)
        );

        // Config du tableau des contrats
        typeCol.setCellValueFactory(new PropertyValueFactory<>("type"));
        amountCol.setCellValueFactory(new PropertyValueFactory<>("insuredValue"));
        premiumCol.setCellValueFactory(new PropertyValueFactory<>("monthlyPremium"));
        contractList = FXCollections.observableArrayList();
        contractTableView.setItems(contractList);
        
        // Config des listes déroulantes (Combo boxes)
        simClientCombo.setItems(clientList);
        simClientCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                simContractCombo.setItems(FXCollections.observableArrayList(newVal.getContracts()));
            } else {
                simContractCombo.getItems().clear();
            }
        });
        
        simClientCombo.setConverter(new javafx.util.StringConverter<Client>() {
            @Override public String toString(Client c) { return c == null ? "" : c.getName(); }
            @Override public Client fromString(String s) { return null; }
        });
        
        simContractCombo.setConverter(new javafx.util.StringConverter<Contract>() {
            @Override public String toString(Contract c) { return c == null ? "" : c.getType() + " - " + c.getInsuredValue() + "€"; }
            @Override public Contract fromString(String s) { return null; }
        });

        // Config du tableau de résultats
        resRiskCol.setCellValueFactory(new PropertyValueFactory<>("riskName"));
        
        // Colonne Proba
        resProbCol.setCellValueFactory(new PropertyValueFactory<>("probability"));
        resProbCol.setCellFactory(tc -> new TableCell<SimulationResult, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("%.1f %%", item * 100));
                }
            }
        });

        // Colonne qui dit si c'est arrivé ou pas (Gère le single run & Monte Carlo)
        resOccurredCol.setCellValueFactory(cellData -> {
            double freq = cellData.getValue().getObservedFrequency();
            if (freq > 0.0 && freq < 1.0) {
                 return new SimpleStringProperty(String.format("%.1f%%", freq * 100));
            } else if (freq >= 1.0) {
                 return new SimpleStringProperty("OUI");
            } else {
                 return new SimpleStringProperty("NON");
            }
        });
        
        resLossCol.setCellValueFactory(new PropertyValueFactory<>("financialLoss"));
        resLossCol.setCellFactory(tc -> new TableCell<SimulationResult, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("%,.2f €", item));
                }
            }
        });
        
        resSeverityCol.setCellValueFactory(new PropertyValueFactory<>("severity"));
        
        // --- Logique pour colorer les lignes ---
        resultsTableView.setRowFactory(tv -> new TableRow<SimulationResult>() {
            @Override
            protected void updateItem(SimulationResult item, boolean empty) {
                super.updateItem(item, empty);
                if (item == null || empty) {
                    setStyle("");
                } else {
                    if ("Critique".equals(item.getSeverity())) {
                         setStyle("-fx-background-color: #fce4ec; -fx-text-fill: #c0392b; -fx-font-weight: bold;"); 
                    } else if (item.getFinancialLoss() > 0) {
                        setStyle("-fx-background-color: #fff8e1; -fx-text-fill: #d35400;");
                    } else {
                        // Normalement CSS gère ça, mais là on reset 'à la main'
                         setStyle(""); 
                    }
                }
            }
        });

        loadDummyData();
    }
    
    private void showClientDetails(Client client) {
        if (client != null) {
            nameField.setText(client.getName());
            emailField.setText(client.getEmail());
            contractList.setAll(client.getContracts());
        } else {
            nameField.clear();
            emailField.clear();
            contractList.clear();
        }
    }

    @FXML
    private void handleLoadDummy() {
        loadDummyData();
    }
    
    private void loadDummyData() {
        clientList.setAll(DummyDataGenerator.generate());
        consoleLog("Données fictives chargées.");
    }

    @FXML
    private void handleSave() {
        try {
            dataService.saveClients(clientList);
            consoleLog("Données sauvegardées avec succès.");
        } catch (IOException e) {
            consoleLog("Erreur de sauvegarde: " + e.getMessage());
        }
    }

    @FXML
    private void handleLoad() {
        List<Client> loaded = dataService.loadClients();
        if (loaded != null && !loaded.isEmpty()) {
            clientList.setAll(loaded);
            consoleLog("Données chargées depuis le fichier.");
        } else {
            consoleLog("Aucune donnée trouvée ou fichier vide.");
        }
    }
    
    @FXML
    private void handleAddClient() {
        TextInputDialog dialog = new TextInputDialog("Nouveau Client");
        dialog.setHeaderText("Entrez le nom du nouveau client");
        Optional<String> result = dialog.showAndWait();
        result.ifPresent(name -> {
            Client c = new Client(name, "");
            clientList.add(c);
            consoleLog("Client ajouté: " + name);
        });
    }
    
    @FXML
    private void handleToggleTheme() {
        if (resultsTableView.getScene() == null) return;
        
        ObservableList<String> stylesheets = resultsTableView.getScene().getStylesheets();
        String darkTheme = getClass().getResource("/com/risksim/style/dark.css").toExternalForm();
        
        if (stylesheets.contains(darkTheme)) {
            stylesheets.remove(darkTheme);
            consoleLog("Thème clair activé.");
        } else {
            stylesheets.add(darkTheme);
            consoleLog("Thème sombre activé");
        }
    }

    @FXML
    private void handleRunSimulation() {
        Contract contract = simContractCombo.getValue();
        if (contract == null) {
            consoleLog("ERREUR: Veuillez sélectionner un contrat.");
            return;
        }

        // On remet l'interface à zéro
        resultsTableView.getItems().clear();
        chartContainer.setCenter(null);
        simulationProgress.setVisible(true);
        simulationProgress.setOpacity(1.0);
        simulationProgress.setProgress(-1.0); 
        consoleLog("Simulation standard (1 an) pour " + contract.getType() + "...");

        PauseTransition pause = new PauseTransition(Duration.seconds(1.0));
        pause.setOnFinished(e -> {
            try {
                runActualSimulation(contract);
                simulationProgress.setProgress(1.0);
                
                FadeTransition fadeOut = new FadeTransition(Duration.seconds(0.5), simulationProgress);
                fadeOut.setFromValue(1.0);
                fadeOut.setToValue(0.0);
                fadeOut.setOnFinished(ev -> simulationProgress.setVisible(false));
                fadeOut.play();
            } catch (Exception ex) {
                consoleLog("ERREUR CRITIQUE: " + ex.getMessage());
                ex.printStackTrace();
                simulationProgress.setVisible(false);
            }
        });
        pause.play();
    }

    @FXML
    private void handleRunMonteCarlo() {
        Contract contract = simContractCombo.getValue();
        if (contract == null) {
            consoleLog("ERREUR: Veuillez sélectionner un contrat.");
            return;
        }

        consoleLog(">>> Lancement Monte Carlo (Moteur Optimisé)...");
        
        // On lance le moteur Monte Carlo
        int iterations = 10_000; // On envoie la sauce avec 10k itérations
        MonteCarloEngine engine = new MonteCarloEngine(simulationService, iterations);

        // Création de la tâche de fond
        Task<MonteCarloEngine.MCResult> task = new Task<>() {
            @Override
            protected MonteCarloEngine.MCResult call() throws Exception {
                // Callback pour la barre de progression (Thread-safe tkt)
                engine.setProgressCallback(p -> updateProgress(p, 1.0));
                return engine.run(contract);
            }
        };

        // Liaison avec l'interface (Binding)
        simulationProgress.visibleProperty().bind(task.runningProperty());
        simulationProgress.progressProperty().bind(task.progressProperty());

        task.setOnSucceeded(e -> {
            MonteCarloEngine.MCResult res = task.getValue();
            resultsTableView.setItems(FXCollections.observableArrayList(res.getAvgResults()));
            updateHistogram(res.getHistogram());
            
            cardTotalLoss.setText(String.format("%,.2f € (Moy.)", res.getAvgTotalLoss()));
            cardEventCount.setText(iterations + " Simu.");
            cardMaxRisk.setText(String.format("%,.0f € (Max Vécue)", res.getMaxScenarioLoss()));
            
             if (res.getAvgTotalLoss() > 5000) {
                 cardTotalLoss.setStyle("-fx-text-fill: #d35400; -fx-font-size: 20px; -fx-font-weight: bold;"); 
             } else {
                 cardTotalLoss.setStyle("-fx-text-fill: #2c3e50; -fx-font-size: 20px; -fx-font-weight: bold;");
             }
            
            consoleLog("Monte Carlo terminé. Moyenne: " + String.format("%,.2f €", res.getAvgTotalLoss()));
        });

        task.setOnFailed(e -> {
            consoleLog("ERREUR MC: " + task.getException().getMessage());
            task.getException().printStackTrace();
        });

        new Thread(task).start();
    }

    private void runActualSimulation(Contract contract) {
        List<SimulationResult> results = simulationService.runSimulation(contract);
        resultsTableView.setItems(FXCollections.observableArrayList(results));
        
        updateChart(results);
        updateDashboardCards(results);
        consoleLog("Simulation terminée.");
    }

    private void updateChart(List<SimulationResult> results) {
        riskChart.getData().clear();
        Map<String, Double> lossByRisk = results.stream()
                .filter(SimulationResult::isOccurred)
                .collect(Collectors.groupingBy(
                        SimulationResult::getRiskName, 
                        Collectors.summingDouble(SimulationResult::getFinancialLoss)
                ));

        if (lossByRisk.isEmpty()) {
             riskChart.setTitle("Aucun Incident");
        } else {
             riskChart.setTitle("Coûts par Sinistre");
             lossByRisk.forEach((name, loss) -> {
                 riskChart.getData().add(new PieChart.Data(name, loss));
             });
        }
        chartContainer.setCenter(riskChart);
    }
    
    private void updateHistogram(Map<String, Integer> data) {
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Tranche de Perte");
        xAxis.setTickLabelRotation(45); 
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Fréquence");
        
        BarChart<String, Number> bc = new BarChart<>(xAxis, yAxis);
        bc.setTitle("Distribution des Pertes (1000 scénarios)");
        bc.setLegendVisible(false);
        
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        data.forEach((bin, count) -> {
            series.getData().add(new XYChart.Data<>(bin, count));
        });
        
        bc.getData().add(series);
        chartContainer.setCenter(bc);
        
        for (XYChart.Data<String, Number> d : series.getData()) {
            if (d.getNode() != null) {
                installTooltip(d);
            } else {
                d.nodeProperty().addListener((obs, oldNode, newNode) -> {
                    if (newNode != null) installTooltip(d);
                });
            }
        }
    }
    
    private void installTooltip(XYChart.Data<String, Number> d) {
        Tooltip t = new Tooltip(d.getYValue() + " occurrences");
        t.setStyle("-fx-font-size: 14px;");
        Tooltip.install(d.getNode(), t);
        
        d.getNode().setOnMouseEntered(ev -> d.getNode().setStyle("-fx-bar-fill: #e67e22;"));
        d.getNode().setOnMouseExited(ev -> d.getNode().setStyle(""));
    }

    private void updateDashboardCards(List<SimulationResult> results) {
        double totalLoss = results.stream().mapToDouble(SimulationResult::getFinancialLoss).sum();
        double maxLoss = results.stream().mapToDouble(SimulationResult::getFinancialLoss).max().orElse(0);
        long accidents = results.stream().filter(SimulationResult::isOccurred).count();
        
        cardTotalLoss.setText(String.format("%,.2f €", totalLoss));
        cardEventCount.setText(String.format("%d", accidents));
        cardMaxRisk.setText(String.format("%,.2f €", maxLoss));
        
        if (totalLoss > 50000) {
            cardTotalLoss.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 26px; -fx-font-weight: bold;");
        } else {
            cardTotalLoss.setStyle("-fx-text-fill: #2c3e50; -fx-font-size: 26px; -fx-font-weight: bold;");
        }
    }
    
    private void consoleLog(String msg) {
        consoleOutput.appendText(msg + "\n");
    }
    
    @FXML
    private void handleExportCSV() {
        if (resultsTableView.getItems().isEmpty()) {
            consoleLog("Aucune donnée à exporter.");
            return;
        }
        
        try {
            String filename = "rapport_simulation_" + System.currentTimeMillis() + ".csv";
            try (java.io.PrintWriter writer = new java.io.PrintWriter(new java.io.File(filename))) {
                writer.println("Scenario;Probabilite;Etat/Frequence;Perte Financiere;Gravite");
                for (SimulationResult res : resultsTableView.getItems()) {
                     String prob = String.format("%.1f%%", res.getProbability() * 100).replace(".", ",");
                     String state;
                     double freq = res.getObservedFrequency();
                     if (freq > 0.0 && freq < 1.0) {
                         state = String.format("%.1f%%", freq * 100).replace(".", ",");
                     } else if (freq >= 1.0) {
                         state = "OUI";
                     } else {
                         state = "NON";
                     }
                     String loss = String.format("%.2f", res.getFinancialLoss()).replace(".", ",");
                     writer.printf("%s;%s;%s;%s;%s%n", res.getRiskName(), prob, state, loss, res.getSeverity());
                }
            }
            consoleLog("Rapport exporté: " + filename);
        } catch (IOException e) {
            consoleLog("Erreur Export: " + e.getMessage());
        }
    }
}
