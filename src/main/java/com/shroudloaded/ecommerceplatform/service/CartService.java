package com.shroudloaded.ecommerceplatform.service;

import com.shroudloaded.ecommerceplatform.entity.Cart;
import com.shroudloaded.ecommerceplatform.entity.User;

public interface CartService {
	Cart getCartByUser(User user);

	Cart addProductToCart(User user, Long productId, int quantity);

	Cart removeProductFromCart(User user, Long productId);

	void clearCart(User user);
}