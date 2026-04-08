package com.vibeapp.backend.dto.graphql;

public class GraphQLCrossedPathDto {

    private String encounterId;
    private String encounteredAt;
    private String locationHint;

    public GraphQLCrossedPathDto() {
    }

    public GraphQLCrossedPathDto(String encounterId, String encounteredAt, String locationHint) {
        this.encounterId = encounterId;
        this.encounteredAt = encounteredAt;
        this.locationHint = locationHint;
    }

    public String getEncounterId() {
        return encounterId;
    }

    public void setEncounterId(String encounterId) {
        this.encounterId = encounterId;
    }

    public String getEncounteredAt() {
        return encounteredAt;
    }

    public void setEncounteredAt(String encounteredAt) {
        this.encounteredAt = encounteredAt;
    }

    public String getLocationHint() {
        return locationHint;
    }

    public void setLocationHint(String locationHint) {
        this.locationHint = locationHint;
    }
}
