import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.List;

public class Launcher extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Watchlist Movie Fetcher");


        TextField usernameInput = new TextField();
        usernameInput.setPromptText("Letterboxd Benutzernamen eingeben...");
        usernameInput.setStyle("-fx-font-size: 14px;");

        Button btn = new Button("Get Movie");

        TextArea textArea = new TextArea();
        textArea.setEditable(false);
        textArea.setWrapText(true);
        textArea.setStyle("-fx-font-size: 16px;");

        Hyperlink hyperlink = new Hyperlink("https://1shows.org");
        hyperlink.setVisible(false);
        hyperlink.setOnAction(e -> getHostServices().showDocument(hyperlink.getText()));

        btn.setOnAction(event -> {

            String username = usernameInput.getText().trim();

            if (!username.isEmpty()) {
                textArea.setText("Lade Filme für '" + username + "'...\nBitte warten...");
                btn.setDisable(true);
                hyperlink.setVisible(false);


                new Thread(() -> {
                    try {
                        Scraper scraper = new Scraper(username);
                        List<Movie> movieList = scraper.scrapeMovies();

                        if (movieList.isEmpty()) {
                            Platform.runLater(() -> {
                                textArea.setText("Keine Filme gefunden oder Profil existiert nicht.");
                                btn.setDisable(false);
                            });
                            return;
                        }

                        Movie selectedMovie = Randomizer.selectMovie(movieList);

                        String output = "Title: " + selectedMovie.title() + "\n"
                                + "Director: " + selectedMovie.director() + "\n"
                                + "Duration: " + selectedMovie.length() + " mins\n"
                                + "Description: " + selectedMovie.description();

                        Platform.runLater(() -> {
                            textArea.setText(output);
                            hyperlink.setVisible(true);
                            btn.setDisable(false);
                        });

                    } catch (Exception e) {
                        Platform.runLater(() -> {
                            textArea.setText("Fehler beim Laden: " + e.getMessage());
                            btn.setDisable(false);
                        });
                    }
                }).start();

            } else {
                textArea.setText("Bitte gib einen Benutzernamen ein!");
            }
        });

        VBox root = new VBox(10);
        root.setPadding(new Insets(15));
        root.getChildren().addAll(usernameInput, btn, textArea, hyperlink);

        primaryStage.setScene(new Scene(root, 800, 350));
        primaryStage.show();
        root.requestFocus();
    }
}