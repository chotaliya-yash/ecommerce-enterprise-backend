package com.example.ecommerce.Controller;

import com.example.ecommerce.Service.EmployeeService;
import com.example.ecommerce.dto.EmployeeRequestDTO;
import com.example.ecommerce.dto.EmployeeResponeDTO;
import com.example.ecommerce.dto.UserDTO;
import com.example.ecommerce.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employee")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    @PostMapping("/")
    public ResponseEntity<User> employeeAdd(@RequestBody EmployeeRequestDTO employeeRequestDTO){
        try
        {
            User saveUser = employeeService.createEmployee(employeeRequestDTO);
            return ResponseEntity.ok(saveUser);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @GetMapping("/")
    public ResponseEntity<List<EmployeeResponeDTO>> fetchEmployee(){
        try{
            List<EmployeeResponeDTO> userList = employeeService.employeesDetails();
            return ResponseEntity.ok(userList);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<User> editingEmployee(
            @PathVariable Long id ,
            @RequestBody EmployeeRequestDTO employeeRequestDTO){
        try{
            User user = employeeService.editingEmployee(id , employeeRequestDTO);
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
