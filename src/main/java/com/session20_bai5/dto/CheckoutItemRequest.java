package com.session20_bai5.dto;

import lombok.Data;

@Data
public class CheckoutItemRequest {
    private Long ticketCategoryId;
    private int quantity;
}
