package com.amru.maintenanceasset.repository;

import com.amru.maintenanceasset.entity.MaintenanceHistory;
import jakarta.enterprise.context.ApplicationScoped;
import io.quarkus.hibernate.orm.panache.PanacheRepository;

import java.util.List;

@ApplicationScoped
public class MaintenanceHistoryRepository implements PanacheRepository<MaintenanceHistory>{

    // find history by maintenance request id
    public List<MaintenanceHistory> findByMaintenanceId(Long maintenanceId) {

        return find(
                "maintenance.id = ?1 order by createdAt asc",
                maintenanceId
        ).list();

    }

    // find history by user who changed the status
    public List<MaintenanceHistory> findByChangedById(Long userId) {

        return find("changeBy.id", userId)
                .list();

    }

}
