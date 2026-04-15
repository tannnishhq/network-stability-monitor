package main;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@ComponentScan(basePackages = {"main", "ui", "logic", "jdbc", "web"})
@EnableJpaRepositories(basePackages = "jdbc")
@EntityScan(basePackages = "model")
public class App extends Application {

    private ConfigurableApplicationContext context;

    @Override
    public void init() {
        this.context = new SpringApplicationBuilder(App.class).run();
    }

    @Override
    public void start(Stage stage) throws Exception {
        java.net.URL fxmlLocation = getClass().getResource("/monitor.fxml");
        if (fxmlLocation == null) {
            throw new RuntimeException("Could not find monitor.fxml in resources folder!");
        }
        FXMLLoader loader = new FXMLLoader(fxmlLocation);
        
        loader.setControllerFactory(context::getBean);
        
        Parent root = loader.load();
        stage.setTitle("Network Stability Monitor (Spring Boot + Hibernate)");
        stage.setScene(new Scene(root, 800, 600));
        stage.show();
    }

    @Override
    public void stop() {
        this.context.close();
        Platform.exit();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
