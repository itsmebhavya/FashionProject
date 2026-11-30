package com.fashionproject.controller;

import com.fashionproject.dao.ProductDAO;
import com.fashionproject.dao.impl.ProductDAOImpl;
import com.fashionproject.model.Product;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@WebServlet(urlPatterns = {"/", "/home"})
public class HomeServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        List<Product> latestProducts = new ArrayList<>();

        try {
            ProductDAO productDao = new ProductDAOImpl();
            List<Product> rawProducts = productDao.getAllActiveProducts();

            if (rawProducts != null) {
                Map<String, Product> uniqueProductsMap = new LinkedHashMap<>();
                for (Product product : rawProducts) {
                    if (product != null && product.getProductName() != null && !product.getProductName().trim().isEmpty()) {
                        String nameKey = product.getProductName().trim().toLowerCase();
                        uniqueProductsMap.putIfAbsent(nameKey, product);
                    }
                }
                latestProducts = new ArrayList<>(uniqueProductsMap.values());
            }
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("errorMessage", "Unable to load latest products right now.");
        }

        request.setAttribute("latestProducts", latestProducts);
        RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/views/home.jsp");
        dispatcher.forward(request, response);
    }
}