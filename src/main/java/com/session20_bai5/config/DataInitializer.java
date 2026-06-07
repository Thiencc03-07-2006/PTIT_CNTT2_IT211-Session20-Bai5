package com.session20_bai5.config;

import com.session20_bai5.model.Concert;
import com.session20_bai5.model.FanAccount;
import com.session20_bai5.model.TicketCategory;
import com.session20_bai5.repository.ConcertRepository;
import com.session20_bai5.repository.FanAccountRepository;
import com.session20_bai5.repository.TicketCategoryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final FanAccountRepository fanAccountRepository;
    private final ConcertRepository concertRepository;
    private final TicketCategoryRepository ticketCategoryRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(FanAccountRepository fanAccountRepository,
                           ConcertRepository concertRepository,
                           TicketCategoryRepository ticketCategoryRepository,
                           PasswordEncoder passwordEncoder) {
        this.fanAccountRepository = fanAccountRepository;
        this.concertRepository = concertRepository;
        this.ticketCategoryRepository = ticketCategoryRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        // 1. Initial Fan Account
        if (fanAccountRepository.count() == 0) {
            FanAccount fan = new FanAccount();
            fan.setEmail("fan1@gmail.com");
            fan.setPassword(passwordEncoder.encode("123456"));
            fan.setFullName("Nguyen Van Fan");
            fan.setRole("FAN");
            fanAccountRepository.save(fan);
            System.out.println("Khoi tao tai khoan Fan thanh cong: fan1@gmail.com / 123456");
        }

        // 2. Initial Concerts & Ticket Categories
        if (concertRepository.count() == 0) {
            Concert concert1 = new Concert();
            concert1.setName("Concert Anh Trai Say Hi");
            concert1.setShowDate(LocalDateTime.now().plusMonths(1));
            concert1.setLocation("San van dong My Dinh");
            concert1 = concertRepository.save(concert1);

            Concert concert2 = new Concert();
            concert2.setName("Concert Anh Trai Vuot Ngan Chong Gai");
            concert2.setShowDate(LocalDateTime.now().plusMonths(2));
            concert2.setLocation("San van dong Quan khu 7");
            concert2 = concertRepository.save(concert2);

            // Ticket categories for concert 1
            TicketCategory tc1_vvip = new TicketCategory(null, concert1, "VVIP", 5000000.0, 10);
            TicketCategory tc1_vip = new TicketCategory(null, concert1, "VIP", 3000000.0, 20);
            TicketCategory tc1_ga = new TicketCategory(null, concert1, "GA", 1000000.0, 50);
            TicketCategory tc1_soldout = new TicketCategory(null, concert1, "SOLD_OUT_CAT", 500000.0, 0); // remaining_quantity = 0

            ticketCategoryRepository.save(tc1_vvip);
            ticketCategoryRepository.save(tc1_vip);
            ticketCategoryRepository.save(tc1_ga);
            ticketCategoryRepository.save(tc1_soldout);

            // Ticket categories for concert 2
            TicketCategory tc2_vvip = new TicketCategory(null, concert2, "VVIP", 6000000.0, 5);
            TicketCategory tc2_vip = new TicketCategory(null, concert2, "VIP", 3500000.0, 15);
            TicketCategory tc2_ga = new TicketCategory(null, concert2, "GA", 1200000.0, 40);

            ticketCategoryRepository.save(tc2_vvip);
            ticketCategoryRepository.save(tc2_vip);
            ticketCategoryRepository.save(tc2_ga);

            System.out.println("Khoi tao du lieu Concert va TicketCategory thanh cong.");
        }
    }
}
