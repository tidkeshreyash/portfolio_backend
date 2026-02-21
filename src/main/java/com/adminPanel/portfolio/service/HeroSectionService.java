package com.adminPanel.portfolio.service;


import com.adminPanel.portfolio.dto.HeroSectionDto;
import com.adminPanel.portfolio.exception.BadRequestException;
import com.adminPanel.portfolio.exception.ResourceNotFoundException;
import com.adminPanel.portfolio.model.HeroSection;
import com.adminPanel.portfolio.model.User;
import com.adminPanel.portfolio.repository.HeroSectionRepository;
import com.adminPanel.portfolio.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@Service
public class HeroSectionService {

    private final HeroSectionRepository heroRepository;
    private final FileStorageService fileStorageService;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    public HeroSectionService(HeroSectionRepository heroRepository,
                              UserRepository userRepository,
                              ObjectMapper objectMapper,
                              FileStorageService fileStorageService) {
        this.heroRepository = heroRepository;
        this.userRepository = userRepository;
        this.objectMapper = objectMapper;
        this.fileStorageService = fileStorageService;
    }

    public HeroSectionDto getHeroByUsername(String username) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        HeroSection hero = heroRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Hero not found"));

        try {
            List<String> titles = objectMapper.readValue(
                    hero.getTitles(),
                    new TypeReference<List<String>>() {});

            HeroSectionDto dto = new HeroSectionDto();
            dto.setGreetingText(hero.getGreetingText());
            dto.setDisplayName(hero.getDisplayName());
            dto.setSummary(hero.getSummary());
            dto.setTitles(titles);
            dto.setHasResume(hero.getResumeFileName() != null);

            return dto;

        } catch (Exception e) {
            throw new RuntimeException("JSON parse error", e);
        }
    }

    @CacheEvict(
            value = "portfolio",
            key = "#username"
    )
    @Transactional
    public void updateHero(String username, HeroSectionDto dto) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        HeroSection hero = heroRepository
                .findByUserId(user.getId())
                .orElseGet(() -> {
                    HeroSection newHero = new HeroSection();
                    newHero.setUser(user);
                    return newHero;
                });

        hero.setGreetingText(dto.getGreetingText());
        hero.setDisplayName(dto.getDisplayName());
        hero.setSummary(dto.getSummary());

        String titlesJson =
                objectMapper.writeValueAsString(dto.getTitles());

        hero.setTitles(titlesJson);

        heroRepository.save(hero);
    }


    @CacheEvict(
            value = "portfolio",
            key = "#username"
    )
    @Transactional
    public void uploadResume(String username, MultipartFile file) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        HeroSection hero = heroRepository.findByUserId(user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Hero section not found"));

        String fileName = fileStorageService.storeResume(file);

        hero.setResumeFileName(fileName);
    }

    public Resource downloadResume(String username) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        HeroSection hero = heroRepository.findByUserId(user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Hero section not found"));

        return fileStorageService.loadResume(hero.getResumeFileName());
    }



}

