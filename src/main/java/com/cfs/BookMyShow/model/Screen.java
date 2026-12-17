package com.cfs.BookMyShow.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.List;

@Entity
@Table(name = "screens")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Screen {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String name;
    private Integer totalseats;
    @ManyToOne
    @JoinColumn(name = "theater_id",nullable = false)
    private Theater theater;
    @OneToMany(mappedBy = "screen",cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Show> shows;
    @OneToMany(mappedBy = "screen",cascade = CascadeType.ALL)
    @JsonIgnore
    private  List<Seat> seats;
}
