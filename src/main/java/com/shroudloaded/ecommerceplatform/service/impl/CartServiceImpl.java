package com.shroudloaded.ecommerceplatform.service.impl;

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.shroudloaded.ecommerceplatform.entity.Cart;
import com.shroudloaded.ecommerceplatform.entity.CartItem;
import com.shroudloaded.ecommerceplatform.entity.Product;
import com.shroudloaded.ecommerceplatform.entity.User;
import com.shroudloaded.ecommerceplatform.repository.CartRepository;
import com.shroudloaded.ecommerceplatform.repository.ProductRepository;
import com.shroudloaded.ecommerceplatform.service.CartService;

@Service
public class CartServiceImpl implements CartService {

	private static final Logger log = LoggerFactory.getLogger(CartServiceImpl.class);

	private final CartRepository cartRepository;
	private final ProductRepository productRepository;

	public CartServiceImpl(CartRepository cartRepository, ProductRepository productRepository) {
		this.cartRepository = cartRepository;
		this.productRepository = productRepository;
	}

	@Override
	public Cart getCartByUser(User user) {
		log.info("Fetching cart for user: {}", user.getUsername());
		Cart cart = cartRepository.findByUser(user).orElseGet(() -> {
			log.info("No existing cart for user {}. Creating new cart.", user.getUsername());
			return cartRepository.save(Cart.builder().user(user).build());
		});
		log.debug("Cart retrieved for user {} with {} items.", user.getUsername(), cart.getItems().size());
		return cart;
	}

	@Override
	public Cart addProductToCart(User user, Long productId, int quantity) {
		log.info("Adding product {} (qty: {}) to cart for user {}", productId, quantity, user.getUsername());

		Cart cart = getCartByUser(user);
		Product product = productRepository.findById(productId).orElseThrow(() -> {
			log.error("Product {} not found when adding to cart for user {}", productId, user.getUsername());
			return new RuntimeException("Product not found");
		});

		Optional<CartItem> existing = cart.getItems().stream().filter(i -> i.getProduct().getId().equals(productId))
				.findFirst();

		if (existing.isPresent()) {
			CartItem item = existing.get();
			item.setQuantity(item.getQuantity() + quantity);
			log.debug("Updated quantity of product {} in user {}'s cart to {}", productId, user.getUsername(),
					item.getQuantity());
		} else {
			CartItem item = CartItem.builder().cart(cart).product(product).quantity(quantity).build();
			cart.getItems().add(item);
			log.debug("Added new product {} (qty: {}) to user {}'s cart.", productId, quantity, user.getUsername());
		}

		Cart savedCart = cartRepository.save(cart);
		log.info("Cart updated successfully for user {}", user.getUsername());
		return savedCart;
	}

	@Override
	public Cart removeProductFromCart(User user, Long productId) {
		log.info("Removing product {} from cart for user {}", productId, user.getUsername());
		Cart cart = getCartByUser(user);
		boolean removed = cart.getItems().removeIf(i -> i.getProduct().getId().equals(productId));

		if (removed) {
			log.debug("Product {} removed from user {}'s cart.", productId, user.getUsername());
		} else {
			log.warn("Product {} not found in user {}'s cart.", productId, user.getUsername());
		}

		return cartRepository.save(cart);
	}

	@Override
	public void clearCart(User user) {
		log.info("Clearing cart for user {}", user.getUsername());
		Cart cart = getCartByUser(user);
		int itemCount = cart.getItems().size();
		cart.getItems().clear();
		cartRepository.save(cart);
		log.debug("Removed {} items from user {}'s cart.", itemCount, user.getUsername());
	}
}
