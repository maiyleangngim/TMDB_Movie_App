package dto;

import lombok.Getter;
import lombok.Setter;
import model.Trailer;

import java.util.List;
@Getter
@Setter
public class TrailerResponse {
    List<Trailer> results;
}
