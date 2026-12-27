package com.codingduel.backend.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {
    @GetMapping("/hello")
    public String hello(@RequestParam(defaultValue = "world") String name) {
        System.out.println("KYA KRRE HO BRO ITNI RAAT KO ?");
        return "Hello, " + name + "!";
    }
}
