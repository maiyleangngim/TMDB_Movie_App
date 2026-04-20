package view;

import dto.MovieResponse;
import model.Genre;
import org.nocrala.tools.texttablefmt.BorderStyle;
import org.nocrala.tools.texttablefmt.CellStyle;
import org.nocrala.tools.texttablefmt.ShownBorders;
import org.nocrala.tools.texttablefmt.Table;
import service.MovieService;
import service.MovieServiceImpl;
import utils.TableRenderer;

import java.util.List;
import java.util.Scanner;

public class UserView {

    private static final Scanner scanner = new Scanner(System.in);
    private static final MovieService movieService = new MovieServiceImpl();

    public static void start() {
        while (true) {
            mainMenu();
            String opt = scanner.nextLine().toLowerCase();

            switch (opt) {
                case "1" -> {
                    System.out.print("Enter Movie Title : ");
                    String title = scanner.nextLine();
                    searchByTitle(title);
                }
                case "2" -> getPopularMovieLoop();
                case "3" -> searchByGenres();
                case "4" -> {
                    System.out.println("============ End ===========");
                    System.exit(0);
                }

                default -> System.out.println("Invalid Option!! please choose again ...");

            }
        }
    }

    private static void mainMenu() {
        Table table = new Table(2, BorderStyle.CLASSIC, ShownBorders.ALL);
        CellStyle center = new CellStyle(CellStyle.HorizontalAlign.CENTER);

        System.out.println("========================= Main Dashboard ========================");
        table.addCell("Menu List", center, 2);
        table.addCell(" 1 ", center);
        table.addCell("Search Movies By Title", center);
        table.addCell(" 2 ", center);
        table.addCell("List Popular Movies", center);
        table.addCell(" 3 ", center);
        table.addCell("Search By Genre", center);
        table.addCell(" 4 ", center);
        table.addCell("Exit", center);

        System.out.println(table.render());
        System.out.print("Enter an option [1 - 4] : ");
    }

    // ================= SEARCH BY TITLE =================
    private static void searchByTitle(String title) {
        int page = 1;

        while (true) {
            System.out.println("Searching for [ " + title + " ]...");
            System.out.println("Loading...");
            MovieResponse res = movieService.getMovieDataByTitle(page, title);
            System.out.println("Done!\n");

            if (res == null || res.getResults() == null) {
                System.out.println("No results found!");
                return;
            }

            TableRenderer.displayMovieByTitle(res);

            System.out.println("Page " + res.getPage() + " of " + res.getTotal_pages());

            while (true) {
                showPaginationMenu();
                System.out.println("Please choose an option: ");
                String opt = scanner.nextLine().toLowerCase();

                if (opt.equals("b")) return;

                int newPage = handlePagination(opt, page, res);
                if (newPage != page || opt.equals("md")) {
                    page = newPage;
                    break;
                }
            }
        }
    }

    // ================= POPULAR MOVIES =================
    private static void getPopularMovieLoop() {
        int page = 1;

        while (true) {
            try {
                System.out.println("Getting popular movies...");
                MovieResponse res = movieService.getPopularMovies(page);
                System.out.println("Done!");
                System.out.println("Result: \n");

                if (res == null || res.getResults() == null) {
                    System.out.println("No data!");
                    return;
                }

                TableRenderer.displayMovieByTitle(res);

                System.out.println("Page " + res.getPage() + " of " + res.getTotal_pages());
                showPaginationMenu();

                while (true) {
                    System.out.println("Please choose an option: ");
                    String opt = scanner.nextLine().toLowerCase();
                    if (opt.equals("b")) return;
                    int newPage = handlePagination(opt, page, res);
                    if (newPage != page || opt.equals("md")) {
                        page = newPage;
                        break;
                    }
                }
            } catch (Exception e) {
                System.out.println("Failed to fetch movies!");
                System.out.println(e.getMessage());
                break;
            }
        }
    }

    // ================= SEARCH BY GENRE =================
    private static void searchByGenres() {
        System.out.println("Getting genres...");

        List<Genre> genres = movieService.getGenres();
        System.out.println("Done!\n");

        if (genres == null || genres.isEmpty()) {
            System.out.println("No genres found!");
            return;
        }

        System.out.println("========== Genres ===========");
        for (int i = 0; i < genres.size(); i++) {
            System.out.println((i + 1) + ". " + genres.get(i).getName());
        }
        System.out.println("=============================");

        int choice;
        while (true) {
            System.out.print("Choose Genre by the number: ");
            try {
                choice = Integer.parseInt(scanner.nextLine());
                if (choice < 1 || choice > genres.size()) {
                    System.out.println("Invalid choice!");
                    continue;
                }
                break;
            } catch (Exception e) {
                System.out.println("Enter valid number!");
            }
        }

        String genreId = String.valueOf(genres.get(choice - 1).getId());
        int page = 1;

        while (true) {
            System.out.println("Getting movie...");
            MovieResponse res = movieService.getMoviesByGenre(page, genreId);
            System.out.println("Done.");
            if (res == null || res.getResults() == null) {
                System.out.println("No movies found!");
                return;
            }

            TableRenderer.displayMovieByTitle(res);

            System.out.println("Page " + res.getPage() + " of " + res.getTotal_pages());
            showPaginationMenu();

            System.out.println("Please choose an option:");
            String opt = scanner.nextLine().toLowerCase();

            if (opt.equals("b")) return;

            page = handlePagination(opt, page, res);
        }
    }

    // ================= PAGINATION HANDLER =================
    private static int handlePagination(String opt, int page, MovieResponse res) {
        switch (opt) {
            case "n":
                if (page == res.getTotal_pages()) {
                    System.out.println("Already in the last page.");
                    System.out.println("===========================");
                    return res.getTotal_pages();
                } else return Math.min(page + 1, res.getTotal_pages());

            case "p":
                if (page == 1) {
                    System.out.println("Already in the first page.");
                    System.out.println("===========================");
                    return page;
                } else return Math.max(page - 1, 1);

            case "g":
                System.out.print("Enter page: ");
                try {
                    int p = Integer.parseInt(scanner.nextLine());
                    return Math.max(1, Math.min(p, res.getTotal_pages()));
                } catch (Exception e) {
                    System.out.println("Invalid number");
                    return page;
                }

            case "md":
                showMovieDetail();
                return page;

            case "e":
                System.out.println("=========== End =================");
                System.exit(0);

            default:
                System.out.println("Invalid option. Try again...");
                System.out.println("============================");
                return page;
        }
    }

    // ================= MOVIE DETAIL =================
    private static void showMovieDetail() {
        try {
            System.out.print("Enter Movie ID: ");
            String id = scanner.nextLine();

            System.out.println("Fetching details...");
            var detail = movieService.getMovieDetailsByID(id);
            var cast = movieService.getMovieCaster(id);

            if (detail == null) {
                System.out.println("Movie not found!");
                return;
            }

            TableRenderer.displayMovieDetails(detail, cast);
            System.out.println("Done.");
            System.out.println("==============================");

        } catch (Exception e) {
            System.out.println("Invalid Movie ID! Try again...");
            System.out.println("==============================");
        }
    }

    // ================= MENU =================
    private static void showPaginationMenu() {
        System.out.println("""
                =========== Choices ============
                    [n] Next Page
                    [p] Previous Page
                    [g] Go to Page
                    [md] Movie Detail
                    [b] Back to Dashboard
                    [e] Exit the System
                ================================
                """);
    }
}


