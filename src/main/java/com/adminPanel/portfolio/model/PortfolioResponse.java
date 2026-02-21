package com.adminPanel.portfolio.model;

import com.adminPanel.portfolio.dto.HeroSectionDto;

public class PortfolioResponse {

    private HeroSectionDto hero;

    public HeroSectionDto getHero() {
        return hero;
    }

    public void setHero(HeroSectionDto hero) {
        this.hero = hero;
    }
}
