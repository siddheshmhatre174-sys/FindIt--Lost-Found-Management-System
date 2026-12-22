package com.tatastrive.findit.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import jakarta.validation.Valid;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.tatastrive.findit.dto.ItemMatchResponse;
import com.tatastrive.findit.dto.ItemRequest;
import com.tatastrive.findit.dto.ItemResponse;
import com.tatastrive.findit.entity.Item;
import com.tatastrive.findit.enums.ItemStatus;
import com.tatastrive.findit.enums.ItemType;
import com.tatastrive.findit.service.ItemMatchingService;
import com.tatastrive.findit.service.ItemService;

@RestController
@RequestMapping("/api/items")
public class ItemController {

    private final ItemService itemService;
    private final ItemMatchingService itemMatchingService;

    public ItemController(ItemService itemService, ItemMatchingService itemMatchingService) {
        this.itemService = itemService;
        this.itemMatchingService = itemMatchingService;
    }

    // Convert ItemRequest DTO into Item entity
    private Item convertToEntity(ItemRequest request) {

        Item item = new Item();

        item.setItemName(request.getItemName());
        item.setDescription(request.getDescription());
        item.setLocation(request.getLocation());
        item.setItemDate(request.getItemDate());
        item.setItemType(request.getItemType());

        // Set uploaded image path
        item.setImagePath(request.getImagePath());

        return item;
    }

    // Convert Item entity into ItemResponse DTO
    private ItemResponse convertToResponse(Item item) {

        ItemResponse response = new ItemResponse();

        response.setId(item.getId());
        response.setItemName(item.getItemName());

        response.setCategoryId(item.getCategory().getId());
        response.setCategoryName(
                item.getCategory().getCategoryName());

        response.setDescription(item.getDescription());
        response.setLocation(item.getLocation());
        response.setItemDate(item.getItemDate());
        response.setImagePath(item.getImagePath());
        response.setItemType(item.getItemType());
        response.setItemStatus(item.getItemStatus());

        response.setUserId(item.getUser().getId());
        response.setReportedBy(item.getUser().getName());
        response.setCreatedAt(item.getCreatedAt());

        return response;
    }

    // 1. Report a lost or found item
    @PostMapping
    public ResponseEntity<ItemResponse> createItem(
            @Valid @RequestBody ItemRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        Item item = convertToEntity(request);

        Item savedItem = itemService.createItem(
                item,
                jwt.getSubject(),
                request.getCategoryId());

        return new ResponseEntity<>(
                convertToResponse(savedItem),
                HttpStatus.CREATED);
    }

    // 2. Get all items
    @GetMapping
    public ResponseEntity<List<ItemResponse>> getAllItems() {

        List<ItemResponse> items = itemService.getAllItems()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(items);
    }

    // 3. Get item by ID
    @GetMapping("/{id}")
    public ResponseEntity<ItemResponse> getItemById(
            @PathVariable Long id) {

        Item item = itemService.getItemById(id);

        return ResponseEntity.ok(
                convertToResponse(item));
    }

    // 4. Get lost items
    @GetMapping("/lost")
    public ResponseEntity<List<ItemResponse>> getLostItems() {

        List<ItemResponse> items = itemService.getLostItems()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(items);
    }

    // 5. Get found items
    @GetMapping("/found")
    public ResponseEntity<List<ItemResponse>> getFoundItems() {

        List<ItemResponse> items = itemService.getFoundItems()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(items);
    }

    // 6. Get items reported by logged-in user
    @GetMapping("/my-items")
    public ResponseEntity<List<ItemResponse>> getMyItems(
            @AuthenticationPrincipal Jwt jwt) {

        List<ItemResponse> items =
                itemService.getItemsByUser(jwt.getSubject())
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(items);
    }

    // 7. Advanced item filtering
    @GetMapping("/filter")
    public ResponseEntity<List<ItemResponse>> filterItems(

            @RequestParam(required = false) String itemName,

            @RequestParam(required = false) Long categoryId,

            @RequestParam(required = false) ItemType itemType,

            @RequestParam(required = false) ItemStatus itemStatus,

            @RequestParam(required = false) String location,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate itemDate) {

        List<ItemResponse> items = itemService.filterItems(
                itemName,
                categoryId,
                itemType,
                itemStatus,
                location,
                itemDate)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(items);
    }

    // Find opposite-type LOST/FOUND candidate matches for an item
    @GetMapping("/{id}/matches")
    public ResponseEntity<List<ItemMatchResponse>> findMatches(@PathVariable Long id) {
        return ResponseEntity.ok(itemMatchingService.findMatches(id));
    }

    // 9. Update an item (owner only)
    @PutMapping("/{id}")
    public ResponseEntity<ItemResponse> updateItem(
            @PathVariable Long id,
            @Valid @RequestBody ItemRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        Item updatedItem = itemService.updateItem(
                id,
                convertToEntity(request),
                jwt.getSubject(),
                request.getCategoryId());

        return ResponseEntity.ok(
                convertToResponse(updatedItem));
    }

    // 10. Delete an item (owner only)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteItem(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {

        itemService.deleteItem(id, jwt.getSubject());

        return ResponseEntity.noContent().build();
    }
}




