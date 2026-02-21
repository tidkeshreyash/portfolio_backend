package com.adminPanel.portfolio.controller;

import com.adminPanel.portfolio.dto.ApiResponse;
import com.adminPanel.portfolio.model.PortfolioResponse;
import com.adminPanel.portfolio.service.HeroSectionService;
import com.adminPanel.portfolio.service.PortfolioService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/portfolio")
public class PortfolioController {

    private final PortfolioService portfolioService;
    private final HeroSectionService heroSectionService;

    public PortfolioController(PortfolioService portfolioService,
                               HeroSectionService heroSectionService) {
        this.portfolioService = portfolioService;
        this.heroSectionService = heroSectionService;
    }

    @GetMapping("/{username}")
    public ResponseEntity<ApiResponse<PortfolioResponse>> getPortfolio(
            @PathVariable String username) {

        PortfolioResponse response =
                portfolioService.getPortfolio(username);

        return ResponseEntity.ok(
                ApiResponse.success("Portfolio fetched successfully", response)
        );
    }


    @GetMapping("/{username}/resume")
    public ResponseEntity<Resource> downloadResume(
            @PathVariable String username) {

        Resource resource = heroSectionService.downloadResume(username);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }
}
