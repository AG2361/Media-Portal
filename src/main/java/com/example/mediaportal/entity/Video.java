package com.example.mediaportal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "video")
@DiscriminatorValue("VIDEO")
public class Video extends Content {

    @Column(name = "url", nullable = false, length = 2048)
    private String url;

    @Column(name = "duration_seconds", nullable = false)
    private int durationSeconds;

    protected Video() {
    }

    public Video(String title, String url, int durationSeconds) {
        super(title);
        this.url = url;
        this.durationSeconds = durationSeconds;
    }

    public void update(String title, String url, int durationSeconds) {
        setTitle(title);
        this.url = url;
        this.durationSeconds = durationSeconds;
    }

    public String getUrl() {
        return url;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }
}