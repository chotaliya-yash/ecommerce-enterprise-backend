package com.example.ecommerce.Controller;

import com.example.ecommerce.Repo.UserRepository;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class testApi {

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/p")
    public List<User> getUser(){
        return userRepository.findAll();
    }
}
