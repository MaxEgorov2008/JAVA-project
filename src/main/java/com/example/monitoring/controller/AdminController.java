package com.example.monitoring.controller;

import com.example.monitoring.entity.AppEntity;
import com.example.monitoring.repository.AppRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/apps")
@RequiredArgsConstructor
public class AdminController {

    private final AppRepository appRepository;

    @PostMapping
    public ResponseEntity<AppEntity> addApp(@RequestBody AppEntity app) {
        if (app.getActive() == null) {
            app.setActive(true);
        }
        return ResponseEntity.ok(appRepository.save(app));
    }

    @GetMapping
    public ResponseEntity<List<AppEntity>> getAllApps() {
        return ResponseEntity.ok(appRepository.findAll());
    }
}
