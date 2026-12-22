package com.tatastrive.findit.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tatastrive.findit.entity.Category;
import com.tatastrive.findit.entity.Item;
import com.tatastrive.findit.entity.User;

import com.tatastrive.findit.enums.ItemStatus;
import com.tatastrive.findit.enums.ItemType;

import com.tatastrive.findit.exception.ResourceNotFoundException;
import com.tatastrive.findit.exception.ForbiddenOperationException;
import com.tatastrive.findit.repository.CategoryRepository;
import com.tatastrive.findit.repository.ItemRepository;
import com.tatastrive.findit.repository.UserRepository;

import com.tatastrive.findit.specification.ItemSpecification;

@Service
@Transactional
public class ItemService {

    private final ItemRepository itemRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;

    public ItemService(
            ItemRepository itemRepository,
            UserRepository userRepository,
            CategoryRepository categoryRepository) {

        this.itemRepository = itemRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
    }

    // Report a lost or found item
    public Item createItem(
            Item item,
            String userEmail,
            Long categoryId) {

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Category not found"));

        validateItem(item);

        item.setUser(user);
        item.setCategory(category);

        if (item.getItemType() == ItemType.LOST) {
            item.setItemStatus(ItemStatus.LOST);
        } else {
            item.setItemStatus(ItemStatus.FOUND);
        }

        return itemRepository.save(item);
    }

    // Validate item details
    private void validateItem(Item item) {

        if (item.getItemName() == null ||
                item.getItemName().isBlank()) {
            throw new IllegalArgumentException(
                    "Item name cannot be empty");
        }

        if (item.getItemType() == null) {
            throw new IllegalArgumentException(
                    "Item type is required");
        }

        if (item.getItemDate() == null ||
                item.getItemDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Valid item date is required");
        }

        if (item.getLocation() == null ||
                item.getLocation().isBlank()) {
            throw new IllegalArgumentException(
                    "Location is required");
        }

        if (item.getDescription() == null ||
                item.getDescription().isBlank()) {
            throw new IllegalArgumentException(
                    "Description is required");
        }
    }

    // Get all items
    @Transactional(readOnly = true)
    public List<Item> getAllItems() {
        return itemRepository.findAll();
    }

    // Get item by ID
    @Transactional(readOnly = true)
    public Item getItemById(Long id) {

        return itemRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Item not found"));
    }

    // Get lost items
    @Transactional(readOnly = true)
    public List<Item> getLostItems() {
        return itemRepository.findByItemType(ItemType.LOST);
    }

    // Get found items
    @Transactional(readOnly = true)
    public List<Item> getFoundItems() {
        return itemRepository.findByItemType(ItemType.FOUND);
    }

    // Get items reported by the authenticated user
    @Transactional(readOnly = true)
    public List<Item> getItemsByUser(String userEmail) {

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        return itemRepository.findByUserId(user.getId());
    }

    // Search items by name
    @Transactional(readOnly = true)
    public List<Item> searchItems(String name) {

        if (name == null || name.isBlank()) {
            return getAllItems();
        }

        return itemRepository.findByItemNameContainingIgnoreCase(
                name.trim());
    }

    // Advanced search with multiple optional filters
    @Transactional(readOnly = true)
    public List<Item> filterItems(
            String itemName,
            Long categoryId,
            ItemType itemType,
            ItemStatus itemStatus,
            String location,
            LocalDate itemDate) {

        Specification<Item> specification =
                ItemSpecification.hasItemName(itemName)
                        .and(ItemSpecification.hasCategoryId(categoryId))
                        .and(ItemSpecification.hasItemType(itemType))
                        .and(ItemSpecification.hasItemStatus(itemStatus))
                        .and(ItemSpecification.hasLocation(location))
                        .and(ItemSpecification.hasItemDate(itemDate));

        return itemRepository.findAll(specification);
    }

    // Update an item (owner only)
    public Item updateItem(
            Long id,
            Item updatedItem,
            String userEmail,
            Long categoryId) {

        Item existingItem = getItemById(id);

        if (!existingItem.getUser().getEmail()
                .equalsIgnoreCase(userEmail)) {
            throw new ForbiddenOperationException(
                    "You are not authorized to update this item");
        }

        if (existingItem.getItemStatus() == ItemStatus.CLAIMED ||
                existingItem.getItemStatus() == ItemStatus.RETURNED) {
            throw new IllegalStateException(
                    "Cannot update a claimed or returned item");
        }

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Category not found"));

        validateItem(updatedItem);

        existingItem.setItemName(updatedItem.getItemName());
        existingItem.setDescription(updatedItem.getDescription());
        existingItem.setLocation(updatedItem.getLocation());
        existingItem.setItemDate(updatedItem.getItemDate());
        existingItem.setItemType(updatedItem.getItemType());
        existingItem.setCategory(category);

        // Update status only if the item is still LOST or FOUND
        if (existingItem.getItemType() == ItemType.LOST) {
            existingItem.setItemStatus(ItemStatus.LOST);
        } else {
            existingItem.setItemStatus(ItemStatus.FOUND);
        }

        return itemRepository.save(existingItem);
    }

    // Delete an item (owner only)
    public void deleteItem(Long id, String userEmail) {

        Item item = getItemById(id);

        if (!item.getUser().getEmail()
                .equalsIgnoreCase(userEmail)) {
            throw new ForbiddenOperationException(
                    "You are not authorized to delete this item");
        }

        if (item.getClaims() != null &&
                !item.getClaims().isEmpty()) {
            throw new IllegalStateException(
                    "Cannot delete an item with existing claims");
        }

        itemRepository.delete(item);
    }
}
