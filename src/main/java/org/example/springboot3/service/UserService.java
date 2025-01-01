package org.example.springboot3.service;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.example.springboot3.dto.request.ApiResponse;
import org.example.springboot3.dto.request.UserCreationRequest;
import org.example.springboot3.dto.request.UserUpdateRequest;
import org.example.springboot3.dto.response.UserResponse;
import org.example.springboot3.entity.User;
import org.example.springboot3.exception.AppException;
import org.example.springboot3.exception.ErrorCode;
import org.example.springboot3.mapper.UserMapper;
import org.example.springboot3.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor(onConstructor_ = {@Autowired})
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserService {
    UserRepository userRepository;
    UserMapper userMapper;

    public User createUser(UserCreationRequest userCreationRequest) {
        if (userRepository.existsByUsername(userCreationRequest.getUsername())) {
            throw new AppException(ErrorCode.USER_EXISTED);
        }
        User user = userMapper.toUser(userCreationRequest);
        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(10);
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        return userRepository.save(user);
    }

    public List<User> getUsers() {
        return userRepository.findAll();
    }

    public UserResponse getUser(String userId) {
        User user =  userRepository.findById(userId).orElseThrow(() -> new RuntimeException("USer Not Found"));
        return userMapper.toUserResponse(user);
    }

    public User updateUser(String userId, UserUpdateRequest request) {
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("USer Not Found"));
        userMapper.updateUser(user, request);

        return userRepository.save(user);
    }

    public void deletedUserById(String userId) {
        userRepository.deleteById(userId);
    }
}
