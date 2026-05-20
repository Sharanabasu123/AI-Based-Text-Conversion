package com.smartconverter.model;

import java.util.List;

public class Slide {
    private String title;
    private List<String> bulletPoints;

    public Slide(String title, List<String> bulletPoints) {
        this.title = title;
        this.bulletPoints = bulletPoints;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public List<String> getBulletPoints() {
        return bulletPoints;
    }

    public void setBulletPoints(List<String> bulletPoints) {
        this.bulletPoints = bulletPoints;
    }
}
