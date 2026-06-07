package com.session20_bai5.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.net.URI;

@FeignClient(name = "qrGeneratorClient", url = "http://placeholder-url-for-feign")
public interface QrGeneratorClient {

    @PostMapping
    QrResponse generateQr(URI baseUri, @RequestParam("order_id") Long orderId, @RequestParam("fan_email") String fanEmail);
}
