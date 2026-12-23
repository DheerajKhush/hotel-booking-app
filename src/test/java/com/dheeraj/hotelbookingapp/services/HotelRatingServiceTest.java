package com.dheeraj.hotelbookingapp.services;

import com.dheeraj.hotelbookingapp.dtos.RatingReviewDto;
import com.dheeraj.hotelbookingapp.exceptions.HotelNotFoundException;
import com.dheeraj.hotelbookingapp.exceptions.UserNotFoundException;
import com.dheeraj.hotelbookingapp.models.Hotel;
import com.dheeraj.hotelbookingapp.models.RatingReview;
import com.dheeraj.hotelbookingapp.models.User;
import com.dheeraj.hotelbookingapp.repositories.HotelRepository;
import com.dheeraj.hotelbookingapp.repositories.RatingReviewRepository;
import com.dheeraj.hotelbookingapp.repositories.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HotelRatingServiceTest {

    @Mock
    private RatingReviewRepository ratingReviewRepository;
    @Mock
    private HotelRepository hotelRepository;
    @Mock
    private UserRepository userRepository;
    @InjectMocks
    private HotelRatingService service;

    private static RatingReview review(Double rating) {
        RatingReview r = new RatingReview();
        r.setRating(rating);
        return r;
    }

    private static RatingReviewDto dto(long hotelId, long userId, double rating, String text) {
        RatingReviewDto d = new RatingReviewDto();
        d.setHotel_id(hotelId);
        d.setUser_id(userId);
        d.setRating(rating);
        d.setReview(text);
        return d;
    }

    @Test
    void averageOfSeveralRatings() {
        assertEquals(4.0, HotelRatingService.calculateAverageRating(
                Arrays.asList(review(5.0), review(4.0), review(3.0))));
    }

    @Test
    void averageIsRoundedToOneDecimal() {
        assertEquals(3.7, HotelRatingService.calculateAverageRating(
                Arrays.asList(review(4.0), review(4.0), review(3.0))));
    }

    @Test
    void averageOfNothingIsZero() {
        assertEquals(0.0, HotelRatingService.calculateAverageRating(Collections.emptyList()));
    }

    @Test
    void nullRatingsAreIgnored() {
        assertEquals(4.0, HotelRatingService.calculateAverageRating(
                Arrays.asList(review(4.0), review(null))));
    }

    @Test
    void addRatingSavesReviewAndUpdatesHotelAverage() {
        Hotel hotel = new Hotel();
        when(userRepository.findById(1L)).thenReturn(Optional.of(new User()));
        when(hotelRepository.findById(2L)).thenReturn(Optional.of(hotel));
        List<RatingReview> stored = Arrays.asList(review(5.0), review(4.0));
        when(ratingReviewRepository.findAllByHotel(hotel)).thenReturn(stored);

        RatingReview saved = service.addRating(dto(2L, 1L, 4.0, "Clean rooms"));

        assertEquals("Clean rooms", saved.getReview());
        assertEquals(4.5, hotel.getOverallRating());
        verify(hotelRepository).save(hotel);
    }

    @Test
    void addRatingFailsForUnknownUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(UserNotFoundException.class, () -> service.addRating(dto(2L, 1L, 4.0, "x")));
        verify(ratingReviewRepository, never()).save(any());
    }

    @Test
    void addRatingFailsForUnknownHotel() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(new User()));
        when(hotelRepository.findById(2L)).thenReturn(Optional.empty());
        assertThrows(HotelNotFoundException.class, () -> service.addRating(dto(2L, 1L, 4.0, "x")));
        verify(ratingReviewRepository, never()).save(any());
    }
}
