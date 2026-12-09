package com.demo.testng;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.servlet.ProductServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class ProductServletTestNG {

    private ProductServlet productServlet;
    private HttpServletRequest req;
    private HttpServletResponse resp;
    private HttpSession session;
    private RequestDispatcher dispatcher;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        DataStore.getInstance().reset();
        productServlet = new ProductServlet();
        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);
        when(req.getContextPath()).thenReturn("");
        when(req.getRequestDispatcher(anyString())).thenReturn(dispatcher);
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_TN_06: Truy cap GET /products khi chua dang nhap bi redirect /login")
    public void testDoGetUnauthenticatedRedirectsToLogin() throws Exception {
        when(req.getSession(false)).thenReturn(null);

        productServlet.doGet(req, resp);

        verify(resp).sendRedirect("/login");
        verify(dispatcher, never()).forward(req, resp);
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_TN_07: Truy cap GET /products khi da dang nhap hien thi danh sach")
    public void testDoGetAuthenticatedForwardsToProducts() throws Exception {
        User admin = new User(1, "admin", "Admin@123", "admin@fpt.edu.vn", "ADMIN", true);
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(admin);

        productServlet.doGet(req, resp);

        verify(req).setAttribute(eq("products"), any(List.class));
        verify(req).getRequestDispatcher("/WEB-INF/views/products.jsp");
        verify(dispatcher).forward(req, resp);
    }

    @Test(groups = {"regression"}, description = "TC_TN_08: Gui POST /products khi chua dang nhap phai redirect /login (BR-PROD-01)")
    public void testDoPostUnauthenticatedMustRedirectToLogin() throws Exception {
        when(req.getSession(false)).thenReturn(null);
        when(req.getParameter("code")).thenReturn("SP888");
        when(req.getParameter("name")).thenReturn("San pham test auth");
        when(req.getParameter("price")).thenReturn("100000");
        when(req.getParameter("quantity")).thenReturn("5");
        when(req.getParameter("category")).thenReturn("Test");

        productServlet.doPost(req, resp);

        verify(resp).sendRedirect("/login");
    }
}
