package com.cfs.BookMyShow.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Entity
@Table(name = "movies")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Movie {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String title;
    private String description;
    private String language;
    private Integer durationMins;
    private String releaseDate;
    private String posterUrl;
    @OneToMany(mappedBy ="movie",cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Show> shows;
}
