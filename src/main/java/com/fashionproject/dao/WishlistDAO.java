package com.fashionproject.dao;

import java.util.List;
import com.fashionproject.model.WishlistItem;

public interface WishlistDAO {
    boolean addToWishlist(int userId, int variantId);
    boolean removeFromWishlist(int userId, int variantId);
    boolean removeWishlistItemById(int wishlistId, int userId);
    boolean isInWishlist(int userId, int variantId);
    List<WishlistItem> getWishlistByUserId(int userId);
    int getWishlistCount(int userId);
}