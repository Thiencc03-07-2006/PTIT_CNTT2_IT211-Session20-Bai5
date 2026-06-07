package com.session20_bai5.service;

import com.session20_bai5.client.QrGeneratorClient;
import com.session20_bai5.client.QrResponse;
import com.session20_bai5.dto.CheckoutItemRequest;
import com.session20_bai5.dto.CheckoutRequest;
import com.session20_bai5.model.BookingItem;
import com.session20_bai5.model.BookingOrder;
import com.session20_bai5.model.FanAccount;
import com.session20_bai5.model.TicketCategory;
import com.session20_bai5.repository.BookingItemRepository;
import com.session20_bai5.repository.BookingOrderRepository;
import com.session20_bai5.repository.FanAccountRepository;
import com.session20_bai5.repository.TicketCategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BookingService {

    @org.springframework.beans.factory.annotation.Autowired(required = false)
    private org.springframework.boot.web.servlet.context.ServletWebServerApplicationContext webServerAppCtx;

    @org.springframework.beans.factory.annotation.Value("${qr.generator.url:}")
    private String qrGeneratorUrl;

    private final FanAccountRepository fanAccountRepository;
    private final TicketCategoryRepository ticketCategoryRepository;
    private final BookingOrderRepository bookingOrderRepository;
    private final BookingItemRepository bookingItemRepository;
    private final QrGeneratorClient qrGeneratorClient;

    public BookingService(FanAccountRepository fanAccountRepository,
                          TicketCategoryRepository ticketCategoryRepository,
                          BookingOrderRepository bookingOrderRepository,
                          BookingItemRepository bookingItemRepository,
                          QrGeneratorClient qrGeneratorClient) {
        this.fanAccountRepository = fanAccountRepository;
        this.ticketCategoryRepository = ticketCategoryRepository;
        this.bookingOrderRepository = bookingOrderRepository;
        this.bookingItemRepository = bookingItemRepository;
        this.qrGeneratorClient = qrGeneratorClient;
    }

    @Transactional
    public BookingOrder checkout(CheckoutRequest request, String fanEmail) {
        FanAccount fan = fanAccountRepository.findByEmail(fanEmail)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin tài khoản người dùng."));

        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new RuntimeException("Đơn hàng không có sản phẩm nào.");
        }

        // Process items and check availability, deduct quantity using Stream API
        List<BookingItem> bookingItems = request.getItems().stream()
                .map(itemReq -> {
                    TicketCategory ticketCategory = ticketCategoryRepository.findById(itemReq.getTicketCategoryId())
                            .orElseThrow(() -> new RuntimeException("Không tìm thấy hạng vé với ID: " + itemReq.getTicketCategoryId()));

                    if (ticketCategory.getRemainingQuantity() < itemReq.getQuantity()) {
                        throw new RuntimeException("Hạng vé '" + ticketCategory.getName() + "' không đủ số lượng vé còn lại.");
                    }

                    ticketCategory.setRemainingQuantity(ticketCategory.getRemainingQuantity() - itemReq.getQuantity());
                    ticketCategoryRepository.save(ticketCategory);

                    BookingItem item = new BookingItem();
                    item.setTicketCategory(ticketCategory);
                    item.setQuantity(itemReq.getQuantity());
                    item.setSubTotal(itemReq.getQuantity() * ticketCategory.getPrice());
                    return item;
                })
                .collect(java.util.stream.Collectors.toList());

        // Calculate total amount using Stream API mapToDouble()
        double totalAmount = bookingItems.stream()
                .mapToDouble(BookingItem::getSubTotal)
                .sum();

        // Create booking order
        BookingOrder order = new BookingOrder();
        order.setFanId(fan.getId());
        order.setTotalAmount(totalAmount);
        order.setStatus("PENDING_QR");

        BookingOrder savedOrder = bookingOrderRepository.save(order);

        // Map items back to the saved order using Stream API
        bookingItems.stream().forEach(item -> item.setOrder(savedOrder));
        bookingItemRepository.saveAll(bookingItems);
        savedOrder.setItems(bookingItems);

        // Feign Client Integration with Exception Fallback
        String qrCodeUrl = null;
        String status = "PENDING_QR";

        try {
            String baseUrl = qrGeneratorUrl;
            if (baseUrl == null || baseUrl.isEmpty()) {
                int port = 8080;
                try {
                    if (webServerAppCtx != null && webServerAppCtx.getWebServer() != null) {
                        port = webServerAppCtx.getWebServer().getPort();
                    }
                } catch (Exception e) {
                    // Fallback
                }
                baseUrl = "http://localhost:" + port + "/api/mock/qr";
            }
            java.net.URI uri = java.net.URI.create(baseUrl);
            QrResponse qrResponse = qrGeneratorClient.generateQr(uri, savedOrder.getId(), fan.getEmail());
            if (qrResponse != null && qrResponse.getQrCodeUrl() != null) {
                qrCodeUrl = qrResponse.getQrCodeUrl();
                status = "SUCCESS";
            }
        } catch (Exception e) {
            // Fallback when partner QR generator service fails (timeout, down, etc.)
            System.err.println("Lỗi khi kết nối dịch vụ tạo mã QR của đối tác: " + e.getMessage());
        }

        savedOrder.setQrCodeUrl(qrCodeUrl);
        savedOrder.setStatus(status);

        return bookingOrderRepository.save(savedOrder);
    }
}
