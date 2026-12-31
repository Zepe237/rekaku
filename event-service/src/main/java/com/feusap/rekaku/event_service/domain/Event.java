package com.feusap.rekaku.event_service.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SQLRestriction;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "event")
@Getter
@Setter
@NoArgsConstructor
@SQLRestriction("deleted_at IS NULL")
public class Event {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable = false)
    private String reference;
    @Column(nullable = false)
    @Size(max = 150)
    private String title;
    @Column(columnDefinition = "TEXT")
    private String description;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EventCategory category;
    @Column(nullable = false)
    private String venueName;
    @Column(nullable = false)
    private String city;
    @Column(nullable = false)
    private Instant startAt;
    @Column(nullable = false)
    private int durationMinutes;
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private EventStatus status;
    @Column(nullable = false)
    private Instant createdAt;
    @Column(nullable = false)
    private Instant endAt;
    @Column
    private Instant deletedAt;
    @Setter(AccessLevel.NONE)
    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Seat> seats = new ArrayList<>();

    public void addSeat(Seat seat) {
        seat.attachTo(this);
        seats.add(seat);
    }
}
