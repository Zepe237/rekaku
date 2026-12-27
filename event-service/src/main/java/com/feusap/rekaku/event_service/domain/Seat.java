package com.feusap.rekaku.event_service.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "seat", uniqueConstraints = @UniqueConstraint(
        name = "uk_seat_position", columnNames = {"event_id", "section", "seat_row", "seat_number"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Seat {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id")
    private Event event;

    @Column(nullable = false, length = 50)
    private String section;
    @Column(name = "seat_row", nullable = false, length = 2)      // "row" est un mot réservé en SQL
    private String row;
    @Column(name = "seat_number", nullable = false)
    private int number;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    public Seat(String section, String row, int number, BigDecimal price) {
        this.section = section;
        this.row = row;
        this.number = number;
        this.price = price;
    }

    void attachTo(Event event) { this.event = event; }
}
