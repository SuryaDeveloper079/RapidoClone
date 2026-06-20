// package com.svsgo.book.service;

// import com.svsgo.book.entity.OtpRecord;
// import com.svsgo.book.repository.OtpRepository;
// import com.twilio.Twilio;
// import com.twilio.rest.verify.v2.service.Verification;
// import com.twilio.rest.verify.v2.service.VerificationCheck;
// import jakarta.annotation.PostConstruct;
// import lombok.RequiredArgsConstructor;
// import lombok.extern.slf4j.Slf4j;
// import org.springframework.beans.factory.annotation.Value;
// import org.springframework.stereotype.Service;

// import java.time.LocalDateTime;
// import java.util.Optional;
// import java.util.Random;

// @Service
// @RequiredArgsConstructor
// @Slf4j
// public class OtpService {

//     @Value("${twilio.account.sid}")
//     private String accountSid;

//     @Value("${twilio.auth.token}")
//     private String authToken;

//     @Value("${twilio.verify.sid}")
//     private String verifySid;

//     private final OtpRepository otpRepository;

//     @PostConstruct
//     public void init() {
//         Twilio.init(accountSid, authToken);
//         log.info("Twilio initialized successfully");
//     }

//     /**
//      * Send OTP via Twilio Verify Service
//      */
//     public void sendOtp(String mobile) {
//         String formattedMobile = "+91" + mobile;
//         try {
//             // Mark all previous OTPs as used
//             otpRepository.markAllUsedByMobile(mobile);

//             // Send via Twilio Verify
//             Verification verification = Verification.creator(verifySid, formattedMobile, "sms").create();
//             log.info("OTP sent to {} — status: {}", formattedMobile, verification.getStatus());

//         } catch (Exception e) {
//             log.error("Twilio send failed for {}: {}", formattedMobile, e.getMessage());
//             // Fallback: save OTP locally for dev/testing
//             sendOtpLocally(mobile);
//         }
//     }

//     /**
//      * Verify OTP via Twilio Verify Service
//      */
//     public boolean verifyOtp(String mobile, String code) {
//         String formattedMobile = "+91" + mobile;
//         try {
//             VerificationCheck check = VerificationCheck.creator(verifySid)
//                     .setTo(formattedMobile)
//                     .setCode(code)
//                     .create();
//             log.info("OTP verify for {} — status: {}", formattedMobile, check.getStatus());
//             return "approved".equalsIgnoreCase(check.getStatus());

//         } catch (Exception e) {
//             log.error("Twilio verify failed for {}: {}", formattedMobile, e.getMessage());
//             // Fallback: check local OTP
//             return verifyOtpLocally(mobile, code);
//         }
//     }

//     // ─── Fallback for development/testing ──────────────────────────────────────

//     private void sendOtpLocally(String mobile) {
//         String otp = String.format("%06d", new Random().nextInt(1000000));
//         OtpRecord record = new OtpRecord();
//         record.setMobile(mobile);
//         record.setOtpCode(otp);
//         record.setExpiresAt(LocalDateTime.now().plusMinutes(5));
//         otpRepository.save(record);
//         log.warn("DEV MODE — OTP for {}: {}", mobile, otp);
//     }

//     private boolean verifyOtpLocally(String mobile, String code) {
//         Optional<OtpRecord> opt = otpRepository
//                 .findTopByMobileAndUsedFalseOrderByCreatedAtDesc(mobile);

//         if (opt.isEmpty())
//             return false;
//         OtpRecord record = opt.get();

//         if (record.getExpiresAt().isBefore(LocalDateTime.now())) {
//             log.warn("OTP expired for {}", mobile);
//             return false;
//         }

//         if (!record.getOtpCode().equals(code)) {
//             log.warn("Wrong OTP for {}", mobile);
//             return false;
//         }

//         record.setUsed(true);
//         otpRepository.save(record);
//         return true;
//     }
// }

package com.svsgo.book.service;

import com.svsgo.book.entity.OtpRecord;
import com.svsgo.book.repository.OtpRepository;
import com.twilio.Twilio;
import com.twilio.rest.verify.v2.service.Verification;
import com.twilio.rest.verify.v2.service.VerificationCheck;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

@Service
@RequiredArgsConstructor
@Slf4j
public class OtpService {

    @Value("${twilio.account.sid}")
    private String accountSid;

    @Value("${twilio.auth.token}")
    private String authToken;

    @Value("${twilio.verify.sid}")
    private String verifySid;

    private final OtpRepository otpRepository;

    @PostConstruct
    public void init() {
        Twilio.init(accountSid, authToken);
        log.info("Twilio initialized successfully");
    }

    /**
     * Send OTP via Twilio Verify Service
     */
    public void sendOtp(String mobile) {
        String formattedMobile = "+91" + mobile;
        try {
            // Mark all previous OTPs as used
            otpRepository.markAllUsedByMobile(mobile);

            // Send via Twilio Verify
            Verification verification = Verification.creator(verifySid, formattedMobile, "sms").create();
            log.info("OTP sent to {} — status: {}", formattedMobile, verification.getStatus());

        } catch (Exception e) {
            log.error("Twilio send failed for {}: {}", formattedMobile, e.getMessage());
            // Fallback: save OTP locally for dev/testing
            sendOtpLocally(mobile);
        }
    }

    /**
     * Verify OTP via Twilio Verify Service
     */
    public boolean verifyOtp(String mobile, String code) {
        String formattedMobile = "+91" + mobile;
        try {
            VerificationCheck check = VerificationCheck.creator(verifySid)
                    .setTo(formattedMobile)
                    .setCode(code)
                    .create();
            log.info("OTP verify for {} — status: {}", formattedMobile, check.getStatus());
            return "approved".equalsIgnoreCase(check.getStatus());

        } catch (Exception e) {
            log.error("Twilio verify failed for {}: {}", formattedMobile, e.getMessage());
            // Fallback: check local OTP
            return verifyOtpLocally(mobile, code);
        }
    }

    // ─── Fallback for development/testing ──────────────────────────────────────

    private void sendOtpLocally(String mobile) {
        String otp = String.format("%06d", new Random().nextInt(1000000));
        OtpRecord record = new OtpRecord();
        record.setMobile(mobile);
        record.setOtpCode(otp);
        record.setExpiresAt(LocalDateTime.now().plusMinutes(5));
        otpRepository.save(record);
        log.warn("DEV MODE — OTP for {}: {}", mobile, otp);
    }

    private boolean verifyOtpLocally(String mobile, String code) {
        Optional<OtpRecord> opt = otpRepository
                .findTopByMobileAndUsedFalseOrderByCreatedAtDesc(mobile);

        if (opt.isEmpty())
            return false;
        OtpRecord record = opt.get();

        if (record.getExpiresAt().isBefore(LocalDateTime.now())) {
            log.warn("OTP expired for {}", mobile);
            return false;
        }

        if (!record.getOtpCode().equals(code)) {
            log.warn("Wrong OTP for {}", mobile);
            return false;
        }

        record.setUsed(true);
        otpRepository.save(record);
        return true;
    }
}