package com.example.mediaportal.service;

import com.example.mediaportal.dto.PageResponse;
import com.example.mediaportal.dto.VideoRequest;
import com.example.mediaportal.dto.VideoResponse;
import com.example.mediaportal.entity.Video;
import com.example.mediaportal.exception.NotFoundException;
import com.example.mediaportal.mapper.VideoMapper;
import com.example.mediaportal.repository.VideoRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class VideoService {

    private final VideoRepository videoRepository;
    private final VideoMapper videoMapper;
    private final CommentService commentService;

    public VideoService(VideoRepository videoRepository, VideoMapper videoMapper,
                        CommentService commentService) {
        this.videoRepository = videoRepository;
        this.videoMapper = videoMapper;
        this.commentService = commentService;
    }

    @Transactional
    public VideoResponse create(VideoRequest request) {
        Video video = videoRepository.save(videoMapper.toEntity(request));
        return videoMapper.toResponse(video);
    }

    public PageResponse<VideoResponse> getAll(int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("id"));
        return PageResponse.from(videoRepository.findAll(pageRequest).map(videoMapper::toResponse));
    }

    public VideoResponse getById(Long id) {
        return videoMapper.toResponse(findVideo(id));
    }

    @Transactional
    public VideoResponse update(Long id, VideoRequest request) {
        Video video = findVideo(id);
        video.update(request.title(), request.url(), request.durationSeconds());
        // сохраняем сразу, чтобы в ответ попала новая дата изменения
        videoRepository.flush();
        return videoMapper.toResponse(video);
    }

    @Transactional
    public void delete(Long id) {
        videoRepository.delete(findVideo(id));
        // сначала удаляем из PostgreSQL: если не получится, комментарии останутся на месте
        videoRepository.flush();
        commentService.deleteByContentId(id);
    }

    private Video findVideo(Long id) {
        return videoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Видео с id=" + id + " не найдено"));
    }
}