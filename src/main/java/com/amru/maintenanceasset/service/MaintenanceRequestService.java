package com.amru.maintenanceasset.service;

import com.amru.maintenanceasset.repository.MaintenanceRequestRepository;
import com.amru.maintenanceasset.repository.MaintenanceHistoryRepository;
import com.amru.maintenanceasset.repository.AssetRepository;
import com.amru.maintenanceasset.repository.UserRepository;
import com.amru.maintenanceasset.entity.MaintenanceRequest;
import com.amru.maintenanceasset.dto.MaintenanceRequestResponse;
import com.amru.maintenanceasset.exception.ResourceNotFoundException;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.List;

@ApplicationScoped
public class MaintenanceRequestService {

    @Inject
    MaintenanceRequestRepository maintenanceRequestRepository;

    @Inject
    MaintenanceHistoryRepository maintenanceHistoryRepository;

    @Inject
    AssetRepository assetRepository;

    @Inject
    UserRepository userRepository;

    // get all data request
    public List<MaintenanceRequestResponse> getAllRequest() {

        return maintenanceRequestRepository.listAll()
                .stream()
                .map(this::mapToResponse)
                .toList();

    }

    // get data request by id
    public MaintenanceRequestResponse getRequestById(Long id) {

        MaintenanceRequest request = maintenanceRequestRepository.findById(id);

        if (request == null) {

            throw new ResourceNotFoundException(
                    "Maintenance request not found with ID: " + id
            );

        }

        return mapToResponse(request);

    }

    // mapper respone
    private MaintenanceRequestResponse mapToResponse(
            MaintenanceRequest request
    ) {

        MaintenanceRequestResponse response = new MaintenanceRequestResponse();

        response.setId(request.getId());
        response.setRequestCode(request.getRequestCode());

        response.setAssetId(request.getAsset().getId());
        response.setAssetCode(request.getAsset().getAssetCode());
        response.setAssetName(request.getAsset().getName());

        response.setRequestedBy(request.getRequestedBy().getId());
        response.setRequestedByName(request.getRequestedBy().getName());

        if (request.getAssignedTo() != null) {

            response.setAssignedTo(request.getAssignedTo().getId());
            response.setAssignedToName(request.getAssignedTo().getName());

        }

        response.setTitle(request.getTitle());
        response.setDescription(request.getDescription());
        response.setPriority(request.getPriority());
        response.setStatus(request.getStatus());

        response.setRequestedAt(request.getRequestedAt());
        response.setStartedAt(request.getStartedAt());
        response.setCompletedAt(request.getCompletedAt());

        response.setCost(request.getCost());
        response.setResolutionNote(request.getResolutionNote());

        return response;

    }

}
