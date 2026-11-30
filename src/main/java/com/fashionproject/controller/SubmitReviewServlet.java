package com.fashionproject.controller;

import java.io.IOException;

import com.fashionproject.dao.ReviewDAO;
import com.fashionproject.dao.impl.ReviewDAOImpl;
import com.fashionproject.model.Review;
import com.fashionproject.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/submit-review")
public class SubmitReviewServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final ReviewDAO reviewDAO = new ReviewDAOImpl();

    private User getLoggedInUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            user = (User) session.getAttribute("user");
        }
        return user;
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User user = getLoggedInUser(request);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        HttpSession session = request.getSession();
        String productIdParam = request.getParameter("productId");
        String ratingParam = request.getParameter("rating");
        String comment = request.getParameter("comment");

        if (productIdParam == null || ratingParam == null) {
            session.setAttribute("reviewError", "Please select a star rating.");
            response.sendRedirect(request.getContextPath() + "/products");
            return;
        }

        try {
            int productId = Integer.parseInt(productIdParam.trim());
            int rating = Integer.parseInt(ratingParam.trim());

            if (rating < 1 || rating > 5) {
                session.setAttribute("reviewError", "Rating must be between 1 and 5 stars.");
                response.sendRedirect(request.getContextPath() + "/product-detail?id=" + productId);
                return;
            }

            Review review = new Review();
            review.setProductId(productId);
            review.setUserId(user.getUserId());
            review.setRating(rating);
            review.setComment(comment != null ? comment.trim() : "");

            boolean saved = reviewDAO.saveOrUpdateReview(review);
            if (saved) {
                session.setAttribute("reviewMessage", "Thank you! Your rating and review have been submitted.");
            } else {
                session.setAttribute("reviewError", "Unable to submit your review. Please try again.");
            }

            response.sendRedirect(request.getContextPath() + "/product-detail?id=" + productId);

        } catch (NumberFormatException e) {
            session.setAttribute("reviewError", "Invalid product or rating value.");
            response.sendRedirect(request.getContextPath() + "/products");
        }
    }
}