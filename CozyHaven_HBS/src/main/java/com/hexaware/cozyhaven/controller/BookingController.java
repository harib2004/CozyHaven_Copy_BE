package com.hexaware.cozyhaven.controller;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hexaware.cozyhaven.dto.BookingDTO;
import com.hexaware.cozyhaven.entity.Booking;
import com.hexaware.cozyhaven.service.IBookingService;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    @Autowired
    private IBookingService bookingService;

    @PostMapping("/create")
    public BookingDTO createBooking(@RequestParam int userId, @RequestParam int roomId,@RequestParam int adults, @RequestParam int children,@RequestParam int quantity,@RequestParam LocalDate checkIn,@RequestParam LocalDate checkOut) {
        Booking booking = bookingService.createBooking(userId, roomId, adults, children, quantity, checkIn, checkOut);
        BookingDTO bookingDTO = setDTO(booking); 
        return bookingDTO;
    }

    @GetMapping("/all")
    public List<BookingDTO> getAllBookings() {
    	List<BookingDTO> bookings = new ArrayList<>();
    	List<Booking> booking = bookingService.getAllBookings();
    	for(Booking b : booking) {
    		bookings.add(setDTO(b));
    	}
        return bookings;
    }

    @GetMapping("/{bookingId}")
    public BookingDTO getBookingById(@PathVariable int bookingId) {
    	Booking booking = bookingService.getBookingById(bookingId);
    	BookingDTO bookingDTO = setDTO(booking);
        return bookingDTO;
    }

    @GetMapping("/user/{userId}")
    public List<BookingDTO> getBookingsByUser(@PathVariable int userId) {
    	List<BookingDTO> bookings = new ArrayList<>();
    	List<Booking> booking = bookingService.getBookingsByUser(userId);
    	for(Booking b : booking) {
    		bookings.add(setDTO(b));
    	}
        return bookings;

    }
    
    
    public BookingDTO setDTO(Booking booking) {
        BookingDTO dto = new BookingDTO();
        dto.setBookingId(booking.getBookingId());
        dto.setAdults(booking.getAdults());
        dto.setChildren(booking.getChildren());
        dto.setQuantity(booking.getQuantity());
        dto.setCheckInDate(booking.getCheckInDate());
        dto.setCheckOutDate(booking.getCheckOutDate());
        dto.setTotalAmount(booking.getTotalAmount());
        dto.setStatus(booking.getStatus());       
        dto.setUserId(booking.getUser().getUserId());
        dto.setRoomId(booking.getRoom().getRoomId());
        
        return dto;
    }
    
}