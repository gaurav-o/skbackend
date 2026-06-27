package com.splitkaro.controller;


import com.splitkaro.DTO.Response.UserResponse;
import com.splitkaro.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/profile")
    public ResponseEntity<UserResponse> getProfile(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(userService.getProfile(userDetails.getUsername()));
    }

    @GetMapping("/search")
    public ResponseEntity<UserResponse> searchByPhone(@RequestParam String phone) {
        UserResponse response = userService.searchByPhone(phone);
        if (response == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(response);
    }

    @GetMapping("/check")
    public ResponseEntity<?> isRegistered(@RequestParam String phone) {
        UserResponse user = userService.searchByPhone(phone);
        if (user == null) {
            return ResponseEntity.ok(java.util.Map.of("exists", false));
        }
        return ResponseEntity.ok(java.util.Map.of("exists", true, "userId", user.getId()));
    }
    @PatchMapping("/profile")
    public ResponseEntity<UserResponse> updateProfile(
            @RequestBody java.util.Map<String, String> body,
            @AuthenticationPrincipal UserDetails userDetails) {
        String newName = body.get("name");
        return ResponseEntity.ok(userService.updateName(userDetails.getUsername(), newName));
    }
}