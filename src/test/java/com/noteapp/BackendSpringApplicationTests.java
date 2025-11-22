package com.noteapp;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

@SpringBootTest
class BackendSpringApplicationTests {

    @Test
    void contextLoads() {
        String rand = UUID.randomUUID().toString();
        System.out.println(rand);
        String rand1= String.valueOf(Math.random());
        System.out.println(rand1);
    }


}
