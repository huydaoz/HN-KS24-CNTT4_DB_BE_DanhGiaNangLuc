package vn.rikkei.cinemabox;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import vn.rikkei.cinemabox.booking.BookingRepository;
import vn.rikkei.cinemabox.showtime.Showtime;
import vn.rikkei.cinemabox.showtime.ShowtimeRepository;

@SpringBootTest
@AutoConfigureMockMvc
class BookingApiTest {
    @Autowired
    private MockMvc mvc;
    @Autowired
    private ShowtimeRepository showtimeRepository;
    @Autowired
    private BookingRepository bookingRepository;

    @Test
    void thanhToanTuChoiKhongThayDoiDuLieu() throws Exception {
        Showtime showtime = showtimeRepository.findById(14L).orElseThrow();
        int seatsBefore = showtime.getAvailableSeats();
        long confirmedBefore = bookingRepository.findAll().stream()
                .filter(b -> "CONFIRMED".equals(b.getStatus()))
                .count();

        mvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":2,\"showtimeId\":14,\"quantity\":5}"))
                .andExpect(status().isPaymentRequired())
                .andExpect(jsonPath("$.error").value("PAYMENT_FAILED"));

        Showtime showtimeAfter = showtimeRepository.findById(14L).orElseThrow();
        long confirmedAfter = bookingRepository.findAll().stream()
                .filter(b -> "CONFIRMED".equals(b.getStatus()))
                .count();
        org.junit.jupiter.api.Assertions.assertEquals(seatsBefore, showtimeAfter.getAvailableSeats());
        org.junit.jupiter.api.Assertions.assertEquals(confirmedBefore, confirmedAfter);
    }

    @Test
    void datVeDongThoiKhongBanVuotGhe() throws Exception {
        Showtime showtime = showtimeRepository.findById(10L).orElseThrow();
        int seatsBefore = showtime.getAvailableSeats();
        int workers = 12;
        ExecutorService pool = Executors.newFixedThreadPool(workers);
        CountDownLatch ready = new CountDownLatch(workers);
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger successful = new AtomicInteger();

        for (int i = 0; i < workers; i++) {
            pool.submit(() -> {
                ready.countDown();
                try {
                    start.await();
                    mvc.perform(post("/api/bookings")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content("{\"customerId\":2,\"showtimeId\":10,\"quantity\":1}"))
                            .andExpect(org.springframework.test.web.servlet.ResultMatcher.matchAll(
                                    result -> {
                                        int code = result.getResponse().getStatus();
                                        if (code == 201) successful.incrementAndGet();
                                        org.junit.jupiter.api.Assertions.assertTrue(code == 201 || code == 409);
                                    }));
                } catch (Exception ex) {
                    throw new RuntimeException(ex);
                }
            });
        }
        ready.await();
        start.countDown();
        pool.shutdown();
        pool.awaitTermination(10, java.util.concurrent.TimeUnit.SECONDS);

        Showtime after = showtimeRepository.findById(10L).orElseThrow();
        org.junit.jupiter.api.Assertions.assertTrue(after.getAvailableSeats() >= 0);
        org.junit.jupiter.api.Assertions.assertEquals(seatsBefore - successful.get(), after.getAvailableSeats());
    }
}
