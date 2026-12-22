package com.example.mediaportal.service;

import com.example.mediaportal.dto.EpisodeRequest;
import com.example.mediaportal.dto.PageResponse;
import com.example.mediaportal.dto.PodcastRequest;
import com.example.mediaportal.dto.PodcastResponse;
import com.example.mediaportal.entity.Podcast;
import com.example.mediaportal.exception.InvalidDataException;
import com.example.mediaportal.exception.NotFoundException;
import com.example.mediaportal.mapper.PodcastMapper;
import com.example.mediaportal.repository.PodcastRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class PodcastService {

    private final PodcastRepository podcastRepository;
    private final PodcastMapper podcastMapper;
    private final CommentService commentService;

    public PodcastService(PodcastRepository podcastRepository, PodcastMapper podcastMapper,
                          CommentService commentService) {
        this.podcastRepository = podcastRepository;
        this.podcastMapper = podcastMapper;
        this.commentService = commentService;
    }

    @Transactional
    public PodcastResponse create(PodcastRequest request) {
        checkEpisodeNumbersAreUnique(request.episodes());
        Podcast podcast = podcastRepository.save(podcastMapper.toEntity(request));
        return podcastMapper.toResponse(podcast);
    }

    public PageResponse<PodcastResponse> getAll(int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("id"));
        return PageResponse.from(podcastRepository.findAll(pageRequest).map(podcastMapper::toResponse));
    }

    public PodcastResponse getById(Long id) {
        return podcastMapper.toResponse(findPodcast(id));
    }

    @Transactional
    public PodcastResponse update(Long id, PodcastRequest request) {
        checkEpisodeNumbersAreUnique(request.episodes());
        Podcast podcast = findPodcast(id);
        podcast.update(request.title(), podcastMapper.toEpisodes(request.episodes()));
        // сохраняем сразу, чтобы в ответ попали id новых эпизодов
        podcastRepository.flush();
        return podcastMapper.toResponse(podcast);
    }

    @Transactional
    public void delete(Long id) {
        podcastRepository.delete(findPodcast(id));
        // сначала удаляем из PostgreSQL: если не получится, комментарии останутся на месте
        podcastRepository.flush();
        commentService.deleteByContentId(id);
    }

    private void checkEpisodeNumbersAreUnique(List<EpisodeRequest> episodes) {
        long uniqueNumbers = episodes.stream()
                .map(EpisodeRequest::number)
                .distinct()
                .count();
        if (uniqueNumbers != episodes.size()) {
            throw new InvalidDataException("Номера эпизодов не должны повторяться");
        }
    }

    private Podcast findPodcast(Long id) {
        return podcastRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Подкаст с id=" + id + " не найден"));
    }
}