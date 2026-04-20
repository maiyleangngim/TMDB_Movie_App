package model;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class Company {
    private Integer id;
    private String name;
    private String origin_country;
}
