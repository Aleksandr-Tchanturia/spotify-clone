package com.spotifyclone;

import com.spotifyclone.util.DatabaseManager;
import com.spotifyclone.util.DataSeeder;
import com.spotifyclone.util.PlayerContext;
import com.spotifyclone.util.ViewManager;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * აპლიკაციის შესასვლელი წერტილი.
 * ბაზის ინიციალიზაცია/seed ხდება გაშვებისთანავე, შემდეგ ჩაირთვება login ეკრანი.
 */
public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        DatabaseManager.initialize();
        DataSeeder.seedIfEmpty();

        ViewManager.init(primaryStage);
        primaryStage.setMinWidth(1000);
        primaryStage.setMinHeight(650);
        ViewManager.switchTo("login.fxml", "Spotify Clone — შესვლა", 1000, 650);

        primaryStage.setOnCloseRequest(event -> {
            // აპლიკაციის დახურვისას ვაჩერებთ მუსიკას, რომ background thread არ დარჩეს ჩამორჩენილი
            PlayerContext.getMusicPlayerService().stop();
        });
    }

    public static void main(String[] args) {
        launch(args);
    }
}
