package com.example.libraryapi.controller;

import com.example.libraryapi.model.Resource;
import com.example.libraryapi.model.ResourceType;
import com.example.libraryapi.service.ResourceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/resources")
@RequiredArgsConstructor
public class ResourceController {

    private final ResourceService resourceService;

    @PostMapping
    public ResponseEntity<Resource> create(@RequestBody Map<String, String> body) {
        Resource resource = resourceService.createResource(
                body.get("title"),
                ResourceType.valueOf(body.get("type")),
                Integer.parseInt(body.get("totalCopies"))
        );
        return ResponseEntity.status(201).body(resource);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Resource> getById(@PathVariable Long id) {
        return ResponseEntity.ok(resourceService.getById(id));
    }
}