package com.demo.testng;

import com.demo.model.User;
import com.demo.service.AuthService;
import com.demo.servlet.LoginServlet;
import com.demo.servlet.LogoutServlet;
import com.demo.servlet.RegisterServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class AuthServletTestNG {

    private AuthService authService;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;
    private RequestDispatcher dispatcher;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        authService = mock(AuthService.class);
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);

        when(request.getContextPath()).thenReturn("");
        when(request.getRequestDispatcher(anyString())).thenReturn(dispatcher);
    }

    @Test(groups = {"smoke"}, description = "TC_NG_01: LoginServlet.doGet khi chưa đăng nhập forward tới login.jsp")
    public void testLoginDoGetUnauthenticated() throws Exception {
        when(request.getSession(false)).thenReturn(null);

        LoginServlet servlet = new LoginServlet(authService);
        servlet.doGet(request, response);

        verify(request).getRequestDispatcher("/WEB-INF/views/login.jsp");
        verify(dispatcher).forward(request, response);
    }

    @Test(groups = {"regression"}, description = "TC_NG_02: LoginServlet.doGet khi đã đăng nhập phải redirect /shows (BR-AUTH-01)")
    public void testLoginDoGetAlreadyAuthenticated() throws Exception {
        User currentUser = new User(1, "admin", "admin@cinema.local", "Admin123", "ADMIN", true);
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(currentUser);

        LoginServlet servlet = new LoginServlet(authService);
        servlet.doGet(request, response);

        verify(response).sendRedirect("/shows");
    }

    @Test(groups = {"smoke"}, description = "TC_NG_03: LoginServlet.doPost hợp lệ lưu currentUser và redirect /shows")
    public void testLoginDoPostValid() throws Exception {
        User admin = new User(1, "admin", "admin@cinema.local", "Admin123", "ADMIN", true);
        when(request.getParameter("username")).thenReturn("admin");
        when(request.getParameter("password")).thenReturn("Admin123");
        when(authService.login("admin", "Admin123")).thenReturn(admin);
        when(request.getSession(true)).thenReturn(session);

        LoginServlet servlet = new LoginServlet(authService);
        servlet.doPost(request, response);

        verify(session).setAttribute("currentUser", admin);
        verify(response).sendRedirect("/shows");
    }

    @Test(groups = {"regression"}, description = "TC_NG_04: LoginServlet.doPost tài khoản bị khóa set error và forward login.jsp")
    public void testLoginDoPostLockedAccount() throws Exception {
        when(request.getParameter("username")).thenReturn("locked");
        when(request.getParameter("password")).thenReturn("Locked123");
        when(authService.login("locked", "Locked123"))
                .thenThrow(new IllegalStateException("Tài khoản đã bị khóa"));

        LoginServlet servlet = new LoginServlet(authService);
        servlet.doPost(request, response);

        verify(request).setAttribute("error", "Tài khoản đã bị khóa");
        verify(request).getRequestDispatcher("/WEB-INF/views/login.jsp");
        verify(dispatcher).forward(request, response);
    }

    @Test(groups = {"regression"}, description = "TC_NG_05: RegisterServlet.doPost hợp lệ set success và forward login.jsp")
    public void testRegisterDoPostValid() throws Exception {
        User created = new User(10, "newuser", "new@example.com", "Pass123", "USER", true);
        when(request.getParameter("username")).thenReturn("newuser");
        when(request.getParameter("email")).thenReturn("new@example.com");
        when(request.getParameter("password")).thenReturn("Pass123");
        when(request.getParameter("confirmPassword")).thenReturn("Pass123");
        when(authService.register("newuser", "new@example.com", "Pass123", "Pass123"))
                .thenReturn(created);

        RegisterServlet servlet = new RegisterServlet(authService);
        servlet.doPost(request, response);

        verify(request).setAttribute(eq("success"), anyString());
        verify(request).getRequestDispatcher("/WEB-INF/views/login.jsp");
        verify(dispatcher).forward(request, response);
    }

    @Test(groups = {"regression"}, description = "TC_NG_06: RegisterServlet.doPost lỗi validate giữ username/email và forward register.jsp")
    public void testRegisterDoPostValidationError() throws Exception {
        when(request.getParameter("username")).thenReturn("newuser");
        when(request.getParameter("email")).thenReturn("new@example.com");
        when(request.getParameter("password")).thenReturn("Pass123");
        when(request.getParameter("confirmPassword")).thenReturn("Mismatch123");
        when(authService.register("newuser", "new@example.com", "Pass123", "Mismatch123"))
                .thenThrow(new IllegalArgumentException("Xác nhận mật khẩu không khớp"));

        RegisterServlet servlet = new RegisterServlet(authService);
        servlet.doPost(request, response);

        verify(request).setAttribute("error", "Xác nhận mật khẩu không khớp");
        verify(request).setAttribute("username", "newuser");
        verify(request).setAttribute("email", "new@example.com");
        verify(request).getRequestDispatcher("/WEB-INF/views/register.jsp");
        verify(dispatcher).forward(request, response);
    }

    @Test(groups = {"smoke"}, description = "TC_NG_07: LogoutServlet.doGet hủy session và redirect /login")
    public void testLogoutDoGetWithSession() throws Exception {
        when(request.getSession(false)).thenReturn(session);

        LogoutServlet servlet = new LogoutServlet(authService);
        servlet.doGet(request, response);

        verify(session).invalidate();
        verify(response).sendRedirect("/login");
    }
}
