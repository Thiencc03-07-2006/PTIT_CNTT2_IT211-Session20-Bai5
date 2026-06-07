package com.session20_bai5.dto;

import lombok.Data;
import java.util.List;

@Data
public class CheckoutRequest {
    private List<CheckoutItemRequest> items;
}
