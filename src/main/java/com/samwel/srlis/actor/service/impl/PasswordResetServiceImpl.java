package com.samwel.srlis.actor.service.impl;

import com.samwel.srlis.actor.entity.PasswordResetToken;
import com.samwel.srlis.actor.entity.User;
import com.samwel.srlis.actor.repository.PasswordResetTokenRepository;
import com.samwel.srlis.actor.repository.UserRepository;
import com.samwel.srlis.actor.service.PasswordResetService;
import com.samwel.srlis.core.utils.EmailNotificationUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;



@Service
@RequiredArgsConstructor
@Slf4j
public class PasswordResetServiceImpl implements PasswordResetService {

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final Environment env;

    private EmailNotificationUtils buildMailer() {
        EmailNotificationUtils.EmailConfig config = EmailNotificationUtils.EmailConfig
                .builder(
                        env.getProperty("spring.mail.host"),
                        Integer.parseInt(env.getProperty("spring.mail.port", "587")),
                        env.getProperty("spring.mail.username"),
                        env.getProperty("spring.mail.password")
                )
                .defaultFrom(env.getProperty("spring.mail.from", "TPRB <noreply@tprb.go.tz>"))
                .useTls(true)
                .maxRetries(3)
                .build();
        return new EmailNotificationUtils(config);
    }

    // ─── Send reset link ──────────────────────────────────────────────────────
    public void sendResetLink(String email) throws Exception {
        String baseUrl = env.getProperty("app.base-url", "http://localhost:64555");
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("No account found with that email address."));

        // Generate and persist token
        String token = UUID.randomUUID().toString();
        tokenRepository.save(PasswordResetToken.builder()
                .token(token)
                .user(user)
                .expiryDate(LocalDateTime.now().plusHours(1))
                .build());

        String resetUrl = baseUrl + "/actors/users/reset-password/confirm?token=" + token;
        String fullName = user.getFirstName() + " " + user.getLastName();

        // Build HTML from template
        String html = """
            <html><body style="font-family:Inter,sans-serif;background:#f4f6f8;padding:2rem;">
            <div style="max-width:480px;margin:auto;background:#fff;border-radius:0.75rem;
                        border:1px solid #e5e7eb;padding:2rem;box-shadow:0 6px 18px rgba(0,0,0,0.08);">
                <h2 style="color:#1e293b;margin-bottom:0.5rem;">Password Reset Request</h2>
                <p style="color:#64748b;margin-bottom:1.5rem;">Hi {{name}}, we received a request to reset your password.</p>
                <a href="{{resetUrl}}"
                   style="display:inline-block;padding:0.75rem 1.5rem;background:#2563eb;
                          color:#fff;border-radius:0.5rem;text-decoration:none;font-weight:600;">
                    Reset Password
                </a>
                <p style="color:#94a3b8;font-size:0.8rem;margin-top:1.5rem;">
                    This link expires in <b>1 hour</b>. If you did not request this, ignore this email.
                </p>
                <hr style="border:none;border-top:1px solid #e5e7eb;margin:1.5rem 0;"/>
                <p style="color:#cbd5e1;font-size:0.75rem;">BCLS | TPRB Billing System</p>
            </div>
            </body></html>
            """;

        Map<String, String> vars = Map.of(
                "name",     fullName,
                "resetUrl", resetUrl
        );

        EmailNotificationUtils mailer = buildMailer();
        try {
            mailer.send(
                    EmailNotificationUtils.EmailMessage.builder(email, "Reset Your TPRB Password")
                            .plainBody(applyTemplate(
                                    "Hi {{name}}, reset your password here: {{resetUrl}} (expires in 1 hour).",
                                    vars))
                            .htmlBody(applyTemplate(html, vars))
                            .build()
            );
            log.info("Password reset email sent to {}", email);
        } finally {
            mailer.shutdown();
        }
    }

    // ─── Validate token and save new password ─────────────────────────────────
    public void resetPassword(String token, String newPassword) {
        PasswordResetToken resetToken = tokenRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid or expired reset link."));

        if (resetToken.isExpired()) {
            tokenRepository.delete(resetToken);
            throw new RuntimeException("Reset link has expired. Please request a new one.");
        }

        User user = resetToken.getUser();
        user.setPasswordHash(new BCryptPasswordEncoder().encode(newPassword));
        userRepository.save(user);
        tokenRepository.delete(resetToken);  // one-time use
        log.info("Password reset successfully for {}", user.getEmail());
    }

    // ─── Template helper ──────────────────────────────────────────────────────
    private String applyTemplate(String template, Map<String, String> vars) {
        String result = template;
        for (Map.Entry<String, String> entry : vars.entrySet()) {
            result = result.replace("{{" + entry.getKey() + "}}", entry.getValue());
        }
        return result;
    }
}
