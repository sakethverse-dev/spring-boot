package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.service.DeveloperService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RequestMapping("/api/v1/developers")
@RestController
public class DeveloperController {

    private final DeveloperService developerService;

    public DeveloperController(DeveloperService developerService) {
        this.developerService = developerService;
    }

    @GetMapping
    public ResponseEntity<List<DeveloperResponse>> getDevelopers() {
        List<DeveloperResponse> allDevelopers = developerService.getAllDevelopers();

        if (allDevelopers == null || allDevelopers.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(allDevelopers);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DeveloperResponse> getDeveloperById(@PathVariable Long id) {
        Optional<DeveloperResponse> developer = developerService.getDeveloperById(id);

        if (developer.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(developer.get());
    }

    @GetMapping("/search")
    public ResponseEntity<List<DeveloperResponse>> getDeveloperBySkill(@RequestParam String skill) {
        List<DeveloperResponse> developers = developerService.getDevelopersBySkill(skill);

        if (developers == null || developers.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(developers);
    }

    @PostMapping
    public ResponseEntity<DeveloperResponse> createDeveloper(
            @Valid @RequestBody CreateDeveloperRequestDTO createDeveloperRequestDTO) {
        DeveloperResponse response = developerService.createDeveloper(createDeveloperRequestDTO);

        if (response == null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DeveloperResponse> updateDeveloper(
            @PathVariable Long id,
            @Valid @RequestBody UpdateDeveloperRequestDTO updateDeveloperRequestDTO) {
        if (!developerService.developerExists(id)) {
            return ResponseEntity.notFound().build();
        }

        DeveloperResponse response = developerService.updateDeveloper(id, updateDeveloperRequestDTO);
        if (response == null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<DeveloperResponse> patchDeveloper(
            @PathVariable Long id,
            @Valid @RequestBody PatchDeveloperRequestDTO patchDeveloperRequestDTO) {
        if (!developerService.developerExists(id)) {
            return ResponseEntity.notFound().build();
        }

        DeveloperResponse response = developerService.patchDeveloper(id, patchDeveloperRequestDTO);
        if (response == null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        return ResponseEntity.ok(response);
    }

}
