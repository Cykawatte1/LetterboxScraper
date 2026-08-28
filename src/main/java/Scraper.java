import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

public class Scraper {

    private final String username;
    // Kontrolliert die Anzahl der gleichzeitigen Verbindungen (z.B. 10 Threads)
    private final int MAX_CONCURRENT_REQUESTS = 10;

    public Scraper(String username) {
        this.username = username;
    }

    public List<Movie> scrapeMovies() {
        List<String> movieTitles = new ArrayList<>();
        int page = 1;

        // 1. Phase: Alle Filmtitel sammeln (geht sehr schnell, da nur die Listen geparst werden)
        while (true) {
            String url = String.format("https://letterboxd.com/%s/watchlist/page/%d/", username, page);

            try {
                Document doc = Jsoup.connect(url)
                        .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
                        .timeout(10000)
                        .get();

                Elements watchlist = doc.select("li.griditem div.react-component[data-item-full-display-name]");

                if (watchlist.isEmpty()) {
                    break;
                }

                for (Element watchlistItem : watchlist) {
                    String title = watchlistItem.attr("data-item-slug").trim();
                    movieTitles.add(title);
                }

                page++;
            } catch (IOException e) {
                System.err.println("Fehler beim Laden der Watchlist Seite " + page + ": " + e.getMessage());
                break;
            }
        }

        // 2. Phase: Filmdetails parallel abrufen
        ExecutorService executor = Executors.newFixedThreadPool(MAX_CONCURRENT_REQUESTS);

        List<CompletableFuture<Movie>> futures = movieTitles.stream()
                .map(title -> CompletableFuture.supplyAsync(() -> titleToMovieConverter(title), executor))
                .collect(Collectors.toList());

        // Warten, bis alle parallelen Anfragen abgeschlossen sind und Ergebnisse sammeln
        List<Movie> movies = futures.stream()
                .map(CompletableFuture::join)
                .filter(Objects::nonNull) // null-Werte aussortieren (falls ein HTTP-Fehler auftrat)
                .collect(Collectors.toList());

        executor.shutdown(); // Wichtig: Threads beenden
        return movies;
    }

    private Movie titleToMovieConverter(String title) {
        String movieUrl = String.format("https://letterboxd.com/film/%s/", title);
        try {
            Document movieDoc = Jsoup.connect(movieUrl)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
                    .timeout(10000)
                    .get();

            Integer length = extractMovieLength(movieDoc);
            String director = extractMovieDirector(movieDoc);
            String description = extractMovieDescription(movieDoc);

            return new Movie(title, length, director, description);
        } catch (IOException e) {
            System.err.println("Couldn't load movie: " + title + " (" + e.getMessage() + ")");
            return null;
        }
    }

    private Integer extractMovieLength(Document movieDoc) {
        Element elem = movieDoc.selectFirst("p.text-link.text-footer");
        if (elem != null) {
            String fullText = elem.ownText();
            String justNumbers = fullText.replaceAll("[^0-9]", "");
            return justNumbers.isEmpty() ? null : Integer.parseInt(justNumbers);
        }
        return null;
    }

    private String extractMovieDirector(Document movieDoc) {
        Element elem = movieDoc.selectFirst("span.contributorlist a.contributor.prettify");
        return elem != null ? elem.text() : null;
    }

    private String extractMovieDescription(Document movieDoc) {
        Element elem = movieDoc.selectFirst("div.truncate p");
        return elem != null ? elem.text() : null;
    }
}