package com.tatastrive.findit.service;

import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tatastrive.findit.dto.ItemMatchResponse;
import com.tatastrive.findit.entity.Item;
import com.tatastrive.findit.enums.ItemStatus;
import com.tatastrive.findit.enums.ItemType;
import com.tatastrive.findit.exception.ResourceNotFoundException;
import com.tatastrive.findit.repository.ItemRepository;

@Service
@Transactional(readOnly = true)
public class ItemMatchingService {
    private final ItemRepository itemRepository;

    public ItemMatchingService(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    public List<ItemMatchResponse> findMatches(Long itemId) {
        Item source = itemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found with ID: " + itemId));

        if (source.getItemType() == null || source.getItemStatus() == ItemStatus.CLAIMED
                || source.getItemStatus() == ItemStatus.RETURNED) {
            throw new IllegalStateException("Matching is unavailable for claimed or returned items.");
        }

        ItemType oppositeType;
        ItemStatus oppositeStatus;
        if (source.getItemType() == ItemType.LOST && source.getItemStatus() == ItemStatus.LOST) {
            oppositeType = ItemType.FOUND;
            oppositeStatus = ItemStatus.FOUND;
        } else if (source.getItemType() == ItemType.FOUND && source.getItemStatus() == ItemStatus.FOUND) {
            oppositeType = ItemType.LOST;
            oppositeStatus = ItemStatus.LOST;
        } else {
            throw new IllegalStateException("Item type and status are not eligible for matching.");
        }

        List<ItemMatchResponse> results = new ArrayList<>();
        for (Item candidate : itemRepository.findByItemTypeAndItemStatus(oppositeType, oppositeStatus)) {
            if (!candidate.getId().equals(source.getId())) {
                ItemMatchResponse match = calculate(source, candidate);
                if (match.getMatchPercentage() > 0) results.add(match);
            }
        }
        results.sort(Comparator.comparingDouble(ItemMatchResponse::getMatchPercentage).reversed());
        return results;
    }

    private ItemMatchResponse calculate(Item source, Item candidate) {
        double score = 0;
        List<String> reasons = new ArrayList<>();
        double name = similarity(source.getItemName(), candidate.getItemName());
        score += name * 35;
        if (name > 0) reasons.add("Similar item names");

        if (source.getCategory() != null && candidate.getCategory() != null
                && source.getCategory().getId().equals(candidate.getCategory().getId())) {
            score += 25;
            reasons.add("Same item category");
        }

        double description = similarity(source.getDescription(), candidate.getDescription());
        score += description * 20;
        if (description > 0) reasons.add("Similar item descriptions");

        double location = similarity(source.getLocation(), candidate.getLocation());
        score += location * 15;
        if (location > 0) reasons.add("Similar reported locations");

        if (source.getItemDate() != null && candidate.getItemDate() != null) {
            long days = Math.abs(ChronoUnit.DAYS.between(source.getItemDate(), candidate.getItemDate()));
            if (days <= 7) { score += 5; reasons.add("Reported within 7 days"); }
            else if (days <= 15) { score += 3; reasons.add("Reported within 15 days"); }
            else if (days <= 30) { score += 1; reasons.add("Reported within 30 days"); }
        }

        score = Math.round(score * 100.0) / 100.0;
        return new ItemMatchResponse(candidate.getId(), candidate.getItemName(),
                candidate.getCategory() == null ? null : candidate.getCategory().getId(),
                candidate.getCategory() == null ? null : candidate.getCategory().getCategoryName(),
                candidate.getDescription(), candidate.getLocation(), candidate.getItemDate(),
                candidate.getImagePath(), candidate.getItemType(), candidate.getItemStatus(), score, reasons);
    }

    private double similarity(String first, String second) {
        Set<String> a = tokens(first);
        Set<String> b = tokens(second);
        if (a.isEmpty() || b.isEmpty()) return 0;
        Set<String> intersection = new HashSet<>(a);
        intersection.retainAll(b);
        Set<String> union = new HashSet<>(a);
        union.addAll(b);
        return (double) intersection.size() / union.size();
    }

    private Set<String> tokens(String value) {
        if (value == null || value.isBlank()) return Set.of();
        return java.util.Arrays.stream(value.toLowerCase(Locale.ROOT)
                .replaceAll("[^\\p{L}\\p{N}\\s]", " ").trim().split("\\s+"))
                .filter(token -> !token.isBlank()).collect(Collectors.toSet());
    }
}
