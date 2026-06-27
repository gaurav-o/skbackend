package com.splitkaro.service;

import com.splitkaro.DTO.Response.UserResponse;
import com.splitkaro.entity.User;
import com.splitkaro.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public UserResponse getProfile(String phone) {
        User user = userRepository.findByPhone(phone)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return new UserResponse(user.getId(), user.getName(),
                user.getPhone(), user.getProfilePicUrl(), user.isActive());
    }

    public UserResponse searchByPhone(String phone) {
        Optional<User> user = userRepository.findByPhone(phone);
        if (user.isPresent()) {
            User u = user.get();
            return new UserResponse(u.getId(), u.getName(),
                    u.getPhone(), u.getProfilePicUrl(), u.isActive());
        }
        return null;
    }

    public boolean isRegistered(String phone) {
        return userRepository.existsByPhone(phone);
    }

    // ← NEW
    public UserResponse updateName(String phone, String newName) {
        User user = userRepository.findByPhone(phone)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setName(newName);
        userRepository.save(user);
        return new UserResponse(user.getId(), user.getName(),
                user.getPhone(), user.getProfilePicUrl(), user.isActive());
    }
}