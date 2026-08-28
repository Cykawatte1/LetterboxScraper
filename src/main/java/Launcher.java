import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.util.List;

public class Launcher extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Watchlist Movie fetcher");
        List<String> unnamedArgs = getParameters().getUnnamed();

        Button btn = new Button("Get Movie");
        TextArea textArea = new TextArea();
        textArea.setEditable(false);
        textArea.setWrapText(true);
        textArea.setStyle("-fx-font-size: 16px;");



        Hyperlink hyperlink = new Hyperlink("https://1shows.org");
        hyperlink.setVisible(false);


        hyperlink.setOnAction(e -> {
            getHostServices().showDocument(hyperlink.getText());
        });

        btn.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                if (!unnamedArgs.isEmpty()) {
                    String urlOrParam = unnamedArgs.get(0);

                    Scraper scraper = new Scraper(urlOrParam);
                    List<Movie> movieList = scraper.scrapeMovies();
                    Movie selectedMovie = Randomizer.selectMovie(movieList);

                    String output = "Title: " + selectedMovie.title() + "\n"
                            + "Director: " + selectedMovie.director() + "\n"
                            + "Duration :" + selectedMovie.length() + " mins\n"
                            + "Description: " + selectedMovie.description();

                    textArea.setText(output);
                    hyperlink.setVisible(true);
                } else {
                    textArea.setText("Fehler: Kein Start-Argument (args[0]) übergeben!");
                }
            }
        });

        VBox root = new VBox(10);
        root.getChildren().addAll(btn, textArea, hyperlink);

        primaryStage.setScene(new Scene(root, 800, 350));
        primaryStage.show();
    }
}
