package com.example.InterviewOne.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class OTPService {

    private final Map<String, String> otpStorage = new HashMap<>();
    private final Random random = new Random();
    private final JavaMailSender mailSender;

    public String generateOTP(String key) {
        String otp = String.valueOf(100000 + random.nextInt(900000));
        otpStorage.put(key, otp);
        return otp;
    }

    public boolean validateOTP(String key, String otp) {
        return otp.equals(otpStorage.get(key));
    }

    public void clearOTP(String key) {
        otpStorage.remove(key);
    }

    public void sendOtpMessage(String to, String subject, String otp) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(buildOtpHtml(otp), true);
            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send OTP email to: " + to, e);
        }
    }

    private String buildOtpHtml(String otp) {
        String[] digits = otp.split("");
        StringBuilder digitBoxes = new StringBuilder();
        for (String digit : digits) {
            digitBoxes.append("""
                <td style="padding:0 6px;">
                  <div style="
                    width:48px;height:58px;
                    background:linear-gradient(160deg,#1a2236,#0f1422);
                    border:1.5px solid #2c3a5c;
                    border-radius:12px;
                    font-size:28px;font-weight:700;
                    color:#ffffff;
                    text-align:center;line-height:58px;
                    font-family:'Courier New',monospace;
                    letter-spacing:0;
                    box-shadow:0 0 0 1px rgba(96,165,250,0.08), 0 6px 16px rgba(0,0,0,0.45);
                  ">%s</div>
                </td>
            """.formatted(digit));
        }

        return """
            <!DOCTYPE html>
            <html lang="en">
            <head>
              <meta charset="UTF-8"/>
              <meta name="viewport" content="width=device-width,initial-scale=1.0"/>
              <title>Verify Your Identity – interview.one</title>
            </head>
            <body style="margin:0;padding:0;font-family:'Segoe UI',Arial,sans-serif;">

              <!-- Outer wrapper -->
              <table width="100%%" cellpadding="0" cellspacing="0" style="padding:40px 0;">
                <tr><td align="center">

                  <table width="560" cellpadding="0" cellspacing="0" style="max-width:560px;width:100%%;border-radius:20px;overflow:hidden;background:#0b101d;border:1px solid #1c2740;box-shadow:0 20px 60px rgba(0,0,0,0.55), 0 0 0 1px rgba(59,130,246,0.06);">

                    <!-- ===== HEADER ===== -->
                    <tr>
                      <td style="background:#0a0f1e;padding:40px 48px 28px;text-align:center;border-bottom:1px solid #182338;">

                        <!-- Text logo: "interview" bold, ".one" thin -->
                        <p style="margin:0 0 22px;font-size:28px;line-height:1;">
                          <span style="color:#ffffff;font-weight:700;letter-spacing:0.2px;">interview</span><span style="color:#60a5fa;font-weight:300;letter-spacing:0.2px;">.one</span>
                        </p>

                        <!-- Divider line -->
                        <div style="width:48px;height:3px;background:linear-gradient(90deg,#1d4ed8,#60a5fa);border-radius:2px;margin:0 auto 20px;"></div>

                        <p style="margin:0;color:#7c8aa5;font-size:13px;letter-spacing:1.5px;text-transform:uppercase;">
                          One-Time Verification Code
                        </p>
                      </td>
                    </tr>

                    <!-- ===== BODY ===== -->
                    <tr>
                      <td style="background:#0b101d;padding:40px 48px 32px;text-align:center;">

                        <p style="margin:0 0 6px;color:#f1f5f9;font-size:19px;font-weight:600;">
                          Verify your identity
                        </p>
                        <p style="margin:0 0 30px;color:#8b97b3;font-size:14px;line-height:1.6;">
                          Enter the code below in the interview.one app to continue.<br/>
                          It expires in <span style="color:#60a5fa;font-weight:600;">10 minutes</span>.
                        </p>

                        <!-- OTP digit boxes -->
                        <div style="background:#070b15;border:1px solid #1c2740;border-radius:16px;padding:24px 16px;display:inline-block;margin-bottom:20px;">
                          <table cellpadding="0" cellspacing="0" style="margin:0 auto;">
                            <tr>%s</tr>
                          </table>
                        </div>
                        <table width="100%%" cellpadding="0" cellspacing="0" style="background:#0f1a30;border:1px solid #1e3a5f;border-radius:12px;">
                          <tr>
                            <td style="padding:16px 18px;text-align:left;">
                              <p style="margin:0;font-size:13px;color:#a8b6d1;line-height:1.6;">
                                <strong style="color:#60a5fa;">Security reminder:</strong>&nbsp;
                                interview.one will <strong style="color:#dbeafe;">never</strong> ask for this code via phone, chat, or email.
                                Do not share it with anyone.
                              </p>
                            </td>
                          </tr>
                        </table>

                      </td>
                    </tr>

                    <!-- ===== FOOTER ===== -->
                    <tr>
                      <td style="background:#070b15;padding:24px 48px;text-align:center;border-top:1px solid #1c2740;">
                        <p style="margin:0 0 6px;font-size:12px;color:#576180;">
                          If you didn't request this, you can safely ignore this email.
                        </p>
                        <p style="margin:0;font-size:11px;color:#3d4760;">
                          © 2026 <span style="color:#5e6a8a;">interview</span><span style="font-weight:300;color:#5e6a8a;">.one</span> &nbsp;·&nbsp;
                          <a href="#" style="color:#60a5fa;text-decoration:none;">Privacy Policy</a>
                          &nbsp;·&nbsp;
                          <a href="#" style="color:#60a5fa;text-decoration:none;">Terms of Service</a>
                        </p>
                      </td>
                    </tr>

                  </table>
                </td></tr>
              </table>

            </body>
            </html>
        """.formatted(digitBoxes.toString(), otp);
    }
}