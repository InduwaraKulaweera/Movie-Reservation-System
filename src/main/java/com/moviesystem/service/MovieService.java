package com.moviesystem.service;

import com.moviesystem.model.Movie;
import com.moviesystem.repository.MovieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class MovieService {

    @Autowired
    private MovieRepository movieRepository;

    // Initialize hardcoded movies if database is empty
    @PostConstruct
    public void initializeMovies() {
        if (movieRepository.count() == 0) {
            List<Movie> movies = getHardcodedMovies();
            movieRepository.saveAll(movies);
            System.out.println("✅ Initialized " + movies.size() + " movies in the database");
        }
    }

    private List<Movie> getHardcodedMovies() {
        List<Movie> movies = new ArrayList<>();

        movies.add(new Movie(
            "Inception",
            "A thief who steals corporate secrets through dream-sharing technology is given the inverse task of planting an idea into the mind of a C.E.O.",
            "Sci-Fi",
            148,
            12.99,
            "https://image.tmdb.org/t/p/w500/9gk7adHYeDvHkCSEqAvQNLV5Uge.jpg",
            LocalDate.of(2010, 7, 16),
            "PG-13",
            "Christopher Nolan",
            "Leonardo DiCaprio, Joseph Gordon-Levitt, Ellen Page",
            "10:00 AM,1:00 PM,4:00 PM,7:00 PM,10:00 PM"
        ));

        movies.add(new Movie(
            "The Dark Knight",
            "When the menace known as the Joker wreaks havoc and chaos on the people of Gotham, Batman must accept one of the greatest psychological and physical tests.",
            "Action",
            152,
            11.99,
            "https://image.tmdb.org/t/p/w500/qJ2tW6WMUDux911r6m7haRef0WH.jpg",
            LocalDate.of(2008, 7, 18),
            "PG-13",
            "Christopher Nolan",
            "Christian Bale, Heath Ledger, Aaron Eckhart",
            "11:00 AM,2:00 PM,5:00 PM,8:00 PM"
        ));

        movies.add(new Movie(
            "Interstellar",
            "A team of explorers travel through a wormhole in space in an attempt to ensure humanity's survival.",
            "Sci-Fi",
            169,
            13.99,
            "https://image.tmdb.org/t/p/w500/gEU2QniE6E77NI6lCU6MxlNBvIx.jpg",
            LocalDate.of(2014, 11, 7),
            "PG-13",
            "Christopher Nolan",
            "Matthew McConaughey, Anne Hathaway, Jessica Chastain",
            "10:30 AM,2:00 PM,5:30 PM,9:00 PM"
        ));

        movies.add(new Movie(
            "The Shawshank Redemption",
            "Two imprisoned men bond over a number of years, finding solace and eventual redemption through acts of common decency.",
            "Drama",
            142,
            10.99,
            "https://image.tmdb.org/t/p/w500/q6y0Go1tsGEsmtFryDOJo3dEmqu.jpg",
            LocalDate.of(1994, 9, 23),
            "R",
            "Frank Darabont",
            "Tim Robbins, Morgan Freeman, Bob Gunton",
            "12:00 PM,3:00 PM,6:00 PM,9:00 PM"
        ));

        movies.add(new Movie(
            "Pulp Fiction",
            "The lives of two mob hitmen, a boxer, a gangster and his wife intertwine in four tales of violence and redemption.",
            "Crime",
            154,
            11.49,
            "https://image.tmdb.org/t/p/w500/d5iIlFn5s0ImszYzBPb8JPIfbXD.jpg",
            LocalDate.of(1994, 10, 14),
            "R",
            "Quentin Tarantino",
            "John Travolta, Uma Thurman, Samuel L. Jackson",
            "1:00 PM,4:00 PM,7:00 PM,10:00 PM"
        ));

        movies.add(new Movie(
            "Avatar",
            "A paraplegic Marine dispatched to the moon Pandora on a unique mission becomes torn between following his orders and protecting the world he feels is his home.",
            "Sci-Fi",
            162,
            14.99,
            "https://image.tmdb.org/t/p/w500/jRXYjXNq0Cs2TcJjLkki24MLp7u.jpg",
            LocalDate.of(2009, 12, 18),
            "PG-13",
            "James Cameron",
            "Sam Worthington, Zoe Saldana, Sigourney Weaver",
            "10:00 AM,1:30 PM,5:00 PM,8:30 PM"
        ));

        movies.add(new Movie(
            "The Avengers",
            "Earth's mightiest heroes must come together and learn to fight as a team if they are going to stop the mischievous Loki and his alien army.",
            "Action",
            143,
            12.49,
            "https://image.tmdb.org/t/p/w500/RYMX2wcKCBAr24UyPD7xwmjaTn.jpg",
            LocalDate.of(2012, 5, 4),
            "PG-13",
            "Joss Whedon",
            "Robert Downey Jr., Chris Evans, Scarlett Johansson",
            "11:00 AM,2:30 PM,6:00 PM,9:30 PM"
        ));

        movies.add(new Movie(
            "Joker",
            "In Gotham City, mentally troubled comedian Arthur Fleck is disregarded and mistreated by society. He then embarks on a downward spiral of crime.",
            "Drama",
            122,
            11.99,
            "https://image.tmdb.org/t/p/w500/udDclJoHjfjb8Ekgsd4FDteOkCU.jpg",
            LocalDate.of(2019, 10, 4),
            "R",
            "Todd Phillips",
            "Joaquin Phoenix, Robert De Niro, Zazie Beetz",
            "12:00 PM,3:00 PM,6:00 PM,9:00 PM"
        ));

        movies.add(new Movie(
            "Parasite",
            "Greed and class discrimination threaten the newly formed symbiotic relationship between the wealthy Park family and the destitute Kim clan.",
            "Thriller",
            132,
            10.99,
            "https://image.tmdb.org/t/p/w500/7IiTTgloJzvGI1TAYymCfbfl3vT.jpg",
            LocalDate.of(2019, 5, 30),
            "R",
            "Bong Joon Ho",
            "Song Kang-ho, Lee Sun-kyun, Cho Yeo-jeong",
            "1:00 PM,4:00 PM,7:00 PM,10:00 PM"
        ));

        movies.add(new Movie(
            "Dune",
            "A noble family becomes embroiled in a war for control over the galaxy's most valuable asset while its heir becomes troubled by visions of a dark future.",
            "Sci-Fi",
            155,
            13.49,
            "https://image.tmdb.org/t/p/w500/d5NXSklXo0qyIYkgV94XAgMIckC.jpg",
            LocalDate.of(2021, 10, 22),
            "PG-13",
            "Denis Villeneuve",
            "Timothée Chalamet, Rebecca Ferguson, Zendaya",
            "10:30 AM,2:00 PM,5:30 PM,9:00 PM"
        ));

        return movies;
    }

    public List<Movie> getAllActiveMovies() {
        return movieRepository.findByIsActiveTrue();
    }

    public Optional<Movie> getMovieById(Long id) {
        return movieRepository.findById(id);
    }

    public List<Movie> getMoviesByGenre(String genre) {
        return movieRepository.findByGenreAndIsActiveTrue(genre);
    }

    public Movie saveMovie(Movie movie) {
        return movieRepository.save(movie);
    }
}
