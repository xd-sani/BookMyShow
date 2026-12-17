package com.cfs.BookMyShow;

import com.cfs.BookMyShow.DTO.MovieDto;
import com.cfs.BookMyShow.DTO.TheaterDto;
import com.cfs.BookMyShow.DTO.UserDto;
import com.cfs.BookMyShow.model.User;
import com.cfs.BookMyShow.repositry.*;
import com.cfs.BookMyShow.service.MovieService;
import com.cfs.BookMyShow.service.TheaterService;
import com.cfs.BookMyShow.service.UserService;
import jakarta.servlet.Filter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
class CrudAndSecurityIntegrationTest {

    @Autowired private WebApplicationContext context;
    @Autowired @Qualifier("springSecurityFilterChain") private Filter springSecurityFilterChain;
    @Autowired private MovieService movieService;
    @Autowired private TheaterService theaterService;
    @Autowired private UserService userService;
    @Autowired private PasswordEncoder passwordEncoder;

    @Autowired private ShowSeatRepositry showSeatRepositry;
    @Autowired private Bookingrepo bookingrepo;
    @Autowired private ShowRepositry showRepositry;
    @Autowired private ScreenRepo screenRepo;
    @Autowired private TheaterRepositry theaterRepositry;
    @Autowired private MovieRepo movieRepo;
    @Autowired private UserRepo userRepo;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(springSecurityFilterChain)
                .build();

        showSeatRepositry.deleteAll();
        bookingrepo.deleteAll();
        showRepositry.deleteAll();
        screenRepo.deleteAll();
        theaterRepositry.deleteAll();
        movieRepo.deleteAll();
        userRepo.deleteAll();
    }

    @Test
    void movieAndTheaterCrudPersistUpdates() {
        MovieDto movie = movieService.createMovie(new MovieDto(null, "Interstellar", "Space", "English", 169, "2014-11-07", "url"));
        MovieDto updatedMovie = movieService.updateMovie(movie.getId(), new MovieDto(null, "Interstellar IMAX", "Space", "English", 169, "2014-11-07", "url2"));
        assertEquals("Interstellar IMAX", movieService.getMovieById(updatedMovie.getId()).getTitle());

        TheaterDto theater = theaterService.createTheater(new TheaterDto(null, "INOX", "MG Road", 4, "Pune"));
        TheaterDto updatedTheater = theaterService.updateTheater(theater.getId(), new TheaterDto(null, "INOX Laser", "FC Road", 5, "Pune"));
        assertEquals("INOX Laser", theaterService.getTheaterById(updatedTheater.getId()).getName());
        assertEquals("FC Road", theaterService.getTheaterById(updatedTheater.getId()).getAddress());
    }

    @Test
    void userPasswordIsEncodedAndNeverReturnedInDto() {
        UserDto created = userService.createUser(new UserDto(null, "Bob", "8888888888", "bob@example.com", "plainPass123"));
        assertNull(created.getPassword(), "Password must not be returned in UserDto");

        User persisted = userRepo.findById(created.getId()).orElseThrow();
        assertNotEquals("plainPass123", persisted.getPassword());
        assertTrue(passwordEncoder.matches("plainPass123", persisted.getPassword()));

        UserDto updated = userService.updateUser(created.getId(), new UserDto(null, "Bob Updated", "7777777777", "bob@example.com", null));
        assertEquals("7777777777", userService.getUserById(updated.getId()).getPhoneNo());
    }

    @Test
    void securityProtectsAdminAndBookingEndpoints() throws Exception {
        // Public GET works without auth
        mockMvc.perform(get("/movies/all"))
                .andExpect(status().isOk());

        // Mutating endpoint requires auth
        mockMvc.perform(post("/movies/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Test\",\"language\":\"English\",\"durationMins\":120}"))
                .andExpect(status().isUnauthorized());

        String basicAuth = "Basic " + Base64.getEncoder()
                .encodeToString("admin:admin@123".getBytes(StandardCharsets.UTF_8));

        // Authenticated request with valid payload succeeds
        mockMvc.perform(post("/movies/create")
                        .header(HttpHeaders.AUTHORIZATION, basicAuth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Test\",\"language\":\"English\",\"durationMins\":120}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Test"));

        // Invalid DTO returns 400 Bad Request instead of 500
        mockMvc.perform(post("/movies/create")
                        .header(HttpHeaders.AUTHORIZATION, basicAuth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"\",\"language\":\"\",\"durationMins\":-5}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_FAILED"));
    }
}
