package com.app.test.controller;

import com.app.test.entity.Users;
import com.app.test.service.UsersService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Users Management", description = "Operations related to user accounts")
@Slf4j
public class UsersController {

    private final UsersService userService;

    @Autowired
    public UsersController(UsersService userService) {
        this.userService = userService;
    }

    @Operation(summary = "Get all users", description = "Retrieves a list of all registered users.")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved list of users")
    @GetMapping
    public List<Users> getAllUsers() {
        List<Users> users = userService.getAllUsers();
        log.info("Received request to get all user: {}", users);
        return users;
    }

    @Operation(summary = "Get user by ID", description = "Retrieves a single user by their unique ID.")
    @ApiResponse(responseCode = "200", description = "Users found successfully")
    @ApiResponse(responseCode = "404", description = "Users not found")
    @GetMapping("/{id}")
    public ResponseEntity<Users> getUserById(@Parameter(description = "ID of the user to retrieve") @PathVariable Long id) {
        Optional<Users> user = userService.getUserById(id);
        return user.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Operation(summary = "Create a new user", description = "Adds a new user to the database.")
    @ApiResponse(responseCode = "201", description = "Users created successfully")
    @ApiResponse(responseCode = "400", description = "Invalid user data provided")
    @PostMapping
    public ResponseEntity<Users> createUser(@RequestBody Users user) {
        Users savedUser = userService.createUser(user);
        log.info("Received request to create user: {}", savedUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedUser);
    }

    @Operation(summary = "Update an existing user", description = "Updates the details of an existing user by ID.")
    @ApiResponse(responseCode = "200", description = "Users updated successfully")
    @ApiResponse(responseCode = "404", description = "Users not found")
    @PutMapping("/{id}")
    public ResponseEntity<Users> updateUser(@Parameter(description = "ID of the user to update") @PathVariable Long id,
                                           @RequestBody Users userDetails) {

        log.info("Received request to update user: {}", userDetails);
        Optional<Users> updatedUser = userService.updateUser(id, userDetails);
        log.info("Received request to update user, updated user: {}", updatedUser);
        return updatedUser.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Operation(summary = "Delete a user", description = "Deletes a user from the database by ID.")
    @ApiResponse(responseCode = "204", description = "Users deleted successfully (No Content)")
    @ApiResponse(responseCode = "404", description = "Users not found")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@Parameter(description = "ID of the user to delete") @PathVariable Long id) {
        boolean deleted = userService.deleteUser(id);
        log.info("Received request to delete user: {}", deleted);
        if (deleted) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
