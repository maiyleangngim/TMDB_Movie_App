package dto;

import lombok.Getter;
import lombok.Setter;
import model.Company;
import model.Country;
import model.Genre;

import java.util.List;
@Getter
@Setter
public class MovieDetailResponse {
    private String id;
    private String budget;
    private List<Genre> genres;
    private List<String> origin_country;
    private Double vote_average;
    private String title;
    private String overview;
    private List<Company> production_companies;
    private List<Country> production_countries;
    private String release_date;
    private String original_language;
//    private List<CastResponse> castResponses;



}
