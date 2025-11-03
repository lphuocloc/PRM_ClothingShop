package com.example.clothingshop.domain.service;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

/**
 * Dịch vụ gửi email sử dụng JavaMail API
 * Lưu ý: Trong môi trường thực tế, thông tin đăng nhập email nên được lưu trữ an toàn
 * và không nên được hard-code trong mã nguồn
 */
public class EmailService {
    private static final String TAG = "EmailService";
    
    // Thông tin cấu hình SMTP - Thay đổi thành thông tin của bạn
    private static final String EMAIL_HOST = "smtp.gmail.com";
    private static final String EMAIL_PORT = "587";
    private static final String EMAIL_USERNAME = "phongngqu@gmail.com"; // Thay đổi thành email của bạn
    private static final String EMAIL_PASSWORD = "kwen exve afzj jqlx"; // Thay đổi thành mật khẩu ứng dụng của bạn
    
    private final Context context;
    private final ExecutorService executorService;
    private final Handler mainHandler;
    
    public EmailService(Context context) {
        this.context = context;
        this.executorService = Executors.newSingleThreadExecutor();
        this.mainHandler = new Handler(Looper.getMainLooper());
    }
    
    /**
     * Gửi email đặt lại mật khẩu đến người dùng
     * @param recipientEmail Email người nhận
     * @param callback Callback khi hoàn thành
     */
    public void sendResetPasswordEmail(String recipientEmail, EmailCallback callback) {
        Log.d(TAG, "Bắt đầu gửi email đặt lại mật khẩu đến: " + recipientEmail);
        
        executorService.execute(() -> {
            try {
                // Cấu hình thuộc tính cho session
                Properties props = new Properties();
                props.put("mail.smtp.host", EMAIL_HOST);
                props.put("mail.smtp.socketFactory.port", EMAIL_PORT);
                props.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
                props.put("mail.smtp.auth", "true");
                props.put("mail.smtp.port", EMAIL_PORT);
                props.put("mail.smtp.starttls.enable", "true");
                
                // Tạo session với xác thực
                Session session = Session.getInstance(props, new Authenticator() {
                    @Override
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(EMAIL_USERNAME, EMAIL_PASSWORD);
                    }
                });
                
                // Tạo message
                MimeMessage message = new MimeMessage(session);
                message.setFrom(new InternetAddress(EMAIL_USERNAME, "ClothingShop"));
                message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
                message.setSubject("Đặt lại mật khẩu");
                
                // Nội dung email
                String emailContent = createResetPasswordEmailContent(recipientEmail);
                message.setContent(emailContent, "text/html; charset=utf-8");
                
                // Gửi email
                Transport.send(message);
                Log.d(TAG, "Email đặt lại mật khẩu đã được gửi thành công đến: " + recipientEmail);
                
                // Trả về kết quả trên main thread
                mainHandler.post(() -> {
                    callback.onSuccess();
                });
            } catch (Exception e) {
                Log.e(TAG, "Lỗi khi gửi email đặt lại mật khẩu: " + e.getMessage(), e);
                
                // Phân tích lỗi chi tiết hơn
                String errorMessage;
                if (e instanceof MessagingException) {
                    errorMessage = "Lỗi gửi email: " + e.getMessage();
                } else if (e instanceof javax.net.ssl.SSLHandshakeException) {
                    errorMessage = "Lỗi kết nối SSL: Vui lòng kiểm tra cài đặt mạng";
                } else {
                    errorMessage = "Lỗi không xác định: " + e.getMessage();
                }
                
                final String finalErrorMessage = errorMessage;
                mainHandler.post(() -> {
                    callback.onError(finalErrorMessage);
                });
            }
        });
    }
    
    /**
     * Gửi email chứa mã OTP đến người dùng
     * @param recipientEmail Email người nhận
     * @param recipientName Tên người nhận
     * @param otpCode Mã OTP
     * @param callback Callback khi hoàn thành
     */
    public void sendOtpEmail(String recipientEmail, String recipientName, String otpCode, EmailCallback callback) {
        Log.d(TAG, "Bắt đầu gửi email OTP đến: " + recipientEmail);
        
        executorService.execute(() -> {
            try {
                Log.d(TAG, "Cấu hình thuộc tính cho session email");
                // Cấu hình thuộc tính cho session
                Properties props = new Properties();
                props.put("mail.smtp.host", EMAIL_HOST);
                props.put("mail.smtp.socketFactory.port", EMAIL_PORT);
                props.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
                props.put("mail.smtp.auth", "true");
                props.put("mail.smtp.port", EMAIL_PORT);
                props.put("mail.smtp.starttls.enable", "true");
                props.put("mail.debug", "true"); // Bật debug để xem log chi tiết
                
                Log.d(TAG, "Tạo session email với xác thực");
                // Tạo session với xác thực
                Session session = Session.getInstance(props, new Authenticator() {
                    @Override
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(EMAIL_USERNAME, EMAIL_PASSWORD);
                    }
                });
                
                Log.d(TAG, "Tạo nội dung email");
                // Tạo message
                MimeMessage message = new MimeMessage(session);
                message.setFrom(new InternetAddress(EMAIL_USERNAME, "ClothingShop"));
                message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
                message.setSubject("Mã xác thực đặt lại mật khẩu");
                
                // Nội dung email
                String emailContent = createEmailContent(recipientName, otpCode);
                message.setContent(emailContent, "text/html; charset=utf-8");
                
                Log.d(TAG, "Bắt đầu gửi email...");
                // Gửi email
                Transport.send(message);
                Log.d(TAG, "Email đã được gửi thành công đến: " + recipientEmail);
                
                // Trả về kết quả trên main thread
                mainHandler.post(() -> {
                    Log.d(TAG, "Gọi callback thành công");
                    callback.onSuccess();
                });
            } catch (Exception e) {
                Log.e(TAG, "Lỗi khi gửi email: " + e.getMessage(), e);
                
                // Phân tích lỗi chi tiết hơn
                String errorMessage;
                if (e instanceof MessagingException) {
                    errorMessage = "Lỗi gửi email: " + e.getMessage();
                    Log.e(TAG, "MessagingException: " + e.getMessage(), e);
                } else if (e instanceof javax.net.ssl.SSLHandshakeException) {
                    errorMessage = "Lỗi kết nối SSL: Vui lòng kiểm tra cài đặt mạng";
                    Log.e(TAG, "SSLHandshakeException: " + e.getMessage(), e);
                } else {
                    errorMessage = "Lỗi không xác định: " + e.getMessage();
                    Log.e(TAG, "Lỗi không xác định: " + e.getMessage(), e);
                }
                
                final String finalErrorMessage = errorMessage;
                mainHandler.post(() -> {
                    Log.d(TAG, "Gọi callback lỗi: " + finalErrorMessage);
                    callback.onError(finalErrorMessage);
                });
            }
        });
    }
    
    /**
     * Tạo nội dung email HTML cho đặt lại mật khẩu
     */
    private String createResetPasswordEmailContent(String recipientEmail) {
        return "<!DOCTYPE html>" +
                "<html>" +
                "<head>" +
                "<meta charset='UTF-8'>" +
                "<title>Đặt lại mật khẩu</title>" +
                "<style>" +
                "body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }" +
                ".container { max-width: 600px; margin: 0 auto; padding: 20px; }" +
                ".header { background-color: #4CAF50; color: white; padding: 10px; text-align: center; }" +
                ".content { padding: 20px; border: 1px solid #ddd; }" +
                ".button { display: inline-block; padding: 10px 20px; background-color: #4CAF50; " +
                "color: white; text-decoration: none; border-radius: 5px; margin: 20px 0; }" +
                ".footer { text-align: center; margin-top: 20px; font-size: 12px; color: #777; }" +
                "</style>" +
                "</head>" +
                "<body>" +
                "<div class='container'>" +
                "<div class='header'><h2>ClothingShop</h2></div>" +
                "<div class='content'>" +
                "<p>Xin chào,</p>" +
                "<p>Chúng tôi đã nhận được yêu cầu đặt lại mật khẩu cho tài khoản của bạn với email: " + recipientEmail + "</p>" +
                "<p>Vui lòng kiểm tra email của bạn để hoàn tất quá trình đặt lại mật khẩu.</p>" +
                "<p>Nếu bạn không yêu cầu đặt lại mật khẩu, vui lòng bỏ qua email này hoặc liên hệ với chúng tôi ngay.</p>" +
                "<p>Trân trọng,<br>Đội ngũ ClothingShop</p>" +
                "</div>" +
                "<div class='footer'>" +
                "<p>Đây là email tự động, vui lòng không trả lời email này.</p>" +
                "</div>" +
                "</div>" +
                "</body>" +
                "</html>";
    }
    
    /**
     * Tạo nội dung email HTML
     */
    private String createEmailContent(String recipientName, String otpCode) {
        return "<!DOCTYPE html>" +
                "<html>" +
                "<head>" +
                "<meta charset='UTF-8'>" +
                "<title>Mã xác thực đặt lại mật khẩu</title>" +
                "<style>" +
                "body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }" +
                ".container { max-width: 600px; margin: 0 auto; padding: 20px; }" +
                ".header { background-color: #4CAF50; color: white; padding: 10px; text-align: center; }" +
                ".content { padding: 20px; border: 1px solid #ddd; }" +
                ".otp-code { font-size: 24px; font-weight: bold; text-align: center; " +
                "padding: 10px; margin: 20px 0; background-color: #f5f5f5; letter-spacing: 5px; }" +
                ".footer { text-align: center; margin-top: 20px; font-size: 12px; color: #777; }" +
                "</style>" +
                "</head>" +
                "<body>" +
                "<div class='container'>" +
                "<div class='header'><h2>ClothingShop</h2></div>" +
                "<div class='content'>" +
                "<p>Xin chào " + recipientName + ",</p>" +
                "<p>Chúng tôi đã nhận được yêu cầu đặt lại mật khẩu cho tài khoản của bạn. " +
                "Vui lòng sử dụng mã xác thực dưới đây để hoàn tất quá trình:</p>" +
                "<div class='otp-code'>" + otpCode + "</div>" +
                "<p>Mã xác thực này có hiệu lực trong 5 phút.</p>" +
                "<p>Nếu bạn không yêu cầu đặt lại mật khẩu, vui lòng bỏ qua email này hoặc liên hệ với chúng tôi ngay.</p>" +
                "<p>Trân trọng,<br>Đội ngũ ClothingShop</p>" +
                "</div>" +
                "<div class='footer'>" +
                "<p>Đây là email tự động, vui lòng không trả lời email này.</p>" +
                "</div>" +
                "</div>" +
                "</body>" +
                "</html>";
    }
    
    /**
     * Callback cho việc gửi email
     */
    public interface EmailCallback {
        void onSuccess();
        void onError(String message);
    }
} 