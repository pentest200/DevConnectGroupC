package com.devconnect.DevConnect.dto.project;

/**
 * Small summary of a developer used inside project responses (avoids nesting the full entity).
 */
public class DeveloperSummaryResponse {

    // 
    private Long id;

    // 
    private String name;

    public DeveloperSummaryResponse() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

}
