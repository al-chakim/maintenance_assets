package com.amru.maintenanceasset.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class MaintenanceRequestStatusUpdateRequest {

    @NotBlank(message = "Status is required")
    @Size(max = 30, message = "Status must not exceed 30 characters")
    private String status;

    @Size(max = 500, message = "Note must not exceed 500 characters")
    private String note;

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
}
