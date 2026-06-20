// package com.svsgo.book.controller;

// import com.svsgo.book.entity.User;
// import com.svsgo.book.service.JwtService;
// import com.svsgo.book.service.AuthService;
// import lombok.RequiredArgsConstructor;
// import org.springframework.http.ResponseEntity;
// import org.springframework.security.core.annotation.AuthenticationPrincipal;
// import org.springframework.web.bind.annotation.*;

// import java.util.Map;

// @RestController
// @RequestMapping("/api/auth")
// @RequiredArgsConstructor
// public class AuthController {

//     private final AuthService authService;
//     private final JwtService jwtService;

//     // POST /api/auth/send-otp
//     @PostMapping("/send-otp")
//     public ResponseEntity<?> sendOtp(@RequestBody Map<String, String> body) {
//         String mobile = body.get("mobile");
//         String role = body.get("role");
//         if (mobile == null || mobile.length() != 10)
//             return ResponseEntity.badRequest().body(Map.of("error", "Invalid mobile number"));
//         if (role == null || (!role.equals("CUSTOMER") && !role.equals("DRIVER")))
//             return ResponseEntity.badRequest().body(Map.of("error", "Invalid role"));

//         authService.sendOtp(mobile, role);
//         return ResponseEntity.ok(Map.of("message", "OTP sent successfully", "mobile", mobile));
//     }

//     // POST /api/auth/verify-otp
//     @PostMapping("/verify-otp")
//     public ResponseEntity<?> verifyOtp(@RequestBody Map<String, String> body) {
//         String mobile = body.get("mobile");
//         String otp = body.get("otp");
//         try {
//             Map<String, Object> result = authService.verifyOtp(mobile, otp);
//             return ResponseEntity.ok(result);
//         } catch (Exception e) {
//             return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
//         }
//     }

//     // POST /api/auth/register
//     @PostMapping("/register")
//     public ResponseEntity<?> register(@RequestBody Map<String, String> body,
//             @AuthenticationPrincipal User user) {
//         String fullName = body.get("fullName");
//         if (fullName == null || fullName.trim().length() < 2)
//             return ResponseEntity.badRequest().body(Map.of("error", "Invalid name"));
//         Map<String, Object> result = authService.register(user.getMobile(), fullName.trim());
//         return ResponseEntity.ok(result);
//     }

//     // GET /api/auth/profile
//     @GetMapping("/profile")
//     public ResponseEntity<?> getProfile(@AuthenticationPrincipal User user) {
//         return ResponseEntity.ok(authService.getProfile(user.getMobile()));
//     }

//     // POST /api/auth/location
//     @PostMapping("/location")
//     public ResponseEntity<?> updateLocation(@RequestBody Map<String, Object> body,
//             @AuthenticationPrincipal User user) {
//         Double lat = Double.valueOf(body.get("latitude").toString());
//         Double lng = Double.valueOf(body.get("longitude").toString());
//         authService.updateLocation(user.getMobile(), lat, lng);
//         return ResponseEntity.ok(Map.of("message", "Location updated"));
//     }

//     // GET /api/health
//     @GetMapping("/health")
//     public ResponseEntity<?> health() {
//         return ResponseEntity.ok(Map.of("status", "SVS GO Backend is running 🚀"));
//     }
// }

package com.svsgo.book.controller;

import com.svsgo.book.entity.User;
import com.svsgo.book.service.AuthService;
import com.svsgo.book.service.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;

    // POST /api/auth/send-otp
    @PostMapping("/send-otp")
    public ResponseEntity<?> sendOtp(@RequestBody Map<String, String> body) {
        String mobile = body.get("mobile");
        String role = body.get("role");

        if (mobile == null || mobile.length() != 10)
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid mobile number"));
        if (role == null || (!role.equals("CUSTOMER") && !role.equals("DRIVER")))
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid role"));

        authService.sendOtp(mobile, role);
        return ResponseEntity.ok(Map.of("message", "OTP sent successfully", "mobile", mobile));
    }

    // POST /api/auth/verify-otp
    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@RequestBody Map<String, String> body) {
        String mobile = body.get("mobile");
        String otp = body.get("otp");
        try {
            Map<String, Object> result = authService.verifyOtp(mobile, otp);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // POST /api/auth/register
    // Called AFTER OTP verify for new users — sets fullName
    // JWT token from verifyOtp is sent in Authorization header
    @PostMapping("/register")
    public ResponseEntity<?> register(
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal User user) {

        if (user == null)
            return ResponseEntity.status(401).body(Map.of("error", "Not authenticated. Please verify OTP first."));

        String fullName = body.get("fullName");
        String role = body.get("role"); // optional, re-confirm from frontend

        if (fullName == null || fullName.trim().length() < 2)
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid name"));

        try {
            Map<String, Object> result = authService.register(user.getMobile(), fullName.trim(), role);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // GET /api/auth/profile
    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(@AuthenticationPrincipal User user) {
        if (user == null)
            return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
        return ResponseEntity.ok(authService.getProfile(user.getMobile()));
    }

    // POST /api/auth/location
    @PostMapping("/location")
    public ResponseEntity<?> updateLocation(
            @RequestBody Map<String, Object> body,
            @AuthenticationPrincipal User user) {
        if (user == null)
            return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
        Double lat = Double.valueOf(body.get("latitude").toString());
        Double lng = Double.valueOf(body.get("longitude").toString());
        authService.updateLocation(user.getMobile(), lat, lng);
        return ResponseEntity.ok(Map.of("message", "Location updated"));
    }

    // GET /api/auth/health
    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(Map.of("status", "SVS GO Backend is running 🚀"));
    }
}