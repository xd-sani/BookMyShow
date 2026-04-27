package com.cfs.BookMyShow.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "bookings")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false,unique = true)
    private String bookingNumber;
    @Column(nullable = false)
    private LocalDateTime localDate;
    @ManyToOne
    @JoinColumn(name = "user_id",nullable = false)
    private User user;
    @ManyToOne
    @JoinColumn(name = "show_id",nullable = false)
    private Show show;
    @Column(nullable = false)
    private String status;
    @Column(nullable = false)
    private Double totalamount;
    @OneToMany(mappedBy = "booking",cascade = CascadeType.ALL)
    private List<ShowSeat> showSeats;
    @OneToOne
    @JoinColumn(name = "payment_id")
    private Payment payment;
    private LocalDateTime bookingTime;
}
