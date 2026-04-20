package service;

import dto.CastResponse;
import dto.MovieDetailResponse;
import dto.MovieResponse;
import model.Genre;

import java.util.List;

public interface MovieService {
    MovieResponse getMovieDataByTitle(Integer page, String title);

    MovieDetailResponse getMovieDetailsByID(String movieId);

    MovieResponse getPopularMovies(Integer page);

    List<Genre> getGenres();

    MovieResponse getMoviesByGenre(Integer page, String genreId);

    CastResponse getMovieCaster(String movieId);


}
