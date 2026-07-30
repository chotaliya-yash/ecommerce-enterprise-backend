package com.example.ecommerce.Service;

import com.example.ecommerce.Repo.UserRepository;
import com.example.ecommerce.dto.UserDTO;
import com.example.ecommerce.dto.UserDetailsForOrderDTO;
import com.example.ecommerce.model.User;
import com.example.ecommerce.model.type.Role;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Transactional
    public Long getTotalCountByRole(List<String> roles){
//   all employee     new ArrayList<>(List.of("SUPERVISOR", "MANAGER", "PACKAGEWORKERS","DELIVERYWORKERS", "ACCOUNTANT"));
//   only CUSTOMERS   new ArrayList<>(List.of("CUSTOMERS"));

        Set<Role> roleEnums = roles.stream()
                .map(r -> Role.valueOf(r.toUpperCase().trim()))
                .collect(Collectors.toSet());

        return userRepository.findByRoleIn(roleEnums).stream().count();

    }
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
