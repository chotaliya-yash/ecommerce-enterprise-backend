package com.example.ecommerce.Service;

import com.example.ecommerce.Repo.UserRepository;
import com.example.ecommerce.dto.UserDTO;
import com.example.ecommerce.dto.UserDetailsForOrderDTO;
import com.example.ecommerce.model.User;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

//    @Transactional
//    public UserDTO getProfile(User loggedInUser){
//        UserDTO userDTO = new UserDTO(
//                loggedInUser.getId(),
//                loggedInUser.getUsername(),
//                loggedInUser.getEmail(),
//                loggedInUser.getPhone(),
//                loggedInUser.getAddress(),
//                loggedInUser.getRole().name()
//        );
//        return userDTO;
//    }

}
