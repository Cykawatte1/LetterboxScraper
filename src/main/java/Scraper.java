import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Scraper {

    private final String username;

    public Scraper(String username) {
        this.username = username;
    }

    public List<Movie> scrapeMovies() {
        List<Movie> movies = new ArrayList<>();
        int page = 1;

        while(true) {
            String url = String.format("https://letterboxd.com/%s/watchlist/page/%d/", username, page);

            try {
                Document doc = Jsoup.connect(url)
                        .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
                        .timeout(10000)
                        .get();

                Elements watchlist = doc.select("li.griditem div.react-component[data-item-full-display-name]");

                if(watchlist.isEmpty()) {
                    break;
                }

                for(Element watchlistItem : watchlist) {
                    String title = watchlistItem.attr("data-item-slug").trim();
                    movies.add(titleToMovieConverter(title));
                    Thread.sleep(300);
                }

                page++;

                Thread.sleep(500); // To give the website some break
            } catch (IOException | InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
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

            return new Movie(title, length, director,description);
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
            return Integer.parseInt(justNumbers);
        }
        return null;
    }

    private String extractMovieDirector(Document movieDoc) {
        Element elem = movieDoc.selectFirst("span.contributorlist a.contributor.prettify");
        if (elem != null) {
            return elem.text();
        }
        return null;
    }

    private String extractMovieDescription(Document movieDoc) {
        Element elem = movieDoc.selectFirst("div.truncate p");
        if (elem != null) {
            return elem.text();
        }
        return null;
    }

}
