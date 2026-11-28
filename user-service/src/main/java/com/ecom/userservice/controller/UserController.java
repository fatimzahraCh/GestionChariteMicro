package com.ecom.userservice.controller;

import com.ecom.userservice.dto.CreateUserDto;
import com.ecom.userservice.dto.UserDto;
import com.ecom.userservice.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/{id}")
    public UserDto getUserById(@PathVariable Long id) {
        return userService.findById(id);
    }

    @GetMapping
    public List<UserDto> getAllUsers(@RequestParam(required = false) Integer etat) {
        return userService.findAll(etat);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserDto createUser(@Valid @RequestBody CreateUserDto dto) {
        return userService.create(dto);
    }

    @PutMapping("/{id}")
    public UserDto updateUser(@PathVariable Long id, @Valid @RequestBody CreateUserDto dto) {
        return userService.update(id, dto);
    }

    @PatchMapping("/{id}/etat")
    public UserDto updateEtat(@PathVariable Long id, @RequestParam Integer etat) {
        return userService.updateEtat(id, etat);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable Long id) {
        userService.delete(id);
    }
}