package dto;

import lombok.Getter;
import lombok.Setter;
import model.Genre;

import java.util.List;
@Getter
@Setter
public class GenreResponse {
    private List<Genre> genres;
}
