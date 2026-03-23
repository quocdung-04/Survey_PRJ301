package tag;

import jakarta.servlet.jsp.tagext.SimpleTagSupport;
import model.User;

import java.io.IOException;

/**
 * CustomTag hiển thị lời chào người dùng (yêu cầu 1.8 - JSTL và CustomTag).
 * Dùng trong JSP: <su:greetUser user="${sessionScope.user}"/>
 */
public class GreetUserTag extends SimpleTagSupport {

    private User user;

    public void setUser(User user) {
        this.user = user;
    }

    @Override
    public void doTag() throws IOException {
        if (user != null && user.getFullName() != null && !user.getFullName().isEmpty()) {
            getJspContext().getOut().print(user.getFullName());
        } else if (user != null && user.getEmail() != null) {
            getJspContext().getOut().print(user.getEmail());
        } else {
            getJspContext().getOut().print("User");
        }
    }
}
