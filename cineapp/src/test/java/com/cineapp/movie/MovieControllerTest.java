package com.cineapp.movie;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MovieControllerTest {

    @Mock
    private MovieService movieService;

    @InjectMocks
    private MovieController movieController;

    private List<Movie> movies;

    @BeforeEach
    void setUp() {
        movies = List.of(
                Movie.builder().id(1L).title("Avengers").genre("Action")
                        .releaseDate(LocalDate.of(2019, 4, 26)).rating(8.4).duration(181).build(),
                Movie.builder().id(2L).title("Inception").genre("Sci-Fi")
                        .releaseDate(LocalDate.of(2010, 7, 16)).rating(8.8).duration(148).build()
        );
    }

    @Test
    void getAllMovies_defaultSort_returnsSortedByTitle() {
        when(movieService.getAllMovies("title", "asc")).thenReturn(movies);

        ResponseEntity<List<Movie>> response = movieController.getAllMovies("title", "asc");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(2);
        assertThat(response.getBody().get(0).getTitle()).isEqualTo("Avengers");
    }

    @Test
    void getAllMovies_sortByRatingDesc_returnsMovies() {
        List<Movie> sortedByRating = List.of(movies.get(1), movies.get(0));
        when(movieService.getAllMovies("rating", "desc")).thenReturn(sortedByRating);

        ResponseEntity<List<Movie>> response = movieController.getAllMovies("rating", "desc");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().get(0).getTitle()).isEqualTo("Inception");
    }

    @Test
    void getMovieById_existingId_returnsMovie() {
        when(movieService.getMovieById(1L)).thenReturn(movies.get(0));

        ResponseEntity<Movie> response = movieController.getMovieById(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getTitle()).isEqualTo("Avengers");
    }

    @Test
    void createMovie_newMovie_returnsCreated() {
        Movie movie = movies.get(0);
        when(movieService.createMovie(movie)).thenReturn(movie);

        ResponseEntity<Movie> response = movieController.createMovie(movie);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody().getTitle()).isEqualTo("Avengers");
    }

    @Test
    void updateMovie_existingId_returnsUpdatedMovie() {
        Movie updated = movies.get(0);
        when(movieService.updateMovie(1L, updated)).thenReturn(updated);

        ResponseEntity<Movie> response = movieController.updateMovie(1L, updated);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getTitle()).isEqualTo("Avengers");
    }

    @Test
    void deleteMovie_existingId_returnsNoContent() {
        ResponseEntity<Void> response = movieController.deleteMovie(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }
}
