package com.example.libraryapi.service;

import com.example.libraryapi.model.Resource;
import com.example.libraryapi.model.ResourceType;
import com.example.libraryapi.repository.ResourceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor

public class ResourceService {
    private final ResourceRepository resourceRepository;

    public Resource createResource(String title, ResourceType type, int totalCopies) {
        Resource resource = new Resource();
        resource.setTitle(title);
        resource.setType(type);
        resource.setTotalCopies(totalCopies);
        resource.setAvailableCopies(totalCopies);
        return resourceRepository.save(resource);
    }

    public Resource getById(Long id) {
        return resourceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Resource not found: " + id));
    }

}
