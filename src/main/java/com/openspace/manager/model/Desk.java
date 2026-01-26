package com.openspace.manager.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "desks")
public class Desk {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String code;

    @Column(nullable = false)
    private Boolean isActive;

    @Column(nullable = false)
    private Double posX;

    @Column(nullable = false)
    private Double posY;

    private Integer width;

    private Integer height;

    private String type;     // e.g., "DESK", "WALL", "TABLE", "EQUIPMENT"

    private String shape;    // e.g., "RECTANGLE", "CIRCLE"

    private Integer rotation; // Rotation in degrees

    @Version
    private Long version;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "floor_id")
    private Floor floor;
}
