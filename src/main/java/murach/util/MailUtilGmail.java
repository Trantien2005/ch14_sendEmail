package murach.util;

import java.util.Properties;
import jakarta.mail.internet.*;
import jakarta.mail.*;

public class MailUtilGmail {

    public static void sendMail(String to, String from,
            String subject, String body, boolean bodyIsHTML)
            throws MessagingException {
        
        // 🔹 Nếu chạy LOCAL, có thể dùng trực tiếp Gmail và App Password:
        final String username = "tientran07022005@gmail.com";
        final String appPassword = "shrf imrv gevt gxkf"; // App password 16 ký tự (không phải mật khẩu Gmail thật)

        // 🔹 Nếu chạy trên Render (hoặc server), nên đọc từ Environment Variable
        String envEmail = System.getenv("EMAIL");
        String envPassword = System.getenv("PASSWORD");

        final String sendEmail = (envEmail != null && !envEmail.isEmpty()) ? envEmail : username;
        final String sendPassword = (envPassword != null && !envPassword.isEmpty()) ? envPassword : appPassword;

        // 1️⃣ - Cấu hình thông tin SMTP Gmail
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587"); // Cổng TLS

        // 2️⃣ - Tạo phiên làm việc (Session)
        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(sendEmail, sendPassword);
            }
        });

        session.setDebug(true); // Bật log để dễ theo dõi (xem trên console hoặc Render logs)

        // 3️⃣ - Tạo đối tượng message (nội dung email)
        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(from)); // Người gửi (hiển thị)
        message.setRecipient(Message.RecipientType.TO, new InternetAddress(to)); // Người nhận
        message.setSubject(subject); // Tiêu đề email

        if (bodyIsHTML) {
            message.setContent(body, "text/html; charset=UTF-8");
        } else {
            message.setText(body);
        }

        // 4️⃣ - Gửi mail
        Transport.send(message);

        System.out.println("✅ Email sent successfully to " + to);
    }
}
