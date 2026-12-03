package com.ola.tms.config;

import com.ola.tms.domain.Driver;
import com.ola.tms.domain.Taxi;
import com.ola.tms.repository.DriverRepository;
import com.ola.tms.repository.TaxiRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Bean
    public CommandLineRunner seed(DriverRepository drivers, TaxiRepository taxis) {
        return args -> {
            if (drivers.count() == 0) {
                drivers.save(new Driver("Lena",    "Meier",   "DL-100"));
                drivers.save(new Driver("Jonas",   "Schmidt", "DL-101"));
                drivers.save(new Driver("Fatima",  "Khan",    "DL-102"));
            }
            if (taxis.count() == 0) {
                taxis.save(new Taxi("HB-AB-101", "SEDAN", 4));
                taxis.save(new Taxi("HB-CD-202", "VAN",   8));
                taxis.save(new Taxi("HB-EF-303", "SEDAN", 4));
            }
            log.info("Seeded {} drivers and {} taxis.", drivers.count(), taxis.count());
        };
    }
}
