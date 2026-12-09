package com.demo.testng;

import com.demo.repository.DataStore;
import com.demo.servlet.RegisterServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class RegisterServletTestNG {

    private RegisterServlet registerServlet;
    private HttpServletRequest req;
    private HttpServletResponse resp;
    private RequestDispatcher dispatcher;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        DataStore.getInstance().reset();
        registerServlet = new RegisterServlet();
        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);
        dispatcher = mock(RequestDispatcher.class);
        when(req.getContextPath()).thenReturn("");
        when(req.getRequestDispatcher(anyString())).thenReturn(dispatcher);
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_TN_04: Dang ky hop le redirect /login?registered=true")
    public void testDoPostRegisterSuccess() throws Exception {
        when(req.getParameter("username")).thenReturn("newuser_tn");
        when(req.getParameter("email")).thenReturn("tn@fpt.edu.vn");
        when(req.getParameter("password")).thenReturn("Pass@123");
        when(req.getParameter("confirmPassword")).thenReturn("Pass@123");

        registerServlet.doPost(req, resp);

        verify(resp).sendRedirect("/login?registered=true");
    }

    @Test(groups = {"regression"}, description = "TC_TN_05: Dang ky that bai (xac nhan mat khau sai) forward register.jsp")
    public void testDoPostRegisterPasswordMismatch() throws Exception {
        when(req.getParameter("username")).thenReturn("newuser_tn2");
        when(req.getParameter("email")).thenReturn("tn2@fpt.edu.vn");
        when(req.getParameter("password")).thenReturn("Pass@123");
        when(req.getParameter("confirmPassword")).thenReturn("Diff@123");

        registerServlet.doPost(req, resp);

        verify(req).setAttribute(eq("error"), anyString());
        verify(req).getRequestDispatcher("/WEB-INF/views/register.jsp");
        verify(dispatcher).forward(req, resp);
        verify(resp, never()).sendRedirect(anyString());
    }
}
