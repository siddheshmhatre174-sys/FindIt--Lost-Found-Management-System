package com.tatastrive.findit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.tatastrive.findit.dto.ItemMatchResponse;
import com.tatastrive.findit.entity.Category;
import com.tatastrive.findit.entity.Item;
import com.tatastrive.findit.enums.ItemStatus;
import com.tatastrive.findit.enums.ItemType;
import com.tatastrive.findit.repository.ItemRepository;
import com.tatastrive.findit.service.ItemMatchingService;

@ExtendWith(MockitoExtension.class)
class ItemMatchingServiceTest {
    @Mock private ItemRepository itemRepository;
    private ItemMatchingService service;

    @BeforeEach
    void setUp() { service = new ItemMatchingService(itemRepository); }

    @Test
    void returnsOppositeTypeCandidatesSortedByScore() {
        Category category = new Category();
        category.setId(1L);
        category.setCategoryName("Electronics");

        Item lost = item(1L, "Black Samsung phone", "black phone with cracked screen",
                "Pune station", ItemType.LOST, ItemStatus.LOST, category);
        Item found = item(2L, "Samsung black phone", "black phone cracked screen",
                "Pune station", ItemType.FOUND, ItemStatus.FOUND, category);

        when(itemRepository.findById(1L)).thenReturn(Optional.of(lost));
        when(itemRepository.findByItemTypeAndItemStatus(ItemType.FOUND, ItemStatus.FOUND))
                .thenReturn(List.of(found));

        List<ItemMatchResponse> results = service.findMatches(1L);

        assertEquals(1, results.size());
        assertEquals(2L, results.get(0).getItemId());
        assertEquals(96.0, results.get(0).getMatchPercentage(), 0.001);
    }

    @Test
    void rejectsClaimedItems() {
        Item claimed = item(3L, "Phone", "Phone", "Pune", ItemType.FOUND,
                ItemStatus.CLAIMED, null);
        when(itemRepository.findById(3L)).thenReturn(Optional.of(claimed));
        assertThrows(IllegalStateException.class, () -> service.findMatches(3L));
    }

    private Item item(Long id, String name, String description, String location,
            ItemType type, ItemStatus status, Category category) {
        Item item = new Item();
        item.setId(id);
        item.setItemName(name);
        item.setDescription(description);
        item.setLocation(location);
        item.setItemDate(LocalDate.of(2026, 12, 1));
        item.setItemType(type);
        item.setItemStatus(status);
        item.setCategory(category);
        return item;
    }
}
