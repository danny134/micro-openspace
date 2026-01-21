package com.openspace.manager.controller;

import com.openspace.manager.dto.DeskRequest;
import com.openspace.manager.dto.DeskResponse;
import com.openspace.manager.service.DeskService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/desks")
@RequiredArgsConstructor
public class DeskController {

    private final DeskService deskService;

    @GetMapping
    public ResponseEntity<List<DeskResponse>> getAllDesks() {
        return ResponseEntity.ok(deskService.getAllDesks());
    }

    @PostMapping
    public ResponseEntity<DeskResponse> createDesk(@RequestBody DeskRequest request) {
        return ResponseEntity.ok(deskService.createDesk(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DeskResponse> updateDesk(@PathVariable Long id, @RequestBody DeskRequest request) {
        return ResponseEntity.ok(deskService.updateDesk(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDesk(@PathVariable Long id) {
        deskService.deleteDesk(id);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/floor/{floorId}")
    public ResponseEntity<List<DeskResponse>> getDesksByFloor(@PathVariable Long floorId) {
        return ResponseEntity.ok(deskService.getDesksByFloor(floorId));
    }
}
