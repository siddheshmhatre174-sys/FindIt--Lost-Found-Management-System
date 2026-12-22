package com.tatastrive.findit.specification;

import java.time.LocalDate;

import org.springframework.data.jpa.domain.Specification;

import com.tatastrive.findit.entity.Item;
import com.tatastrive.findit.enums.ItemStatus;
import com.tatastrive.findit.enums.ItemType;

public class ItemSpecification {

    private ItemSpecification() {
    }

    // Filter by item name (partial match)
    public static Specification<Item> hasItemName(String itemName) {
        return (root, query, criteriaBuilder) -> {

            if (itemName == null || itemName.trim().isEmpty()) {
                return null;
            }

            return criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("itemName")),
                    "%" + itemName.trim().toLowerCase() + "%"
            );
        };
    }

    // Filter by category ID
    public static Specification<Item> hasCategoryId(Long categoryId) {
        return (root, query, criteriaBuilder) -> {

            if (categoryId == null) {
                return null;
            }

            return criteriaBuilder.equal(
                    root.get("category").get("id"),
                    categoryId
            );
        };
    }

    // Filter by item type (LOST / FOUND)
    public static Specification<Item> hasItemType(ItemType itemType) {
        return (root, query, criteriaBuilder) -> {

            if (itemType == null) {
                return null;
            }

            return criteriaBuilder.equal(
                    root.get("itemType"),
                    itemType
            );
        };
    }

    // Filter by item status
    public static Specification<Item> hasItemStatus(ItemStatus itemStatus) {
        return (root, query, criteriaBuilder) -> {

            if (itemStatus == null) {
                return null;
            }

            return criteriaBuilder.equal(
                    root.get("itemStatus"),
                    itemStatus
            );
        };
    }

    // Filter by location (partial match)
    public static Specification<Item> hasLocation(String location) {
        return (root, query, criteriaBuilder) -> {

            if (location == null || location.trim().isEmpty()) {
                return null;
            }

            return criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("location")),
                    "%" + location.trim().toLowerCase() + "%"
            );
        };
    }

    // Filter by item date
    public static Specification<Item> hasItemDate(LocalDate itemDate) {
        return (root, query, criteriaBuilder) -> {

            if (itemDate == null) {
                return null;
            }

            return criteriaBuilder.equal(
                    root.get("itemDate"),
                    itemDate
            );
        };
    }
}
