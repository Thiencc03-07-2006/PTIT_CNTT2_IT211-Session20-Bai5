package com.session20_bai5.service;

import com.session20_bai5.model.TicketCategory;
import com.session20_bai5.repository.TicketCategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class TicketService {

    private final TicketCategoryRepository ticketCategoryRepository;

    public TicketService(TicketCategoryRepository ticketCategoryRepository) {
        this.ticketCategoryRepository = ticketCategoryRepository;
    }

    public Map<String, List<TicketCategory>> getAvailableTicketsGroupedByConcertName() {
        List<TicketCategory> allCategories = ticketCategoryRepository.findAll();

        return allCategories.stream()
                .filter(category -> category.getRemainingQuantity() > 0)
                .collect(Collectors.groupingBy(category -> category.getConcert().getName()));
    }
}
