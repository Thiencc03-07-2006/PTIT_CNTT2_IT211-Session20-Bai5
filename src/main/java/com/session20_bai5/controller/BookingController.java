package com.session20_bai5.controller;

import com.session20_bai5.dto.CheckoutRequest;
import com.session20_bai5.model.BookingOrder;
import com.session20_bai5.service.BookingService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/concert/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping("/checkout")
    public ResponseEntity<?> checkout(@RequestBody CheckoutRequest request) {
        try {
            String email = SecurityContextHolder.getContext().getAuthentication().getName();
            BookingOrder order = bookingService.checkout(request, email);
            return ResponseEntity.ok(order);
        } catch (Exception e) {
            e.printStackTrace();
            String msg = e.getMessage() != null ? e.getMessage() : "Lỗi hệ thống không xác định";
            return ResponseEntity.badRequest().body(Map.of("error", msg));
        }
    }
}
