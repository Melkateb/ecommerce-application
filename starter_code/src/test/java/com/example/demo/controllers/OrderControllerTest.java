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
import com.example.demo.model.persistence.UserOrder;
import com.example.demo.model.persistence.repositories.OrderRepository;
import com.example.demo.model.persistence.repositories.UserRepository;

public class OrderControllerTest {

    private OrderController orderController;

    private UserRepository userRepo = mock(UserRepository.class);

    private OrderRepository orderRepo = mock(OrderRepository.class);

    @Before
    public void setUp() {
        orderController = new OrderController();
        TestUtils.injectObjects(orderController, "userRepository", userRepo);
        TestUtils.injectObjects(orderController, "orderRepository", orderRepo);
    }

    @Test
    public void submit_happy_path() throws Exception {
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

        List<Item> itemsList = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            itemsList.add(item);
        }
        cart.setItems(itemsList);
        cart.setTotal(new BigDecimal("2.2"));
        user.setCart(cart);

        when(userRepo.findByUsername("test")).thenReturn(user);

        final ResponseEntity<UserOrder> response = orderController.submit("test");

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        UserOrder responseUserOrder = response.getBody();
        assertNotNull(responseUserOrder);
        assertEquals(cart.getItems(), responseUserOrder.getItems());
        assertEquals(cart.getUser(), responseUserOrder.getUser());
        assertEquals(cart.getTotal(), responseUserOrder.getTotal());
    }

    @Test
    public void submit_user_not_found() throws Exception {
        final ResponseEntity<UserOrder> response = orderController.submit("test");
        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    public void get_orders_for_user_happy_path() throws Exception {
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

        List<Item> itemsList = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            itemsList.add(item);
        }
        cart.setItems(itemsList);
        cart.setTotal(new BigDecimal("2.2"));
        user.setCart(cart);

        when(userRepo.findByUsername("test")).thenReturn(user);

        UserOrder userOrder = UserOrder.createFromCart(user.getCart());
        List<UserOrder> userOrdersList = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            userOrder.setId((long) i);
            userOrdersList.add(userOrder);
        }

        when(orderRepo.findByUser(user)).thenReturn(userOrdersList);

        final ResponseEntity<List<UserOrder>> response = orderController.getOrdersForUser("test");
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        List<UserOrder> responseUserOrders = response.getBody();
        assertNotNull(responseUserOrders);
        assertEquals(userOrdersList, responseUserOrders);
    }

    @Test
    public void get_orders_for_user_username_not_found() throws Exception {
        final ResponseEntity<List<UserOrder>> response = orderController.getOrdersForUser("test");
        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }
}
