package com.adminPanel.portfolio.controller;

import com.adminPanel.portfolio.dto.ApiResponse;
import com.adminPanel.portfolio.dto.HeroSectionDto;
import com.adminPanel.portfolio.service.HeroSectionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/hero")
@PreAuthorize("hasRole('ADMIN')")
public class AdminHeroController {

    private final HeroSectionService heroService;

    public AdminHeroController(HeroSectionService heroService) {
        this.heroService = heroService;
    }

    @PutMapping("/{username}")
    public ResponseEntity<ApiResponse<Void>> updateHero(
            @PathVariable String username,
            @RequestBody @Valid HeroSectionDto dto) {

        heroService.updateHero(username, dto);

        return ResponseEntity.ok(
                ApiResponse.success("Hero section updated successfully", null)
        );
    }


    @PostMapping("/{username}/resume")
    public ResponseEntity<ApiResponse<Void>> uploadResume(
            @PathVariable String username,
            @RequestParam("file") MultipartFile file) {

        heroService.uploadResume(username, file);

        return ResponseEntity.ok(
                ApiResponse.success("Resume uploaded successfully", null)
        );
    }

}

