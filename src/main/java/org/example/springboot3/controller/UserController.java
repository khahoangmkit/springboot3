package org.example.springboot3.controller;

import jakarta.validation.Valid;
import lombok.Getter;
import org.example.springboot3.dto.request.ApiResponse;
import org.example.springboot3.dto.request.UserCreationRequest;
import org.example.springboot3.dto.request.UserUpdateRequest;
import org.example.springboot3.dto.response.UserResponse;
import org.example.springboot3.entity.User;
import org.example.springboot3.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {
    private UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("")
    ApiResponse<UserResponse> addUser(@RequestBody @Valid UserCreationRequest request) {
        ApiResponse<UserResponse> response= new ApiResponse<>();
        response.setResult(userService.createUser(request));
        return response;
    }

    @GetMapping("")
    ApiResponse<List<UserResponse>> getAllUsers() {
        List<UserResponse> userResponses =  userService.getUsers();
        ApiResponse<List<UserResponse>> response= new ApiResponse<>();
        response.setResult(userResponses);
        return response;
    }

    @GetMapping("/{userId}")
    UserResponse getUser(@PathVariable String userId) {
        return userService.getUser(userId);
    }

    @PutMapping("/{userId}")
    User updateUser(@PathVariable String userId, @RequestBody UserUpdateRequest request) {
        return userService.updateUser(userId, request);
    }

    @DeleteMapping("/{userId}")
    public String deleteUser(@PathVariable String userId) {
        userService.deletedUserById(userId);
        return "User deleted";
    }

    @GetMapping("/myInfo")
    ApiResponse<UserResponse> getMyInfo() {
        UserResponse result = userService.getMyInfo();
        ApiResponse<UserResponse> response= new ApiResponse<>();
        response.setResult(result);
        return response;
    }
}
