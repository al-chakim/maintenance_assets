package com.amru.maintenanceasset.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class MaintenanceRequestAssignRequest {

    @NotNull(message = "Technician ID is required")
    @Positive(message = "Technician ID must be greater than zero")
    private Long technicianId;

    public Long getTechnicianId() {
        return technicianId;
    }

    public void setTechnicianId(Long technicianId) {
        this.technicianId = technicianId;
    }
}
