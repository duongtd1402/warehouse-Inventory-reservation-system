package com.example.warehouse.reservation.infrastructure.config;

import com.example.warehouse.reservation.domain.factory.ReservationFactory;
import com.example.warehouse.reservation.domain.factory.ReservationFactoryImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DomainConfig {

    @Bean
    public ReservationFactory reservationFactory() {
        return new ReservationFactoryImpl();
    }
}
