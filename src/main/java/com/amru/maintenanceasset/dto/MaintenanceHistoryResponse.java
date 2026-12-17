package com.amru.maintenanceasset.dto;

import java.time.OffsetDateTime;

public class MaintenanceHistoryResponse {

    private Long id;
    private Long maintenanceId;
    private String oldStatus;
    private String newStatus;
    private Long changeBy;
    private String changeByName;
    private String note;
    private OffsetDateTime createdAt;

    // getter and setter
    // id
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    // maintenance id
    public Long getMaintenanceId() {
        return maintenanceId;
    }

    public void setMaintenanceId(Long maintenanceId) {
        this.maintenanceId = maintenanceId;
    }

    // old status
    public String getOldStatus() {
        return oldStatus;
    }

    public void setOldStatus(String oldStatus) {
        this.oldStatus = oldStatus;
    }

    // new status
    public String getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(String newStatus) {
        this.newStatus = newStatus;
    }

    // change by
    public Long getChangeBy() {
        return changeBy;
    }

    public void setChangeBy(Long changeBy) {
        this.changeBy = changeBy;
    }

    // change by name
    public String getChangeByName() {
        return changeByName;
    }

    public void setChangeByName(String changeByName) {
        this.changeByName = changeByName;
    }

    // note
    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    // created at
    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }

}
