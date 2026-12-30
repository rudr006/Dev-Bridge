package com.example.backend.Controller;

import org.springframework.web.bind.annotation.RestController;

import com.example.backend.Entity.User;
import com.example.backend.Service.UserService;

import lombok.AllArgsConstructor;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController 
@AllArgsConstructor 
public class UserController {

    private final UserService userService;

    @PostMapping("/save")
    public User saveUser(@RequestBody User user) {
        return userService.saveUser(user);
    }

    @GetMapping("/me")
    public User findByEmail(@RequestBody User user) {
        return userService.findByEmail(user.getEmail())
                .orElseThrow(() ->
                    new RuntimeException("User not found")
                );
    }

    @GetMapping("/hello")
    public String hello() {
        return "Hello";
    }

}
