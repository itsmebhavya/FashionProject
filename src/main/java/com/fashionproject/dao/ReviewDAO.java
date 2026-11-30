package com.fashionproject.dao;

import java.util.List;
import com.fashionproject.model.Review;

public interface ReviewDAO {
    boolean saveOrUpdateReview(Review review);
    List<Review> getReviewsByProductId(int productId);
    double getAverageRating(int productId);
    int getReviewCount(int productId);
    boolean hasUserPurchasedProduct(int userId, int productId);
}