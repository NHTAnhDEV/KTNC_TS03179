package com.demo.testng;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.servlet.LoginServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class LoginServletTestNG {

    private LoginServlet loginServlet;
    private HttpServletRequest req;
    private HttpServletResponse resp;
    private HttpSession session;
    private RequestDispatcher dispatcher;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        DataStore.getInstance().reset();
        loginServlet = new LoginServlet();
        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);
        when(req.getContextPath()).thenReturn("");
        when(req.getRequestDispatcher(anyString())).thenReturn(dispatcher);
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_TN_01: Dang nhap hop le luu session va redirect /products")
    public void testDoPostLoginSuccess() throws Exception {
        when(req.getParameter("username")).thenReturn("admin");
        when(req.getParameter("password")).thenReturn("Admin@123");
        when(req.getSession(true)).thenReturn(session);

        loginServlet.doPost(req, resp);

        verify(session).setAttribute(eq("currentUser"), any(User.class));
        verify(resp).sendRedirect("/products");
    }

    @Test(groups = {"regression"}, description = "TC_TN_02: Dang nhap sai mat khau forward ve login.jsp kem loi")
    public void testDoPostLoginWrongPassword() throws Exception {
        when(req.getParameter("username")).thenReturn("admin");
        when(req.getParameter("password")).thenReturn("Wrong@123");

        loginServlet.doPost(req, resp);

        verify(req).setAttribute(eq("error"), anyString());
        verify(req).getRequestDispatcher("/WEB-INF/views/login.jsp");
        verify(dispatcher).forward(req, resp);
        verify(resp, never()).sendRedirect(anyString());
    }

    @Test(groups = {"regression"}, description = "TC_TN_03: Mo trang login sau khi dang ky (registered=true)")
    public void testDoGetWithRegisteredParam() throws Exception {
        when(req.getParameter("registered")).thenReturn("true");

        loginServlet.doGet(req, resp);

        verify(req).setAttribute(eq("success"), anyString());
        verify(req).getRequestDispatcher("/WEB-INF/views/login.jsp");
        verify(dispatcher).forward(req, resp);
    }
}
