package com.easyguide.backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "steps")
public class Step {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "guide_id", nullable = false)
    private Guide guide;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private Integer position;

    protected Step() {
        // Required by JPA
    }

    public Step(Guide guide, String title, String description, Integer position) {
        this.guide = guide;
        this.title = title;
        this.description = description;
        this.position = position;
    }

    public Long getId() {
        return id;
    }

    public Guide getGuide() {
        return guide;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public Integer getPosition() {
        return position;
    }

    public void updateDetails(String title, String description) {
        this.title = title;
        this.description = description;
    }

    public void updatePosition(Integer position) {
        this.position = position;
    }
}