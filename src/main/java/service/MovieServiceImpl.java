package service;

import dto.*;
import model.Genre;
import model.Movie;
import model.Trailer;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.text.MessageFormat;
import java.time.Duration;
import java.util.List;

public class MovieServiceImpl implements MovieService {
    public static final String API_KEY;

    static {
        API_KEY = "eyJhbGciOiJIUzI1NiJ9.eyJhdWQiOiIxOTEzYzhiMjVhYmYwMmU3NGEwNDlmOTk1NzMzOGQyMCIsIm5iZiI6MTc0NzY1NjUzNS45MTY5OTk4LCJzdWIiOiI2ODJiMWY1N2U2M2ZjZTc1MzQ1YjVhNmYiLCJzY29wZXMiOlsiYXBpX3JlYWQiXSwidmVyc2lvbiI6MX0.hvSP87wX0QjsoyXFosL9iwDPjgBFvEjxK1zSK4RA_Jg";
    }

    public static final String BASE_URL = "https://api.themoviedb.org/3";
    private static final HttpClient client =
            HttpClient.newBuilder().connectTimeout(
                    Duration.ofSeconds(5)
            ).build();
    private static final ObjectMapper mapper = new ObjectMapper();

    private static <T> T getFromAPI(String url, Class<T> clazz) {
        HttpRequest request = HttpRequest.newBuilder()
                .header("Content-Type", "application/json")
                .headers("Authorization", MessageFormat.format("Bearer {0}", API_KEY),
                        "Accept", "application/json")
                .uri(URI.create(url)).GET().build();
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            return mapper.readValue(response.body(), clazz);

        } catch (IOException | InterruptedException e) {
            throw new RuntimeException("API Error: " + e.getMessage());
        }
    }


    @Override
    public MovieResponse getMovieDataByTitle(Integer page, String title) {
        String encodedTitle = URLEncoder.encode(title, StandardCharsets.UTF_8);
        String URL = String.format(
                "%s/search/movie?api_key=%s&query=%s&page=%d",
                BASE_URL, API_KEY, encodedTitle, page
        );
        MovieResponse allMovie = getFromAPI(URL, MovieResponse.class);
        attachTrailers(allMovie);
        return allMovie;

    }

    @Override
    public MovieDetailResponse getMovieDetailsByID(String movieId) {
        String encodedString = URLEncoder.encode(movieId, StandardCharsets.UTF_8);
        String URL = String.format("%s/movie/%s", BASE_URL, encodedString);
        return getFromAPI(URL, MovieDetailResponse.class);

    }

    @Override
    public MovieResponse getPopularMovies(Integer page) {
        String URL = String.format("%s/movie/popular?language=en-US&page=%d", BASE_URL, page);
        if (page > 500) {
            System.out.println("You are at the last page.");
            return null;
        }
        MovieResponse movieResponse = getFromAPI(URL, MovieResponse.class);
        attachTrailers(movieResponse);
        return movieResponse;
    }

    @Override
    public List<Genre> getGenres() {
        String URL = String.format("%s/genre/movie/list", BASE_URL);
        GenreResponse genreResponse = getFromAPI(URL, GenreResponse.class);
        return genreResponse.getGenres();
    }


    @Override
    public MovieResponse getMoviesByGenre(Integer page, String genreId) {
        String encodedString = URLEncoder.encode(genreId, StandardCharsets.UTF_8);
        String URL = String.format("%s/discover/movie?with_genres=%s&page=%d", BASE_URL, encodedString, page);
        MovieResponse movieResponse = getFromAPI(URL, MovieResponse.class);
        attachTrailers(movieResponse);
        return movieResponse;
    }

    @Override
    public CastResponse getMovieCaster(String movieId) {
        String encodedString = URLEncoder.encode(movieId, StandardCharsets.UTF_8);
        String URL = String.format("%s/movie/%s/credits", BASE_URL, encodedString);
        return getFromAPI(URL, CastResponse.class);
    }

    private void attachTrailers(MovieResponse movieResponse) {
        for (Movie movie : movieResponse.getResults()) {
            String url = String.format("%s/movie/%s/videos", BASE_URL, movie.getId());
            TrailerResponse trailerData = getFromAPI(url, TrailerResponse.class);
            if (trailerData.getResults() != null) {
                for (Trailer t : trailerData.getResults()) {
                    if ("Trailer".equals(t.getType())) {
                        movie.setTrailer(t);
                        break;
                    }
                }
            }
        }
    }
}
