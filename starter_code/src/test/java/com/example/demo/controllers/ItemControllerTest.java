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
import com.example.demo.model.persistence.Item;
import com.example.demo.model.persistence.repositories.ItemRepository;

public class ItemControllerTest {

    private ItemController itemController;

    private ItemRepository itemRepo = mock(ItemRepository.class);

    @Before
    public void setUp() {
        itemController = new ItemController();
        TestUtils.injectObjects(itemController, "itemRepository", itemRepo);
    }

    @Test
    public void get_items_happy_path() throws Exception {
        Item item = new Item();
        item.setName("item");
        item.setPrice(new BigDecimal("1.1"));
        item.setDescription("description");

        List<Item> itemsList = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            item.setId((long) i);
            itemsList.add(item);
        }

        when(itemRepo.findAll()).thenReturn(itemsList);

        final ResponseEntity<List<Item>> response = itemController.getItems();
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        List<Item> responseItems = response.getBody();
        assertNotNull(responseItems);
        assertEquals(itemsList, responseItems);
    }

    @Test
    public void get_item_by_id_happy_path() throws Exception {
        Item item = new Item();
        item.setId((long) 0);
        item.setName("item");
        item.setPrice(new BigDecimal("1.1"));
        item.setDescription("description");

        when(itemRepo.findById((long) 0)).thenReturn(java.util.Optional.of(item));

        final ResponseEntity<Item> response = itemController.getItemById((long) 0);
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        Item actualItem = response.getBody();
        assertNotNull(actualItem);
        assertEquals(item.getId(), actualItem.getId());
        assertEquals(item.getName(), actualItem.getName());
        assertEquals(item.getPrice(), actualItem.getPrice());
        assertEquals(item.getDescription(), actualItem.getDescription());
    }

    @Test
    public void get_items_by_name_happy_path() throws Exception {
        Item item = new Item();
        item.setName("item");
        item.setPrice(new BigDecimal("1.1"));
        item.setDescription("description");

        List<Item> itemsList = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            item.setId((long) i);
            itemsList.add(item);
        }

        when(itemRepo.findByName("item")).thenReturn(itemsList);

        final ResponseEntity<List<Item>> response = itemController.getItemsByName("item");
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        List<Item> responseItems = response.getBody();
        assertNotNull(responseItems);
        assertEquals(itemsList, responseItems);
    }

    @Test
    public void get_items_by_name_name_not_found() throws Exception {
        when(itemRepo.findByName("item")).thenReturn(null);
        final ResponseEntity<List<Item>> response = itemController.getItemsByName("item");

        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }
}
