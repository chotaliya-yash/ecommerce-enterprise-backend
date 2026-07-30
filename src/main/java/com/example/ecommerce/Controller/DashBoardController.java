package com.example.ecommerce.Controller;

import com.example.ecommerce.Service.OverView;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class DashBoardController {

    @Autowired
    private OverView overView;

    @GetMapping("/dashboard")
    public ResponseEntity<?> getDashBoard(){
        return ResponseEntity.ok(overView.dashBoard());
    }

}
