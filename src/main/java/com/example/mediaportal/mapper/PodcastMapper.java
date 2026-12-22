package com.example.mediaportal.mapper;

import com.example.mediaportal.dto.EpisodeRequest;
import com.example.mediaportal.dto.EpisodeResponse;
import com.example.mediaportal.dto.PodcastRequest;
import com.example.mediaportal.dto.PodcastResponse;
import com.example.mediaportal.entity.Episode;
import com.example.mediaportal.entity.Podcast;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
public class PodcastMapper {

    public Podcast toEntity(PodcastRequest request) {
        return new Podcast(request.title(), toEpisodes(request.episodes()));
    }

    public List<Episode> toEpisodes(List<EpisodeRequest> requests) {
        return requests.stream()
                .map(request -> new Episode(
                        request.number(),
                        request.title(),
                        request.audioUrl(),
                        request.durationSeconds()))
                .toList();
    }

    public PodcastResponse toResponse(Podcast podcast) {
        List<EpisodeResponse> episodes = podcast.getEpisodes().stream()
                .sorted(Comparator.comparingInt(Episode::getNumber))
                .map(this::toEpisodeResponse)
                .toList();

        return new PodcastResponse(
                podcast.getId(),
                podcast.getTitle(),
                episodes,
                podcast.getCreatedAt(),
                podcast.getUpdatedAt()
        );
    }

    private EpisodeResponse toEpisodeResponse(Episode episode) {
        return new EpisodeResponse(
                episode.getId(),
                episode.getNumber(),
                episode.getTitle(),
                episode.getAudioUrl(),
                episode.getDurationSeconds()
        );
    }
}