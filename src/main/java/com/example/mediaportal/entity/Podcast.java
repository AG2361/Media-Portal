package com.example.mediaportal.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "podcast")
@DiscriminatorValue("PODCAST")
public class Podcast extends Content {

    @OneToMany(mappedBy = "podcast", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("number")
    private List<Episode> episodes = new ArrayList<>();

    protected Podcast() {
    }

    public Podcast(String title, List<Episode> episodes) {
        super(title);
        episodes.forEach(this::addEpisode);
    }

    public void update(String title, List<Episode> newEpisodes) {
        setTitle(title);
        episodes.clear();
        newEpisodes.forEach(this::addEpisode);
    }

    private void addEpisode(Episode episode) {
        episode.setPodcast(this);
        episodes.add(episode);
    }

    public List<Episode> getEpisodes() {
        return Collections.unmodifiableList(episodes);
    }
}