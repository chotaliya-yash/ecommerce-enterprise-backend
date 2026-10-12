package com.example.ecommerce.Service;

import com.example.ecommerce.Repo.UserRepository;
import com.example.ecommerce.dto.EmployeeRequestDTO;
import com.example.ecommerce.dto.EmployeeResponeDTO;
import com.example.ecommerce.dto.UserDTO;
import com.example.ecommerce.model.User;
import com.example.ecommerce.model.type.Role;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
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
    @Caching(evict = {
            @CacheEvict(value = "employees", allEntries = true),
            @CacheEvict(value = "dashboard", allEntries = true)
    })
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

        User saveUser = userRepository.save(user);

        return saveUser;
    }

    @Transactional
    @Cacheable(value = "employees")
    public List<EmployeeResponeDTO> employeesDetails() {

        List<String> roles = new ArrayList<>(List.of("SUPERVISOR", "MANAGER", "PACKAGEWORKERS","DELIVERYWORKERS", "ACCOUNTANT"));

// Using Method Reference for cleaner, more modern readability
        Set<Role> roleEnums = roles.stream()
                .map(r -> Role.valueOf(r.toUpperCase().trim()))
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

    @Transactional
    @CacheEvict(value = "employees", allEntries = true)
    public User editingEmployee(Long id, EmployeeRequestDTO employeeRequestDTO) {
        if (employeeRequestDTO.getUsername().isEmpty() &&
                employeeRequestDTO.getPassword().isEmpty() &&
                employeeRequestDTO.getEmail().isEmpty() &&
                employeeRequestDTO.getPhone().isEmpty() &&
                employeeRequestDTO.getAddress().isEmpty() &&
                employeeRequestDTO.getRole().isEmpty() &&
                employeeRequestDTO.getPosition().isEmpty()
        ) {
            throw new RuntimeException("Error: All fields must be completely filled out.");
        }

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found with id: " + id));

        // Update fields if provided
        if (employeeRequestDTO.getUsername() != null && !employeeRequestDTO.getUsername().isEmpty()) {
            user.setUsername(employeeRequestDTO.getUsername());
        }

        if (employeeRequestDTO.getEmail() != null && !employeeRequestDTO.getEmail().isEmpty()) {
            // Optional: Check if the new email belongs to another user
            boolean emailExists = userRepository.existsByEmail(employeeRequestDTO.getEmail());
            if (emailExists && !user.getEmail().equalsIgnoreCase(employeeRequestDTO.getEmail())) {
                throw new RuntimeException("Email is already taken by another employee!");
            }
            user.setEmail(employeeRequestDTO.getEmail());
        }

        if (employeeRequestDTO.getPassword() != null && !employeeRequestDTO.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(employeeRequestDTO.getPassword()));
        }

        if (employeeRequestDTO.getPhone() != null && !employeeRequestDTO.getPhone().isEmpty()) {
            user.setPhone(employeeRequestDTO.getPhone());
        }

        if (employeeRequestDTO.getAddress() != null && !employeeRequestDTO.getAddress().isEmpty()) {
            user.setAddress(employeeRequestDTO.getAddress());
        }

        if (employeeRequestDTO.getRole() != null && !employeeRequestDTO.getRole().isEmpty()) {
            user.setRole(Role.valueOf(employeeRequestDTO.getRole().toUpperCase().trim()));
        }

        if (employeeRequestDTO.getPosition() != null && !employeeRequestDTO.getPosition().isEmpty()) {
            user.setPosition(employeeRequestDTO.getPosition());
        }

        return userRepository.save(user);
    }
}
