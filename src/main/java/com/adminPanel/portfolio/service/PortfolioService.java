package com.adminPanel.portfolio.service;

import com.adminPanel.portfolio.dto.HeroSectionDto;
import com.adminPanel.portfolio.model.PortfolioResponse;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class PortfolioService {

    private final HeroSectionService heroService;

    public PortfolioService(HeroSectionService heroService) {
        this.heroService = heroService;
    }

    @Cacheable(
            value = "portfolio",
            key = "#username"
    )
    public PortfolioResponse getPortfolio(String username) {
        System.out.println("🔥 DB HIT for portfolio");
        PortfolioResponse response = new PortfolioResponse();

        HeroSectionDto heroDto =
                heroService.getHeroByUsername(username);

        response.setHero(heroDto);

        return response;
    }
}
