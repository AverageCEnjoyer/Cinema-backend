package com.cinema.staff;

import com.cinema.cinema.Cinema;
import com.cinema.user.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "staff_assignments")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StaffAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "staff_id")
    private User staff;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cinema_id")
    private Cinema cinema;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StaffTask task;

    @Column(name = "shift_start", nullable = false)
    private OffsetDateTime shiftStart;

    @Column(name = "shift_end", nullable = false)
    private OffsetDateTime shiftEnd;
}
