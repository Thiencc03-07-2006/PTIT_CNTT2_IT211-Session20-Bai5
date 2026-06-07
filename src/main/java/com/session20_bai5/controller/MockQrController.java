package com.session20_bai5.controller;

import com.session20_bai5.client.QrResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/mock/qr")
public class MockQrController {

    @PostMapping
    public ResponseEntity<QrResponse> generateQr(
            @RequestParam("order_id") Long orderId,
            @RequestParam("fan_email") String fanEmail) {
        String qrCodeUrl = "https://mock.com/qr/" + orderId + ".png";
        return ResponseEntity.ok(new QrResponse(qrCodeUrl));
    }
}
