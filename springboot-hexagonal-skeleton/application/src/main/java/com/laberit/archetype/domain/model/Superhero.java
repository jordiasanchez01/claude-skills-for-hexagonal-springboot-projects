package com.laberit.archetype.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Superhero {
    private Long id;
    private String name;
    private String company;
    private int creationYear;
}
