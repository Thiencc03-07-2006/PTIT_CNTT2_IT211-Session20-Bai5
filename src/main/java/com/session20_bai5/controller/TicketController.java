package com.session20_bai5.controller;

import com.session20_bai5.model.TicketCategory;
import com.session20_bai5.service.TicketService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/concert/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @GetMapping("/available")
    public ResponseEntity<Map<String, List<TicketCategory>>> getAvailableTickets() {
        Map<String, List<TicketCategory>> availableTickets = ticketService.getAvailableTicketsGroupedByConcertName();
        return ResponseEntity.ok(availableTickets);
    }
}
