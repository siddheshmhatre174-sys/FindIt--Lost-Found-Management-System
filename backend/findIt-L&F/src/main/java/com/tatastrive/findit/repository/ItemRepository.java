package com.tatastrive.findit.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.tatastrive.findit.entity.Item;
import com.tatastrive.findit.enums.ItemStatus;
import com.tatastrive.findit.enums.ItemType;


public interface ItemRepository extends JpaRepository<Item, Long>,
        JpaSpecificationExecutor<Item> {

    List<Item> findByItemType(ItemType itemType);

    List<Item> findByItemStatus(ItemStatus itemStatus);

    List<Item> findByUserId(Long userId);

    List<Item> findByCategoryId(Long categoryId);

    List<Item> findByItemNameContainingIgnoreCase(String itemName);

    List<Item> findByItemTypeAndItemStatus(ItemType itemType, ItemStatus itemStatus);

    long countByItemType(ItemType itemType);

    long countByItemStatus(ItemStatus itemStatus);

    long countByUserIdAndItemStatus(Long userId, ItemStatus itemStatus);
}