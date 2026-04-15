package web;

import jdbc.Database;
import model.Log;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

@RestController
public class ReportController {

    @Autowired
    private Database database;

    @GetMapping("/api/report")
    public Map<String, Object> getRawData() {
        List<Log> logs = database.findAll();
        int total = logs.size();
        int online = 0;
        for (Log l : logs) { if (l.getStatus().equals("ONLINE")) online++; }
        
        Map<String, Object> report = new HashMap<>();
        report.put("total_checks", total);
        report.put("uptime_percent", total > 0 ? ((double)online/total)*100 : 0);
        report.put("latest_logs", logs.size() > 10 ? logs.subList(0, 10) : logs);
        return report;
    }

    @GetMapping("/report")
    public String getProcessedReport() {
        List<Log> allLogs = database.findAllByOrderByTimestampDesc();
        
        int total = allLogs.size();
        int online = 0;
        long totalMs = 0;
        for (Log l : allLogs) {
            if (l.getStatus().equals("ONLINE")) {
                online++;
                totalMs += l.getLatencyMs();
            }
        }

        double uptime = (total > 0) ? ((double)online / total) * 100 : 0;
        double avg = (online > 0) ? (double)totalMs / online : 0;

        StringBuilder html = new StringBuilder();
        html.append("<html><body style='font-family: sans-serif; padding: 40px; background: #f8f9fa;'>");
        html.append("<h1 style='color: #333;'>Network Stability: Official Health Report</h1>");
        html.append("<div style='background: white; padding: 20px; border-radius: 10px; box-shadow: 0 4px 6px rgba(0,0,0,0.1);'>");
        
        html.append("<h2>Executive Summary</h2>");
        html.append("<p><b>Uptime:</b> " + String.format("%.2f%%", uptime) + "</p>");
        html.append("<p><b>Avg Latency:</b> " + String.format("%.0f ms", avg) + "</p>");
        html.append("<p style='color: " + (uptime > 95 ? "green" : "red") + "'><b>Status:</b> " + (uptime > 95 ? "EXCELLENT" : "UNSTABLE") + "</p>");
        
        html.append("<h2>Incident History</h2>");
        html.append("<table border='1' style='width: 100%; border-collapse: collapse; text-align: left;'>");
        html.append("<tr style='background: #333; color: white;'><th>Timestamp</th><th>Status</th><th>Latency</th></tr>");
        
        for (Log log : allLogs) {
            String color = log.getStatus().equals("ONLINE") ? "black" : "red";
            html.append("<tr style='color: " + color + "'>");
            html.append("<td style='padding: 8px;'>" + log.getTimestamp() + "</td>");
            html.append("<td style='padding: 8px;'><b>" + log.getStatus() + "</b></td>");
            html.append("<td style='padding: 8px;'>" + log.getLatencyMs() + " ms</td>");
            html.append("</tr>");
        }
        
        html.append("</table></div></body></html>");
        
        return html.toString();
    }
}
