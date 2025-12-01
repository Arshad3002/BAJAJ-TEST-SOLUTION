package com.example.bajaj_test;

import com.example.bajaj_test.service.BfhService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class StartupRunner implements CommandLineRunner {

    private final BfhService service;

    public StartupRunner(BfhService service) {
        this.service = service;
    }

    @Override
    public void run(String... args) {
        service.executeFlow();
    }
}
