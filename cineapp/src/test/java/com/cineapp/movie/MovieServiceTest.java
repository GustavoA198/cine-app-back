package com.cineapp.movie;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private MovieService movieService;

    private Movie sampleMovie() {
        return Movie.builder()
                .id(1L)
                .title("Inception")
                .genre("Sci-Fi")
                .releaseDate(LocalDate.of(2010, 7, 16))
                .rating(8.8)
                .duration(148)
                .build();
    }

    @Test
    void getAllMovies_ascByTitle_callsRepositoryWithCorrectSort() {
        Sort expectedSort = Sort.by(Sort.Direction.ASC, "title");
        when(movieRepository.findAll(expectedSort)).thenReturn(List.of(sampleMovie()));

        List<Movie> result = movieService.getAllMovies("title", "asc");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("Inception");
        verify(movieRepository).findAll(expectedSort);
    }

    @Test
    void getAllMovies_descByRating_callsRepositoryWithCorrectSort() {
        Sort expectedSort = Sort.by(Sort.Direction.DESC, "rating");
        when(movieRepository.findAll(expectedSort)).thenReturn(List.of(sampleMovie()));

        List<Movie> result = movieService.getAllMovies("rating", "desc");

        assertThat(result).hasSize(1);
        verify(movieRepository).findAll(expectedSort);
    }

    @Test
    void getAllMovies_invalidDirection_defaultsToAsc() {
        Sort expectedSort = Sort.by(Sort.Direction.ASC, "title");
        when(movieRepository.findAll(expectedSort)).thenReturn(List.of(sampleMovie()));

        List<Movie> result = movieService.getAllMovies("title", "invalid");

        assertThat(result).hasSize(1);
        verify(movieRepository).findAll(expectedSort);
    }

    @Test
    void getMovieById_existingId_returnsMovie() {
        when(movieRepository.findById(1L)).thenReturn(Optional.of(sampleMovie()));

        Movie result = movieService.getMovieById(1L);

        assertThat(result.getTitle()).isEqualTo("Inception");
    }

    @Test
    void getMovieById_nonExistingId_throwsNotFoundException() {
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> movieService.getMovieById(99L))
                .isInstanceOf(MovieNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void createMovie_savesAndReturnsMovie() {
        Movie movie = sampleMovie();
        when(movieRepository.save(movie)).thenReturn(movie);

        Movie result = movieService.createMovie(movie);

        assertThat(result.getTitle()).isEqualTo("Inception");
        verify(movieRepository).save(movie);
    }

    @Test
    void getAllMovies_invalidSortField_defaultsToTitle() {
        Sort expectedSort = Sort.by(Sort.Direction.ASC, "title");
        when(movieRepository.findAll(expectedSort)).thenReturn(List.of(sampleMovie()));

        List<Movie> result = movieService.getAllMovies("invalidField", "asc");

        assertThat(result).hasSize(1);
        verify(movieRepository).findAll(expectedSort);
    }

    @Test
    void deleteMovie_nonExistingId_throwsNotFoundException() {
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> movieService.deleteMovie(99L))
                .isInstanceOf(MovieNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void deleteMovie_existingId_deletesSuccessfully() {
        when(movieRepository.findById(1L)).thenReturn(Optional.of(sampleMovie()));

        movieService.deleteMovie(1L);

        verify(movieRepository).deleteById(1L);
    }
}
