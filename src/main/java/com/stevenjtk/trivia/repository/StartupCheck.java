package com.stevenjtk.trivia.repository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class StartupCheck implements CommandLineRunner {

    private final UserRepository userRepository;

    public StartupCheck(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void run(String... args) {

    }

    public void findById() {
        userRepository.findById(0);
        System.out.println(userRepository.count());
    }


}
