package com.fashionproject.controller;

import com.fashionproject.dao.CategoryDAO;
import com.fashionproject.dao.ProductDAO;
import com.fashionproject.dao.ReviewDAO;
import com.fashionproject.dao.impl.CategoryDAOImpl;
import com.fashionproject.dao.impl.ProductDAOImpl;
import com.fashionproject.dao.impl.ReviewDAOImpl;
import com.fashionproject.model.Category;
import com.fashionproject.model.Product;
import com.fashionproject.model.ProductVariant;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@WebServlet(urlPatterns = {"/products", "/product"})
public class ProductServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final int DEFAULT_PAGE_SIZE = 8;

    private final ProductDAO productDAO = new ProductDAOImpl();
    private final CategoryDAO categoryDAO = new CategoryDAOImpl();
    private final ReviewDAO reviewDAO = new ReviewDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String idStr = request.getParameter("id");
        if (idStr != null && !idStr.trim().isEmpty()) {
            try {
                int productId = Integer.parseInt(idStr);
                Product product = productDAO.getProductById(productId);

                if (product != null) {
                    List<ProductVariant> variants = productDAO.getVariantsByProductId(productId);
                    request.setAttribute("product", product);
                    request.setAttribute("variants", variants);
                    request.setAttribute("reviews", reviewDAO.getReviewsByProductId(productId));
                    request.setAttribute("averageRating", reviewDAO.getAverageRating(productId));
                    request.setAttribute("reviewCount", reviewDAO.getReviewCount(productId));
                    request.getRequestDispatcher("/WEB-INF/views/product-details.jsp").forward(request, response);
                    return;
                }
            } catch (NumberFormatException ignored) {}
        }

        String keyword = request.getParameter("keyword");
        if (keyword == null || keyword.trim().isEmpty()) {
            keyword = request.getParameter("search");
        }
        String normalizedKeyword = (keyword != null && !keyword.trim().isEmpty()) ? keyword.trim() : null;

        String categoryIdStr = request.getParameter("categoryId");
        String categoryParam = request.getParameter("category");
        String minPriceStr = request.getParameter("minPrice");
        String maxPriceStr = request.getParameter("maxPrice");
        String sortBy = request.getParameter("sortBy");
        String pageStr = request.getParameter("page");

        Integer categoryId = null;

        if (categoryIdStr != null && !categoryIdStr.trim().isEmpty()) {
            try {
                categoryId = Integer.parseInt(categoryIdStr);
            } catch (NumberFormatException ignored) {}
        } else if (categoryParam != null && !categoryParam.trim().isEmpty()) {
            try {
                List<Category> allCategories = categoryDAO.getAllCategories();
                for (Category cat : allCategories) {
                    if (cat.getCategoryName().equalsIgnoreCase(categoryParam.trim())) {
                        categoryId = cat.getCategoryId();
                        break;
                    }
                }
            } catch (Exception ignored) {}
        }

        BigDecimal minPrice = null;
        if (minPriceStr != null && !minPriceStr.trim().isEmpty()) {
            try {
                minPrice = new BigDecimal(minPriceStr);
            } catch (NumberFormatException ignored) {}
        }

        BigDecimal maxPrice = null;
        if (maxPriceStr != null && !maxPriceStr.trim().isEmpty()) {
            try {
                maxPrice = new BigDecimal(maxPriceStr);
            } catch (NumberFormatException ignored) {}
        }

        int totalProducts = productDAO.getFilteredProductsCount(normalizedKeyword, categoryId, minPrice, maxPrice);
        int totalPages = (totalProducts > 0)
                ? (int) Math.ceil((double) totalProducts / DEFAULT_PAGE_SIZE)
                : 1;

        int currentPage = 1;
        if (pageStr != null && !pageStr.trim().isEmpty()) {
            try {
                currentPage = Integer.parseInt(pageStr);
            } catch (NumberFormatException ignored) {}
        }
        if (currentPage < 1) {
            currentPage = 1;
        } else if (currentPage > totalPages) {
            currentPage = totalPages;
        }

        int offset = (currentPage - 1) * DEFAULT_PAGE_SIZE;

        List<Product> rawProductList = productDAO.getFilteredProductsPaginated(
                normalizedKeyword, categoryId, minPrice, maxPrice, sortBy, offset, DEFAULT_PAGE_SIZE);

        Map<String, Product> uniqueProductsMap = new LinkedHashMap<>();
        if (rawProductList != null) {
            for (Product product : rawProductList) {
                if (product.getProductName() != null) {
                    String nameKey = product.getProductName().trim().toLowerCase();
                    uniqueProductsMap.putIfAbsent(nameKey, product);
                }
            }
        }
        List<Product> productList = new ArrayList<>(uniqueProductsMap.values());
        for (Product p : productList) {
            p.setAverageRating(reviewDAO.getAverageRating(p.getProductId()));
            p.setReviewCount(reviewDAO.getReviewCount(p.getProductId()));
        }

        List<Category> categoryList = categoryDAO.getAllCategories();

        request.setAttribute("products", productList);
        request.setAttribute("categories", categoryList);
        request.setAttribute("currentPage", currentPage);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalProducts", totalProducts);
        request.setAttribute("activeKeyword", normalizedKeyword != null ? normalizedKeyword : "");
        request.setAttribute("activeCategoryId", categoryId != null ? categoryId : "");
        request.setAttribute("activeMinPrice", minPrice != null ? minPrice.toPlainString() : "");
        request.setAttribute("activeMaxPrice", maxPrice != null ? maxPrice.toPlainString() : "");
        request.setAttribute("activeSortBy", sortBy != null ? sortBy : "");

        request.getRequestDispatcher("/WEB-INF/views/products.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}