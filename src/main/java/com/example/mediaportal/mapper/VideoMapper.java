package com.example.mediaportal.mapper;

import com.example.mediaportal.dto.VideoRequest;
import com.example.mediaportal.dto.VideoResponse;
import com.example.mediaportal.entity.Video;
import org.springframework.stereotype.Component;

@Component
public class VideoMapper {

    public Video toEntity(VideoRequest request) {
        return new Video(request.title(), request.url(), request.durationSeconds());
    }

    public VideoResponse toResponse(Video video) {
        return new VideoResponse(
                video.getId(),
                video.getTitle(),
                video.getUrl(),
                video.getDurationSeconds(),
                video.getCreatedAt(),
                video.getUpdatedAt()
        );
    }
}