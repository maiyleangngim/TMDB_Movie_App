package utils;


import dto.CastResponse;
import dto.MovieDetailResponse;
import dto.MovieResponse;
import model.Company;
import model.Country;
import model.Genre;
import model.Movie;
import org.nocrala.tools.texttablefmt.BorderStyle;
import org.nocrala.tools.texttablefmt.CellStyle;
import org.nocrala.tools.texttablefmt.ShownBorders;
import org.nocrala.tools.texttablefmt.Table;

import java.util.ArrayList;
import java.util.List;

public class TableRenderer {

    private static final CellStyle CENTER = new CellStyle(CellStyle.HorizontalAlign.CENTER);
    private static final CellStyle LEFT = new CellStyle(CellStyle.HorizontalAlign.LEFT);

    // ============== Movie List Table ============

    public static void displayMovieByTitle(MovieResponse movieResponse) {
        if (movieResponse.getResults() == null || movieResponse.getResults().isEmpty()) {
            System.out.println("No movies found.");
            return;
        }

        Table table = new Table(7, BorderStyle.CLASSIC, ShownBorders.ALL);
        String[] headers = {"ID", "Title", "Released Date", "Poster", "Rating", "Votes", "Trailer"};

        for (String header : headers) {
            table.addCell(header, CENTER);
        }

        for (Movie movie : movieResponse.getResults()) {
            addCell(table, movie.getId());
            addCell(table, movie.getTitle());
            addCell(table, movie.getRelease_date());
            addCell(table, buildAnsiLink(
                    "https://image.tmdb.org/t/p/w500" + movie.getPoster_path(),
                    movie.getPoster_path() != null
            ));
            addCell(table, movie.getVote_average() != 0
                    ? String.format("%.1f", movie.getVote_average())
                    : "N/A");
            addCell(table, movie.getVote_count());
            addCell(table, buildTrailerLink(movie));
        }

        System.out.println(table.render());
    }

    // ========== Movie Detail Table =========

    public static void displayMovieDetails(MovieDetailResponse movie, CastResponse castRes) {
        System.out.println();

        // =========== Movie Detail ================
        Table table = new Table(2, BorderStyle.CLASSIC, ShownBorders.ALL);
        table.addCell("Movie Details", CENTER, 2);

        addRow(table, "ID", String.valueOf(movie.getId()));
        addRow(table, "Title", movie.getTitle());
        addRow(table, "Budget", formatBudget(Long.parseLong(movie.getBudget())));
        addRow(table, "Release Date", movie.getRelease_date());
        addRow(table, "Trailer", movie.getRelease_date());
        addRow(table, "Rating", movie.getVote_average() != 0
                ? String.format("%.1f / 10", movie.getVote_average())
                : "N/A");
        addRow(table, "Overview", truncate(movie.getOverview(), 120));
        addRow(table, "Genres", extractGenres(movie));
        addRow(table, "Origin Country", String.valueOf(movie.getOrigin_country()));
        addRow(table, "Prod. Companies", extractCompanies(movie));
        addRow(table, "Prod. Countries", extractCountries(movie));


        System.out.println(table.render());

        // ====== Cast Table ========
        Table castTable = new Table(3, BorderStyle.CLASSIC, ShownBorders.ALL);
        castTable.addCell("Cast", CENTER, 3);
        castTable.addCell("Name", CENTER);
        castTable.addCell("Gender", CENTER);
        castTable.addCell("Character", CENTER);

        if (castRes != null && castRes.getCast() != null) {
            castRes.getCast().forEach(cast -> {
                castTable.addCell(cast.getName() != null ? cast.getName() : "N/A", LEFT);
                castTable.addCell(convertGender(Integer.parseInt(cast.getGender())), CENTER);
                castTable.addCell(cast.getCharacter() != null ? cast.getCharacter() : "N/A", LEFT);
            });
        } else {
            castTable.addCell("No cast data available.", CENTER, 3);
        }

        System.out.println(castTable.render());
    }

    // ====== Helpers ======

    private static void addCell(Table table, Object value) {
        table.addCell(value != null ? String.valueOf(value) : "N/A", CENTER);
    }

    private static void addRow(Table table, String label, String value) {
        table.addCell(label, CENTER);
        table.addCell(value != null && !value.isBlank() ? value : "N/A", LEFT);
    }


    private static String buildAnsiLink(String url, boolean hasData) {
        if (!hasData) return "N/A";
        return url;
    }

    private static String buildTrailerLink(Movie movie) {
        if (movie.getTrailer() != null && movie.getTrailer().getKey() != null) {
            String url = "https://www.youtube.com/watch?v=" + movie.getTrailer().getKey();
            return buildAnsiLink(url, true);
        }
        return "N/A";
    }

    private static String extractGenres(MovieDetailResponse movie) {
        if (movie.getGenres() == null || movie.getGenres().isEmpty()) return "N/A";
        List<String> names = new ArrayList<>();
        for (Genre g : movie.getGenres()) names.add(g.getName());
        return String.join(", ", names);
    }

    private static String extractCompanies(MovieDetailResponse movie) {
        if (movie.getProduction_companies() == null || movie.getProduction_companies().isEmpty()) return "N/A";
        List<String> names = new ArrayList<>();
        for (Company c : movie.getProduction_companies()) names.add(c.getName());
        return String.join(", ", names);
    }

    private static String extractCountries(MovieDetailResponse movie) {
        if (movie.getProduction_countries() == null || movie.getProduction_countries().isEmpty()) return "N/A";
        List<String> names = new ArrayList<>();
        for (Country c : movie.getProduction_countries()) names.add(c.getName());
        return String.join(", ", names);
    }


    private static String convertGender(int gender) {
        return switch (gender) {
            case 1 -> "Female";
            case 2 -> "Male";
            default -> "Unknown";
        };
    }

    private static String formatBudget(long budget) {
        if (budget <= 0) return "N/A";
        return String.format("$%,d", budget);
    }

    private static String truncate(String text, int maxLength) {
        if (text == null || text.isBlank()) return "N/A";
        return text.length() <= maxLength ? text : text.substring(0, maxLength) + "...";
    }
}