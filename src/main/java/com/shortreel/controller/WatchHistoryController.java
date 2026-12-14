package com.shortreel.controller;

import com.shortreel.dto.AddWatchHistoryItemDto;
import com.shortreel.dto.MovieHistoryDto;
import com.shortreel.dto.WatchHistoryServerListDto;
import com.shortreel.service.WatchHistoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Both paths and both HTTP methods confirmed from the researched client's
 * own Retrofit service-interface annotations (not guessed from path wording):
 *  - POST /quint/behavior/app/addWatchHistory
 *  - GET  /quint/behavior/app/findBatchWatchHistory
 */
@RestController
public class WatchHistoryController {

    private final WatchHistoryService service;

    public WatchHistoryController(WatchHistoryService service) {
        this.service = service;
    }

    @PostMapping("/quint/behavior/app/addWatchHistory")
    public ResponseEntity<Void> addWatchHistory(@RequestParam Long userId,
                                                 @RequestBody List<AddWatchHistoryItemDto> items) {
        service.addBatch(userId, items);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/quint/behavior/app/findBatchWatchHistory")
    public WatchHistoryServerListDto findBatchWatchHistory(@RequestParam Long userId) {
        List<MovieHistoryDto> history = service.findAll(userId);
        return new WatchHistoryServerListDto(history);
    }
}
