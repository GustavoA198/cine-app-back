package com.cineapp.movie;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class MovieService {

    private static final Set<String> ALLOWED_SORT_FIELDS =
            Set.of("id", "title", "genre", "releaseDate", "rating", "duration");
    private static final String DEFAULT_SORT_FIELD = "title";

    private final MovieRepository movieRepository;

    public List<Movie> getAllMovies(String sortBy, String direction) {
        String validatedSortBy = ALLOWED_SORT_FIELDS.contains(sortBy) ? sortBy : DEFAULT_SORT_FIELD;
        Sort.Direction sortDirection = Sort.Direction.fromOptionalString(direction)
                .orElse(Sort.Direction.ASC);
        Sort sort = Sort.by(sortDirection, validatedSortBy);
        return movieRepository.findAll(sort);
    }

    public Movie getMovieById(Long id) {
        return movieRepository.findById(id)
                .orElseThrow(() -> new MovieNotFoundException(id));
    }

    public Movie createMovie(Movie movie) {
        return movieRepository.save(movie);
    }

    public Movie updateMovie(Long id, Movie updated) {
        Movie existing = getMovieById(id);
        existing.setTitle(updated.getTitle());
        existing.setGenre(updated.getGenre());
        existing.setReleaseDate(updated.getReleaseDate());
        existing.setRating(updated.getRating());
        existing.setDuration(updated.getDuration());
        existing.setDescription(updated.getDescription());
        return movieRepository.save(existing);
    }

    public void deleteMovie(Long id) {
        getMovieById(id);
        movieRepository.deleteById(id);
    }
}
