package model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Movie {
    private String id;
    private String title;
    private Double popularity;
    private String poster_path;
    private String release_date;
    private Double vote_average;
    private Trailer trailer;
    private Integer vote_count;
}
