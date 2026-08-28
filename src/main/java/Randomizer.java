import java.util.List;

public class Randomizer {

    public Randomizer() {}

    public static Movie selectMovie(List<Movie> movies) {
        int randomNum = (int) (Math.random() * movies.size());
        return movies.get(randomNum);
    }

}
