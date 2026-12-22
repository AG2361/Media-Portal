package com.example.mediaportal.service;

import com.example.mediaportal.dto.PageResponse;
import com.example.mediaportal.dto.VideoRequest;
import com.example.mediaportal.dto.VideoResponse;
import com.example.mediaportal.entity.Video;
import com.example.mediaportal.exception.NotFoundException;
import com.example.mediaportal.mapper.VideoMapper;
import com.example.mediaportal.repository.VideoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VideoServiceTest {

    @Mock
    private VideoRepository videoRepository;

    @Mock
    private CommentService commentService;

    private VideoService videoService;

    @BeforeEach
    void setUp() {
        videoService = new VideoService(videoRepository, new VideoMapper(), commentService);
    }

    @Test
    void createSavesVideo() {
        when(videoRepository.save(any(Video.class))).thenAnswer(call -> call.getArgument(0));

        VideoResponse response = videoService.create(request("Видео"));

        assertThat(response.title()).isEqualTo("Видео");
        assertThat(response.url()).isEqualTo("https://example.com/new.mp4");
        assertThat(response.durationSeconds()).isEqualTo(300);
        verify(videoRepository).save(any(Video.class));
    }

    @Test
    void getAllReturnsPage() {
        PageRequest pageRequest = PageRequest.of(0, 20, Sort.by("id"));
        when(videoRepository.findAll(pageRequest))
                .thenReturn(new PageImpl<>(List.of(video()), pageRequest, 1));

        PageResponse<VideoResponse> response = videoService.getAll(0, 20);

        assertThat(response.items()).hasSize(1);
        assertThat(response.totalElements()).isEqualTo(1);
    }

    @Test
    void getByIdReturnsVideo() {
        when(videoRepository.findById(1L)).thenReturn(Optional.of(video()));

        assertThat(videoService.getById(1L).title()).isEqualTo("Старое видео");
    }

    @Test
    void getByIdThrowsWhenVideoIsMissing() {
        when(videoRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> videoService.getById(999L))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Видео с id=999 не найдено");
    }

    @Test
    void updateChangesVideo() {
        Video video = video();
        when(videoRepository.findById(1L)).thenReturn(Optional.of(video));

        VideoResponse response = videoService.update(1L, request("Новое видео"));

        assertThat(response.title()).isEqualTo("Новое видео");
        assertThat(video.getDurationSeconds()).isEqualTo(300);
        verify(videoRepository).flush();
    }

    @Test
    void updateThrowsWhenVideoIsMissing() {
        when(videoRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> videoService.update(999L, request("Видео")))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void deleteRemovesVideo() {
        Video video = video();
        when(videoRepository.findById(1L)).thenReturn(Optional.of(video));

        videoService.delete(1L);

        verify(videoRepository).delete(video);
        verify(commentService).deleteByContentId(1L);
    }

    @Test
    void deleteThrowsWhenVideoIsMissing() {
        when(videoRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> videoService.delete(999L))
                .isInstanceOf(NotFoundException.class);
        verify(videoRepository, never()).delete(any(Video.class));
    }

    private VideoRequest request(String title) {
        return new VideoRequest(title, "https://example.com/new.mp4", 300);
    }

    private Video video() {
        return new Video("Старое видео", "https://example.com/old.mp4", 120);
    }
}