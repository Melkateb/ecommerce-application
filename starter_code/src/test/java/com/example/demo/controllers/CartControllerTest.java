
package com.example.demo.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.junit.Before;
import org.junit.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.example.demo.TestUtils;
import com.example.demo.model.persistence.Cart;
import com.example.demo.model.persistence.Item;
import com.example.demo.model.persistence.User;
import com.example.demo.model.persistence.repositories.CartRepository;
import com.example.demo.model.persistence.repositories.ItemRepository;
import com.example.demo.model.persistence.repositories.UserRepository;
import com.example.demo.model.requests.ModifyCartRequest;

public class CartControllerTest {

    private CartController cartController;

    private UserRepository userRepo = mock(UserRepository.class);

    private CartRepository cartRepo = mock(CartRepository.class);

    private ItemRepository itemRepo = mock(ItemRepository.class);

    @Before
    public void setUp() {
        cartController = new CartController();
        TestUtils.injectObjects(cartController, "userRepository", userRepo);
        TestUtils.injectObjects(cartController, "cartRepository", cartRepo);
        TestUtils.injectObjects(cartController, "itemRepository", itemRepo);
    }

    @Test
    public void add_to_cart_happy_path() throws Exception {
        ModifyCartRequest modifyCartRequest = new ModifyCartRequest();
        modifyCartRequest.setUsername("test");
        modifyCartRequest.setItemId(0);
        modifyCartRequest.setQuantity(2);

        User user = new User();
        user.setId(0);
        user.setUsername("test");
        user.setPassword("testPassword");

        Cart cart = new Cart();
        cart.setId((long) 0);
        cart.setUser(user);
        user.setCart(cart);

        when(userRepo.findByUsername("test")).thenReturn(user);

        Item item = new Item();
        item.setId((long) 0);
        item.setName("item");
        item.setPrice(new BigDecimal("1.1"));
        item.setDescription("description");

        when(itemRepo.findById((long) 0)).thenReturn(java.util.Optional.of(item));

        final ResponseEntity<Cart> response = cartController.addTocart(modifyCartRequest);
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        Cart responseCart = response.getBody();
        assertNotNull(responseCart);
        assertEquals(cart.getId(), responseCart.getId());
        assertEquals(cart.getUser(), responseCart.getUser());
        assertEquals(item, responseCart.getItems().get(0));
        assertEquals(new BigDecimal("2.2"), responseCart.getTotal());
    }

    @Test
    public void add_to_cart_user_not_found() throws Exception {
        ModifyCartRequest modifyCartRequest = new ModifyCartRequest();

        final ResponseEntity<Cart> response = cartController.addTocart(modifyCartRequest);
        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    public void add_to_cart_item_not_found() throws Exception {
        ModifyCartRequest modifyCartRequest = new ModifyCartRequest();
        modifyCartRequest.setUsername("test");
        modifyCartRequest.setItemId(0);
        modifyCartRequest.setQuantity(1);

        User user = new User();
        user.setId(0);
        user.setUsername("test");
        user.setPassword("testPassword");

        Cart cart = new Cart();
        cart.setId((long) 0);
        cart.setUser(user);
        user.setCart(cart);

        when(userRepo.findByUsername("test")).thenReturn(user);

        final ResponseEntity<Cart> response = cartController.addTocart(modifyCartRequest);
        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    public void remove_from_cart_happy_path() throws Exception {
        ModifyCartRequest modifyCartRequest = new ModifyCartRequest();
        modifyCartRequest.setUsername("test");
        modifyCartRequest.setItemId(0);
        modifyCartRequest.setQuantity(1);

        User user = new User();
        user.setId(0);
        user.setUsername("test");
        user.setPassword("testPassword");

        Cart cart = new Cart();
        cart.setId((long) 0);
        cart.setUser(user);
        user.setCart(cart);

        Item item = new Item();
        item.setId((long) 0);
        item.setName("item");
        item.setPrice(new BigDecimal("1.1"));
        item.setDescription("description");

        when(itemRepo.findById((long) 0)).thenReturn(java.util.Optional.of(item));

        List<Item> itemsArray = new ArrayList<>();
        itemsArray.add(item);

        cart.setItems(itemsArray);
        cart.setTotal(new BigDecimal("1.1"));
        user.setCart(cart);

        when(userRepo.findByUsername("test")).thenReturn(user);

        final ResponseEntity<Cart> response = cartController.removeFromcart(modifyCartRequest);
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        Cart responseCart = response.getBody();
        assertNotNull(responseCart);
        assertEquals(cart.getId(), responseCart.getId());
        assertEquals(0, responseCart.getItems().size());
        assertEquals(cart.getUser(), responseCart.getUser());
        assertEquals(new BigDecimal("0.0"), responseCart.getTotal());
    }

    @Test
    public void remove_from_cart_user_not_found() throws Exception {
        ModifyCartRequest modifyCartRequest = new ModifyCartRequest();

        final ResponseEntity<Cart> response = cartController.addTocart(modifyCartRequest);
        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    public void remove_from_cart_item_not_found() throws Exception {
        ModifyCartRequest modifyCartRequest = new ModifyCartRequest();
        modifyCartRequest.setUsername("test");
        modifyCartRequest.setItemId(1);
        modifyCartRequest.setQuantity(1);

        User user = new User();
        user.setId(0);
        user.setUsername("test");
        user.setPassword("testPassword");

        Cart cart = new Cart();
        cart.setId((long) 0);
        cart.setUser(user);
        user.setCart(cart);

        Item item = new Item();
        item.setId((long) 0);
        item.setName("item");
        item.setPrice(new BigDecimal("1.1"));
        item.setDescription("description");

        when(itemRepo.findById((long) 0)).thenReturn(java.util.Optional.of(item));

        List<Item> itemsArray = new ArrayList<>();
        itemsArray.add(item);

        cart.setItems(itemsArray);
        cart.setTotal(new BigDecimal("1.1"));
        user.setCart(cart);

        when(userRepo.findByUsername("test")).thenReturn(user);

        final ResponseEntity<Cart> response = cartController.removeFromcart(modifyCartRequest);
        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }
}
