package com.moviebooking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
@SpringBootApplication
public class MovieBookingApplication {

    public static void main(String[] args) {
        SpringApplication.run(MovieBookingApplication.class, args);
        System.out.println("==============================================");
        System.out.println("  Online Movie Ticket Reservation Platform");
        System.out.println("  SE1020 - Object Oriented Programming");
        System.out.println("  Application running at: http://localhost:8080");
        System.out.println("==============================================");
    }
}
