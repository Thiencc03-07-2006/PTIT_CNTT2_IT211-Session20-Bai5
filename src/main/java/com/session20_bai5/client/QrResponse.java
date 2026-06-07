package com.session20_bai5.client;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class QrResponse {
    @JsonProperty("qr_code_url")
    private String qrCodeUrl;
}
