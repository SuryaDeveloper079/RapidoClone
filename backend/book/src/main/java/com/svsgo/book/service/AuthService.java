// package com.svsgo.book.service;

// import com.svsgo.book.entity.User;
// import com.svsgo.book.repository.UserRepository;
// import com.svsgo.book.service.JwtService;
// import lombok.RequiredArgsConstructor;
// import lombok.extern.slf4j.Slf4j;
// import org.springframework.stereotype.Service;

// import java.util.HashMap;
// import java.util.Map;

// @Service
// @RequiredArgsConstructor
// @Slf4j
// public class AuthService {

//     private final UserRepository userRepository;
//     private final OtpService otpService;
//     private final JwtService jwtService;

//     public void sendOtp(String mobile, String role) {
//         // Create user if not exists
//         if (!userRepository.existsByMobile(mobile)) {
//             User user = new User();
//             user.setMobile(mobile);
//             user.setRole(User.UserRole.valueOf(role));
//             userRepository.save(user);
//         }
//         otpService.sendOtp(mobile);
//     }

//     public Map<String, Object> verifyOtp(String mobile, String otp) {
//         boolean valid = otpService.verifyOtp(mobile, otp);
//         if (!valid)
//             throw new RuntimeException("Invalid or expired OTP");

//         User user = userRepository.findByMobile(mobile)
//                 .orElseThrow(() -> new RuntimeException("User not found"));

//         user.setVerified(true);
//         userRepository.save(user);

//         String token = jwtService.generateToken(user);
//         boolean isNewUser = user.getFullName() == null || user.getFullName().isBlank();

//         Map<String, Object> result = new HashMap<>();
//         result.put("token", token);
//         result.put("isNewUser", isNewUser);
//         result.put("role", user.getRole().name());
//         result.put("userId", user.getId());
//         if (!isNewUser)
//             result.put("fullName", user.getFullName());
//         return result;
//     }

//     public Map<String, Object> register(String mobile, String fullName) {
//         User user = userRepository.findByMobile(mobile)
//                 .orElseThrow(() -> new RuntimeException("User not found"));
//         user.setFullName(fullName);
//         userRepository.save(user);

//         String token = jwtService.generateToken(user);
//         Map<String, Object> result = new HashMap<>();
//         result.put("token", token);
//         result.put("role", user.getRole().name());
//         result.put("fullName", user.getFullName());
//         result.put("userId", user.getId());
//         return result;
//     }

//     public Map<String, Object> getProfile(String mobile) {
//         User user = userRepository.findByMobile(mobile)
//                 .orElseThrow(() -> new RuntimeException("User not found"));
//         Map<String, Object> result = new HashMap<>();
//         result.put("id", user.getId());
//         result.put("fullName", user.getFullName());
//         result.put("mobile", user.getMobile());
//         result.put("role", user.getRole().name());
//         result.put("rating", user.getRating());
//         result.put("totalRides", user.getTotalRides());
//         return result;
//     }

//     public void updateLocation(String mobile, Double lat, Double lng) {
//         User user = userRepository.findByMobile(mobile)
//                 .orElseThrow(() -> new RuntimeException("User not found"));
//         user.setLastLatitude(lat);
//         user.setLastLongitude(lng);
//         userRepository.save(user);
//     }
// }

package com.svsgo.book.service;

import com.svsgo.book.entity.User;
import com.svsgo.book.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final OtpService otpService;
    private final JwtService jwtService;

    // ── Step 1: Send OTP ──────────────────────────────────────────────────────
    public void sendOtp(String mobile, String role) {
        // Create user stub if not exists (role is required NOT NULL so set it now)
        if (!userRepository.existsByMobile(mobile)) {
            User user = new User();
            user.setMobile(mobile);
            user.setRole(User.UserRole.valueOf(role));
            userRepository.save(user);
            log.info("Created new user stub for mobile: {}", mobile);
        } else {
            // Update role in case user is switching role
            User user = userRepository.findByMobile(mobile).get();
            user.setRole(User.UserRole.valueOf(role));
            userRepository.save(user);
        }
        otpService.sendOtp(mobile);
    }

    // ── Step 2: Verify OTP ────────────────────────────────────────────────────
    public Map<String, Object> verifyOtp(String mobile, String otp) {
        boolean valid = otpService.verifyOtp(mobile, otp);
        if (!valid)
            throw new RuntimeException("Invalid or expired OTP");

        User user = userRepository.findByMobile(mobile)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setVerified(true);
        userRepository.save(user);

        // isNewUser = fullName not yet set
        boolean isNewUser = user.getFullName() == null || user.getFullName().isBlank();

        String token = jwtService.generateToken(user);

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("isNewUser", isNewUser);
        result.put("role", user.getRole().name());
        result.put("userId", user.getId());
        if (!isNewUser)
            result.put("fullName", user.getFullName());
        return result;
    }

    // ── Step 3: Register (set fullName, role confirmed) ───────────────────────
    public Map<String, Object> register(String mobile, String fullName, String role) {
        User user = userRepository.findByMobile(mobile)
                .orElseThrow(() -> new RuntimeException("User not found. Please verify OTP first."));

        user.setFullName(fullName);
        // Re-confirm role in case it changed (e.g. user picked wrong role initially)
        if (role != null && !role.isBlank()) {
            user.setRole(User.UserRole.valueOf(role));
        }
        userRepository.save(user);

        // Regenerate token with fullName now embedded
        String token = jwtService.generateToken(user);

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("role", user.getRole().name());
        result.put("fullName", user.getFullName());
        result.put("userId", user.getId());
        return result;
    }

    // ── Profile ───────────────────────────────────────────────────────────────
    public Map<String, Object> getProfile(String mobile) {
        User user = userRepository.findByMobile(mobile)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Map<String, Object> result = new HashMap<>();
        result.put("id", user.getId());
        result.put("fullName", user.getFullName());
        result.put("mobile", user.getMobile());
        result.put("role", user.getRole().name());
        result.put("rating", user.getRating());
        result.put("totalRides", user.getTotalRides());
        result.put("verified", user.isVerified());
        return result;
    }

    // ── Location ──────────────────────────────────────────────────────────────
    public void updateLocation(String mobile, Double lat, Double lng) {
        User user = userRepository.findByMobile(mobile)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setLastLatitude(lat);
        user.setLastLongitude(lng);
        userRepository.save(user);
    }
}