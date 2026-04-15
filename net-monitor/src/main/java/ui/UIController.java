package ui;

import model.Log;
import jdbc.Database;
import logic.CheckNet;
import javafx.application.Platform;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
public class UIController {

    @FXML private LineChart<String, Number> latencyChart;
    @FXML private TableView<Log> logTable;
    @FXML private TableColumn<Log, String> timestampColumn;
    @FXML private TableColumn<Log, String> statusColumn;
    @FXML private TableColumn<Log, Number> latencyColumn;
    @FXML private Label statusLabel;
    @FXML private Label uptimeLabel;
    @FXML private Label avgLatencyLabel;
    @FXML private Label offlineLabel;

    @Autowired
    private Database database;

    private XYChart.Series<String, Number> series;
    private ObservableList<Log> logList = FXCollections.observableArrayList();
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

    @FXML
    public void initialize() {
        series = new XYChart.Series<>();
        series.setName("Latency (ms)");
        latencyChart.getData().add(series);
        latencyChart.setAnimated(false);

        timestampColumn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTimestamp().format(TIME_FORMATTER)));
        statusColumn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatus()));
        latencyColumn.setCellValueFactory(d -> new SimpleLongProperty(d.getValue().getLatencyMs()));
        logTable.setItems(logList);

        startUIPolling();
    }

    private void startUIPolling() {
        Thread t = new Thread(() -> {
            while(true) {
                List<Log> logs = database.findAllByOrderByTimestampDesc();
                if (!logs.isEmpty()) {
                    Log latest = logs.get(0);
                    Platform.runLater(() -> {
                        updateUI(latest);
                        updateStats(logs);
                    });
                }
                try { Thread.sleep(2000); } catch(Exception e) {}
            }
        });
        t.setDaemon(true);
        t.start();
    }

    private void updateUI(Log log) {
        String time = log.getTimestamp().format(TIME_FORMATTER);
        if (series.getData().isEmpty() || !series.getData().get(series.getData().size()-1).getXValue().equals(time)) {
            series.getData().add(new XYChart.Data<>(time, log.getLatencyMs()));
            if (series.getData().size() > 20) series.getData().remove(0);
            
            logList.add(0, log);
            if (logList.size() > 50) logList.remove(50);
        }
        
        statusLabel.setText("Status: " + log.getStatus());
        statusLabel.setStyle(log.getStatus().equals("ONLINE") ? "-fx-text-fill: green;" : "-fx-text-fill: red;");
    }

    private void updateStats(List<Log> logs) {
        int on = 0; long sum = 0;
        for (Log l : logs) {
            if (l.getStatus().equals("ONLINE")) { on++; sum += l.getLatencyMs(); }
        }
        uptimeLabel.setText(String.format("%.1f%%", ((double)on/logs.size())*100));
        avgLatencyLabel.setText(on > 0 ? (sum/on) + " ms" : "0 ms");
        offlineLabel.setText(String.valueOf(logs.size() - on));
    }
}
