package dto;

import lombok.Getter;
import lombok.Setter;
import model.Cast;

import java.util.List;
@Getter
@Setter
public class CastResponse {
    private String id;
    private List<Cast> cast;
}
