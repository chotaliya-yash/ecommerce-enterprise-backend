package com.example.ecommerce.Service;

import com.example.ecommerce.Repo.UserRepository;
import com.example.ecommerce.dto.EmployeeRequestDTO;
import com.example.ecommerce.dto.EmployeeResponeDTO;
import com.example.ecommerce.dto.UserDTO;
import com.example.ecommerce.model.User;
import com.example.ecommerce.model.type.Role;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class EmployeeService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Transactional
    public User createEmployee(EmployeeRequestDTO employeeRequestDTO) {
        if(employeeRequestDTO.getUsername().isEmpty() &&
                employeeRequestDTO.getPassword().isEmpty() &&
                employeeRequestDTO.getEmail().isEmpty() &&
                employeeRequestDTO.getPhone().isEmpty() &&
                employeeRequestDTO.getAddress().isEmpty() &&
                employeeRequestDTO.getRole().isEmpty() &&
                employeeRequestDTO.getPosition().isEmpty()
        ){
            throw new RuntimeException("Error: All fields must be completely filled out.");
        }

        boolean exists = userRepository.existsByEmail(employeeRequestDTO.getEmail());

        if (exists) {
            throw new RuntimeException("Employee is already Exists!");
        }

        User user = User.builder()
                .username(employeeRequestDTO.getUsername())
                .password(passwordEncoder.encode(employeeRequestDTO.getPassword()))
                .email(employeeRequestDTO.getEmail())
                .phone(employeeRequestDTO.getPhone())
                .address(employeeRequestDTO.getAddress())
                .role(Role.valueOf(employeeRequestDTO.getRole().toUpperCase().trim()))
                .position(employeeRequestDTO.getPosition())
                .build();

        User saveUser = (User) userRepository.save(user);

        return saveUser;
    }

    @Transactional
    public List<EmployeeResponeDTO> employeesDetails() {

        List<String> roles = new ArrayList<>(List.of("SUPERVISOR", "MANAGER", "CASHIER", "ACCOUNTANT"));

// Using Method Reference for cleaner, more modern readability
        Set<Role> roleEnums = roles.stream()
                .map(r -> Role.valueOf(r.toUpperCase().trim())) // 👈 Cleaner lookup mapping style
                .collect(Collectors.toSet());

        List<User> users = userRepository.findByRoleIn(roleEnums);

        List<EmployeeResponeDTO> employeeResponeDTOList = prepareEmployeeDetails(users);

        return employeeResponeDTOList;
    }

    @Transactional
    public List<EmployeeResponeDTO> prepareEmployeeDetails(List<User> userList){
        return userList.stream()
                .map(user -> EmployeeResponeDTO.builder()
                        .id(user.getId())
                        .username(user.getUsername())
                        .position(user.getPosition())
                        .address(user.getAddress())
                        .phone(user.getPhone())
                        .role(user.getRole().name())
                        .email(user.getEmail()).build()
                ).toList();
    }
}
