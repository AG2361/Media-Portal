package com.example.mediaportal.service;

import com.example.mediaportal.dto.EpisodeRequest;
import com.example.mediaportal.dto.EpisodeResponse;
import com.example.mediaportal.dto.PageResponse;
import com.example.mediaportal.dto.PodcastRequest;
import com.example.mediaportal.dto.PodcastResponse;
import com.example.mediaportal.entity.Episode;
import com.example.mediaportal.entity.Podcast;
import com.example.mediaportal.exception.InvalidDataException;
import com.example.mediaportal.exception.NotFoundException;
import com.example.mediaportal.mapper.PodcastMapper;
import com.example.mediaportal.repository.PodcastRepository;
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
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PodcastServiceTest {

    @Mock
    private PodcastRepository podcastRepository;

    @Mock
    private CommentService commentService;

    private PodcastService podcastService;

    @BeforeEach
    void setUp() {
        podcastService = new PodcastService(podcastRepository, new PodcastMapper(), commentService);
    }

    @Test
    void createSavesPodcastWithEpisodes() {
        when(podcastRepository.save(any(Podcast.class))).thenAnswer(call -> call.getArgument(0));

        PodcastResponse response = podcastService.create(request(1, 2));

        assertThat(response.title()).isEqualTo("Новый подкаст");
        assertThat(numbersOf(response)).containsExactly(1, 2);
        verify(podcastRepository).save(any(Podcast.class));
    }

    @Test
    void createRejectsRepeatedEpisodeNumbers() {
        assertThatThrownBy(() -> podcastService.create(request(1, 1)))
                .isInstanceOf(InvalidDataException.class)
                .hasMessage("Номера эпизодов не должны повторяться");
        verifyNoInteractions(podcastRepository);
    }

    @Test
    void getAllReturnsPage() {
        PageRequest pageRequest = PageRequest.of(0, 20, Sort.by("id"));
        when(podcastRepository.findAll(pageRequest))
                .thenReturn(new PageImpl<>(List.of(podcast()), pageRequest, 1));

        PageResponse<PodcastResponse> response = podcastService.getAll(0, 20);

        assertThat(response.items()).hasSize(1);
        assertThat(response.totalElements()).isEqualTo(1);
    }

    @Test
    void getByIdReturnsEpisodesSortedByNumber() {
        when(podcastRepository.findById(1L)).thenReturn(Optional.of(podcast()));

        PodcastResponse response = podcastService.getById(1L);

        assertThat(response.title()).isEqualTo("Старый подкаст");
        assertThat(numbersOf(response)).containsExactly(1, 2);
    }

    @Test
    void getByIdThrowsWhenPodcastIsMissing() {
        when(podcastRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> podcastService.getById(999L))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Подкаст с id=999 не найден");
    }

    @Test
    void updateReplacesEpisodes() {
        when(podcastRepository.findById(1L)).thenReturn(Optional.of(podcast()));

        PodcastResponse response = podcastService.update(1L, request(1, 3));

        assertThat(response.title()).isEqualTo("Новый подкаст");
        assertThat(numbersOf(response)).containsExactly(1, 3);
        assertThat(response.episodes().get(0).title()).isEqualTo("Новый эпизод 1");
        verify(podcastRepository).flush();
    }

    @Test
    void updateRejectsRepeatedEpisodeNumbers() {
        assertThatThrownBy(() -> podcastService.update(1L, request(2, 2)))
                .isInstanceOf(InvalidDataException.class);
        verifyNoInteractions(podcastRepository);
    }

    @Test
    void updateThrowsWhenPodcastIsMissing() {
        when(podcastRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> podcastService.update(999L, request(1, 2)))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void deleteRemovesPodcast() {
        Podcast podcast = podcast();
        when(podcastRepository.findById(1L)).thenReturn(Optional.of(podcast));

        podcastService.delete(1L);

        verify(podcastRepository).delete(podcast);
        verify(commentService).deleteByContentId(1L);
    }

    @Test
    void deleteThrowsWhenPodcastIsMissing() {
        when(podcastRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> podcastService.delete(999L))
                .isInstanceOf(NotFoundException.class);
        verify(podcastRepository, never()).delete(any(Podcast.class));
    }

    private List<Integer> numbersOf(PodcastResponse response) {
        return response.episodes().stream()
                .map(EpisodeResponse::number)
                .toList();
    }

    private PodcastRequest request(int firstNumber, int secondNumber) {
        return new PodcastRequest("Новый подкаст", List.of(
                episodeRequest(firstNumber),
                episodeRequest(secondNumber)));
    }

    private EpisodeRequest episodeRequest(int number) {
        return new EpisodeRequest(
                number, "Новый эпизод " + number, "https://example.com/" + number + ".mp3", 600);
    }

    private Podcast podcast() {
        return new Podcast("Старый подкаст", List.of(
                new Episode(2, "Старый эпизод 2", "https://example.com/old2.mp3", 900),
                new Episode(1, "Старый эпизод 1", "https://example.com/old1.mp3", 600)));
    }
}