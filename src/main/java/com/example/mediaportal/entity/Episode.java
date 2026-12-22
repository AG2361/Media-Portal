package com.example.mediaportal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "episode")
public class Episode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "podcast_id", nullable = false)
    private Podcast podcast;

    @Column(name = "number", nullable = false)
    private int number;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "audio_url", nullable = false, length = 2048)
    private String audioUrl;

    @Column(name = "duration_seconds", nullable = false)
    private int durationSeconds;

    protected Episode() {
    }

    public Episode(int number, String title, String audioUrl, int durationSeconds) {
        this.number = number;
        this.title = title;
        this.audioUrl = audioUrl;
        this.durationSeconds = durationSeconds;
    }

    void setPodcast(Podcast podcast) {
        this.podcast = podcast;
    }

    public Long getId() {
        return id;
    }

    public int getNumber() {
        return number;
    }

    public String getTitle() {
        return title;
    }

    public String getAudioUrl() {
        return audioUrl;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }
}