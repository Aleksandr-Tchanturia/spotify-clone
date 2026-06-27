package com.spotifyclone.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/**
 * ცენტრალიზებული ნავიგაცია FXML ეკრანებს შორის (login, register, main player).
 */
public class ViewManager {

    private static Stage primaryStage;
    private static MusicPlayerHolder musicPlayerHolder;

    private ViewManager() {
    }

    public static void init(Stage stage) {
        primaryStage = stage;
    }

    public static void switchTo(String fxmlFile, String title, int width, int height) {
        try {
            URL url = ViewManager.class.getResource("/com/spotifyclone/fxml/" + fxmlFile);
            if (url == null) {
                throw new IllegalStateException("FXML ფაილი ვერ მოიძებნა: " + fxmlFile);
            }
            FXMLLoader loader = new FXMLLoader(url);
            Parent root = loader.load();
            Scene scene = new Scene(root, width, height);
            URL cssUrl = ViewManager.class.getResource("/com/spotifyclone/css/style.css");
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }
            primaryStage.setTitle(title);
            primaryStage.setScene(scene);
            primaryStage.show();
        } catch (IOException e) {
            throw new RuntimeException("ეკრანის ჩატვირთვა ვერ მოხერხდა (" + fxmlFile + "): " + e.getMessage(), e);
        }
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    /** აპლიკაციაში ერთი საერთო MusicPlayerService რომ გავუზიაროთ ეკრანებს შორის (ე.წ. holder pattern). */
    public interface MusicPlayerHolder {
    }
}
