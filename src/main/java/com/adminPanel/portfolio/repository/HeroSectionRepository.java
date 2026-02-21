package com.adminPanel.portfolio.repository;

import com.adminPanel.portfolio.model.HeroSection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface HeroSectionRepository
        extends JpaRepository<HeroSection, Long> {

    Optional<HeroSection> findByUserId(Long userId);

}
