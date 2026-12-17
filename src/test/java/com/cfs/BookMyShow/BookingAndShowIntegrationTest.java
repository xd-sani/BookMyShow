package com.cfs.BookMyShow;

import com.cfs.BookMyShow.DTO.*;
import com.cfs.BookMyShow.exception.ResourseNotFound;
import com.cfs.BookMyShow.exception.SeatUnavailableException;
import com.cfs.BookMyShow.model.*;
import com.cfs.BookMyShow.repositry.*;
import com.cfs.BookMyShow.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class BookingAndShowIntegrationTest {

    @Autowired private BookingService bookingService;
    @Autowired private ShowService showService;
    @Autowired private MovieService movieService;
    @Autowired private TheaterService theaterService;
    @Autowired private UserService userService;

    @Autowired private ScreenRepo screenRepo;
    @Autowired private ShowSeatRepositry showSeatRepositry;
    @Autowired private Bookingrepo bookingrepo;
    @Autowired private ShowRepositry showRepositry;
    @Autowired private MovieRepo movieRepo;
    @Autowired private TheaterRepositry theaterRepositry;
    @Autowired private UserRepo userRepo;

    private Long userId;
    private Long show1Id;
    private Long show2Id;
    private List<Long> show1SeatIds;
    private List<Long> show2SeatIds;

    @BeforeEach
    void setUp() {
        showSeatRepositry.deleteAll();
        bookingrepo.deleteAll();
        showRepositry.deleteAll();
        screenRepo.deleteAll();
        theaterRepositry.deleteAll();
        movieRepo.deleteAll();
        userRepo.deleteAll();

        UserDto user = userService.createUser(new UserDto(null, "Alice", "9999999999", "alice@example.com", "secret123"));
        userId = user.getId();

        MovieDto movie = movieService.createMovie(new MovieDto(null, "Inception", "Sci-Fi", "English", 148, "2010-07-16", "url"));
        TheaterDto theaterDto = theaterService.createTheater(new TheaterDto(null, "PVR", "Main St", 1, "Mumbai"));
        Theater theater = theaterRepositry.findById(theaterDto.getId()).orElseThrow();

        Screen screen = new Screen();
        screen.setName("Screen 1");
        screen.setTotalseats(2);
        screen.setTheater(theater);

        Seat seat1 = new Seat(null, "A1", "VIP", 300.0, screen);
        Seat seat2 = new Seat(null, "A2", "REGULAR", 200.0, screen);
        screen.setSeats(List.of(seat1, seat2));
        Screen savedScreen = screenRepo.save(screen);

        ShowDto show1 = new ShowDto();
        show1.setStartTime(LocalDateTime.now().plusDays(1).withHour(18).withMinute(0));
        show1.setEndTime(LocalDateTime.now().plusDays(1).withHour(21).withMinute(0));
        show1.setMovie(movie);
        show1.setScreen(new ScreenDto(savedScreen.getId(), savedScreen.getName(), savedScreen.getTotalseats(), null));
        ShowDto createdShow1 = showService.createShow(show1);
        show1Id = createdShow1.getId();
        show1SeatIds = createdShow1.getAvilableSeats().stream().map(ShowSeatsDto::getId).toList();

        ShowDto show2 = new ShowDto();
        show2.setStartTime(LocalDateTime.now().plusDays(2).withHour(18).withMinute(0));
        show2.setEndTime(LocalDateTime.now().plusDays(2).withHour(21).withMinute(0));
        show2.setMovie(movie);
        show2.setScreen(new ScreenDto(savedScreen.getId(), savedScreen.getName(), savedScreen.getTotalseats(), null));
        ShowDto createdShow2 = showService.createShow(show2);
        show2Id = createdShow2.getId();
        show2SeatIds = createdShow2.getAvilableSeats().stream().map(ShowSeatsDto::getId).toList();
    }

    @Test
    void createShowGeneratesShowSeatsAndPreventsOverlap() {
        assertEquals(2, show1SeatIds.size());

        ShowDto overlapping = new ShowDto();
        ShowDto existing = showService.getShowById(show1Id);
        overlapping.setStartTime(existing.getStartTime().plusHours(1));
        overlapping.setEndTime(existing.getEndTime().plusHours(1));
        overlapping.setMovie(existing.getMovie());
        overlapping.setScreen(existing.getScreen());

        assertThrows(IllegalStateException.class, () -> showService.createShow(overlapping));
    }

    @Test
    void createBookingSuccessAndCalculatesTotal() {
        BookingReqDto req = new BookingReqDto(userId, show1Id, show1SeatIds, "CARD");
        BookingDto booking = bookingService.createbooking(req);

        assertNotNull(booking.getId());
        assertNotNull(booking.getBookingNumber());
        assertEquals("CONFIRMED", booking.getStatus());
        assertEquals(500.0, booking.getTotalamount());
        assertNotNull(booking.getPayment());
        assertEquals("SUCCESS", booking.getPayment().getStatus());
        assertEquals(2, booking.getSeats().size());
        assertEquals("Inception", booking.getShow().getMovie().getTitle());
    }

    @Test
    void createBookingFailsForNonexistentSeat() {
        BookingReqDto req = new BookingReqDto(userId, show1Id, List.of(99999L), "UPI");
        assertThrows(ResourseNotFound.class, () -> bookingService.createbooking(req));
    }

    @Test
    void createBookingFailsForSeatBelongingToAnotherShow() {
        BookingReqDto req = new BookingReqDto(userId, show1Id, List.of(show2SeatIds.get(0)), "UPI");
        assertThrows(ResourseNotFound.class, () -> bookingService.createbooking(req));
    }

    @Test
    void createBookingFailsForAlreadyBookedSeat() {
        BookingReqDto req = new BookingReqDto(userId, show1Id, List.of(show1SeatIds.get(0)), "CARD");
        bookingService.createbooking(req);

        assertThrows(SeatUnavailableException.class, () -> bookingService.createbooking(req));
    }

    @Test
    void cancelBookingReleasesSeatsAndPreventsRepeatedCancellation() {
        BookingReqDto req = new BookingReqDto(userId, show1Id, List.of(show1SeatIds.get(0)), "CARD");
        BookingDto booking = bookingService.createbooking(req);

        BookingDto cancelled = bookingService.cancelBooking(booking.getId());
        assertEquals("CANCELLED", cancelled.getStatus());
        assertEquals("REFUNDED", cancelled.getPayment().getStatus());
        assertEquals("AVAILABLE", cancelled.getSeats().get(0).getStatus());

        assertThrows(IllegalStateException.class, () -> bookingService.cancelBooking(booking.getId()));

        // Seat can be booked again after cancellation
        BookingDto rebooked = bookingService.createbooking(req);
        assertEquals("CONFIRMED", rebooked.getStatus());
    }

    @Test
    void concurrentBookingAllowsOnlyOneSuccess() throws InterruptedException {
        Long targetSeatId = show1SeatIds.get(0);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failureCount = new AtomicInteger(0);

        Callable<Void> task = () -> {
            ready.countDown();
            start.await(5, TimeUnit.SECONDS);
            try {
                bookingService.createbooking(new BookingReqDto(userId, show1Id, List.of(targetSeatId), "UPI"));
                successCount.incrementAndGet();
            } catch (Exception ex) {
                failureCount.incrementAndGet();
            }
            return null;
        };

        Future<Void> f1 = executor.submit(task);
        Future<Void> f2 = executor.submit(task);
        assertTrue(ready.await(5, TimeUnit.SECONDS));
        start.countDown();

        try {
            f1.get(10, TimeUnit.SECONDS);
            f2.get(10, TimeUnit.SECONDS);
        } catch (ExecutionException | TimeoutException e) {
            fail("Unexpected execution error: " + e.getMessage());
        } finally {
            executor.shutdown();
        }

        assertEquals(1, successCount.get(), "Exactly one concurrent booking should succeed");
        assertEquals(1, failureCount.get(), "Exactly one concurrent booking should fail");
    }
}
