package logic;

import model.Log;
import jdbc.Database;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Service
public class CheckNet {

    @Autowired
    private Database db;

    @Scheduled(fixedRate = 5000)
    public void run() {
        String status = "OFFLINE";
        long latency = -1;
        long start = System.currentTimeMillis();

        try {
            Process p = new ProcessBuilder("ping", "-c", "1", "-W", "1", "1.1.1.1").start();
            if (p.waitFor() == 0) {
                status = "ONLINE";
                latency = System.currentTimeMillis() - start;
            } else {
                latency = 1000;
            }
        } catch (Exception e) {
            latency = System.currentTimeMillis() - start;
        }

        Log log = new Log(LocalDateTime.now(), status, latency);
        
        db.save(log);
    }
}
