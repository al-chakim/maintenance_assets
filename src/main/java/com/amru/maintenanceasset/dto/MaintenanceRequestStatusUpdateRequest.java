package com.amru.maintenanceasset.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class MaintenanceRequestStatusUpdateRequest {

    @NotBlank(message = "Status is required")
    @Size(max = 30, message = "Status must not exceed 30 characters")
    private String status;

    @Size(max = 500, message = "Note must not exceed 500 characters")
    private String note;

    @NotNull(message = "Change by user ID is required")
    @Positive(message = "Changed by user ID must be greater than zero")
    private Long changeBy;

    // getter and setter
    // status
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    // note
    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    // change by
    public Long getChangeBy() {
        return changeBy;
    }

    public void setChangeBy(Long changeBy) {
        this.changeBy = changeBy;
    }
}
