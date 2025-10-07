package murach.email;

import java.io.*;
import jakarta.mail.MessagingException;
import javax.servlet.*;
import javax.servlet.http.*;

import murach.business.User;
import murach.data.UserDB;
import murach.util.*;

public class EmailListServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        // get current action
        String action = request.getParameter("action");
        if (action == null) {
            action = "join";  // default action
        }

        // perform action and set URL to appropriate page
        String url = "/index.jsp";        
        if (action.equals("join")) {
            url = "/index.jsp";    // the "join" page
        } 
        else if (action.equals("add")) {
            // get parameters from the request
            String firstName = request.getParameter("firstName");
            String lastName = request.getParameter("lastName");
            String email = request.getParameter("email");

            // store data in User object
            User user = new User(firstName, lastName, email);
            UserDB.insert(user);
            request.setAttribute("user", user);
            
            // send email to user
            String to = email;
            String from = "tientran07022005@gmail.com";
            String subject = "Thư chào mừng từ Mike Murach & Associates";
            String body =
                "Kính chào " + firstName + ",\n\n" +
                "Chúng tôi xin gửi lời cảm ơn chân thành vì bạn đã đăng ký tham gia hệ thống của chúng tôi. " +
                "Hy vọng rằng những thông tin và tài nguyên mà chúng tôi chia sẻ sẽ mang lại nhiều giá trị cho bạn.\n\n" +
                "Nếu bạn có bất kỳ câu hỏi hoặc góp ý nào, hãy phản hồi lại email này. " +
                "Chúng tôi luôn sẵn sàng lắng nghe và hỗ trợ.\n\n" +
                "Trân trọng,\n" +
                "Trần Tiến\n" +
                "Trường Đại học Sư phạm Kỹ Thuật TPHCM";

            boolean isBodyHTML = false;

            try
            {
                MailUtilGmail.sendMail(to, from, subject, body, isBodyHTML);
            }
            catch (MessagingException e)
            {
                String errorMessage = 
                        "ERROR: Unable to send email.<br>" +
                        "ERROR MESSAGE: " + e.getMessage();
                    request.setAttribute("errorMessage", errorMessage);
                    this.log("Unable to send email to: " + email, e);
                }
            url = "/thanks.jsp";
        }
        getServletContext()
                .getRequestDispatcher(url)
                .forward(request, response);
    }    
}