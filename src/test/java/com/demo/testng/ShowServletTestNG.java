package com.demo.testng;

import com.demo.service.ShowService;
import com.demo.servlet.ShowServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;

public class ShowServletTestNG {

    private ShowService showService;
    private HttpServletRequest request;
    private HttpServletResponse response;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        showService = mock(ShowService.class);
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        when(request.getContextPath()).thenReturn("");
    }

    @Test(groups = {"regression"}, description = "TC_NG_08: ShowServlet.doGet khi chưa đăng nhập redirect /login")
    public void testShowDoGetUnauthenticated() throws Exception {
        when(request.getSession(false)).thenReturn(null);

        ShowServlet servlet = new ShowServlet(showService);
        servlet.doGet(request, response);

        verify(response).sendRedirect("/login");
        verifyNoInteractions(showService);
    }
}
