package com.amru.maintenanceasset.service;

import com.amru.maintenanceasset.repository.MaintenanceRequestRepository;
import com.amru.maintenanceasset.repository.MaintenanceHistoryRepository;
import com.amru.maintenanceasset.repository.AssetRepository;
import com.amru.maintenanceasset.repository.UserRepository;
import com.amru.maintenanceasset.entity.MaintenanceRequest;
import com.amru.maintenanceasset.entity.Asset;
import com.amru.maintenanceasset.entity.User;
import com.amru.maintenanceasset.entity.MaintenanceHistory;
import com.amru.maintenanceasset.dto.MaintenanceRequestResponse;
import com.amru.maintenanceasset.dto.MaintenanceRequestRequest;
import com.amru.maintenanceasset.dto.MaintenanceRequestStatusUpdateRequest;
import com.amru.maintenanceasset.dto.MaintenanceRequestAssignRequest;
import com.amru.maintenanceasset.dto.MaintenanceHistoryResponse;
import com.amru.maintenanceasset.exception.ResourceNotFoundException;
import com.amru.maintenanceasset.exception.BusinessRuleException;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.time.OffsetDateTime;
import java.util.stream.Collector;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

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

    // create new data
    @Transactional
    public MaintenanceRequestResponse createRequest(
            MaintenanceRequestRequest request
    ) {

        // 1. validate duplicate request code
        if (maintenanceRequestRepository.findByRequestCode(
                request.getRequestCode().trim()) != null){
            throw new BusinessRuleException(
                    "Request code already exist"
            );
        }

        // 2.  validate asset
        Asset asset = assetRepository.findById(request.getAssetId());

        // check asset not null
        if (asset == null) {

            throw new ResourceNotFoundException(
                    "Asset not found Id: " + request.getAssetId()
            );

        }

        // check asset retired status
        if ("RETIRED".equalsIgnoreCase(asset.getStatus())) {

            throw new BusinessRuleException(
                    "Cannot create maintenance request for retired asset"
            );

        }

        // check request maintenance active
        if (maintenanceRequestRepository.existsActiveRequestByAssetId(asset.getId())) {

            throw new BusinessRuleException(
                    "Asset already has an active maintenance request"
            );

        }

        // 3. validate requester
        User requester = userRepository.findById(request.getRequestedBy());

        if (requester == null) {

            throw new ResourceNotFoundException(
                    "User not found with Id: " + request.getRequestedBy()
            );

        }

        if (!Boolean.TRUE.equals(requester.getIsActive())){

            throw new BusinessRuleException(
                    "Inactive user cannot create maintenance asset"
            );

        }

        // 4. create maintenance request entity
        OffsetDateTime now = OffsetDateTime.now();

        MaintenanceRequest maintenanceRequest = new MaintenanceRequest();

        maintenanceRequest.setRequestCode(request.getRequestCode().trim());
        maintenanceRequest.setAsset(asset);
        maintenanceRequest.setRequestedBy(requester);
        maintenanceRequest.setTitle(request.getTitle().trim());
        maintenanceRequest.setDescription(request.getDescription().trim());

        String priority = request.getPriority()
                .trim()
                .toUpperCase();

        validatePriority(priority);

        maintenanceRequest.setPriority(priority);

        maintenanceRequest.setStatus("REQUESTED");
        maintenanceRequest.setRequestedAt(now);
        maintenanceRequest.setCreatedAt(now);
        maintenanceRequest.setUpdatedAt(now);

        // 5. save maintenance request
        maintenanceRequestRepository.persist(maintenanceRequest);

        // 6.  create initial maintenance history
        MaintenanceHistory history = new MaintenanceHistory();

        history.setMaintenance(maintenanceRequest);
        history.setChangedBy(requester);
        history.setOldStatus(null);
        history.setNewStatus("REQUESTED");
        history.setNote("Maintenance request created");
        history.setCreatedAt(now);

        maintenanceHistoryRepository.persist(history);

        // return response DTO
        return mapToResponse(maintenanceRequest);

    }

    // assign technician
    @Transactional
    public MaintenanceRequestResponse assignTechnician(
            Long requestId,
            MaintenanceRequestAssignRequest assignRequest
    ) {

        // 1. validate maintenance request
        MaintenanceRequest request = maintenanceRequestRepository.findById(requestId);

        if (request == null) {

            throw new ResourceNotFoundException(
                    "Maintenance request not found with ID: " + requestId
            );

        }

        // 2. validate user technician
        User technician = userRepository.findById(
                assignRequest.getTechnicianId()
        );

        if (technician == null) {

            throw new ResourceNotFoundException(
                    "Technician not found with ID: " + assignRequest.getTechnicianId()
            );

        }

        // 3. validate user technician active status
        if (!Boolean.TRUE.equals(technician.getIsActive())) {

            throw new BusinessRuleException(
                    "Inactive user cannot be assigned as technician"
            );

        }

        // 4. validate technician role
        if (technician.getRole() == null || !"TECHNICIAN".equals(technician.getRole().getName())) {

            throw new BusinessRuleException(
                    "Assigned user must be have TECHNICIAN role"
            );

        }

        // 5. validate maintenance request status
        if (!"APPROVED".equals(request.getStatus())) {

            throw new BusinessRuleException(
                    "Only APPROVED maintenance request can be assigned"
            );

        }

        // 6. assign technician
        OffsetDateTime now = OffsetDateTime.now();

        request.setAssignedTo(technician);
        request.setStatus("ASSIGNED");
        request.setUpdatedAt(now);

        return mapToResponse(request);

    }

    // update request status
    @Transactional
    public MaintenanceRequestResponse updateRequestStatus(
            Long requestId,
            MaintenanceRequestStatusUpdateRequest statusRequest
    ) {

        // 1. validate maintenance request
        MaintenanceRequest request = maintenanceRequestRepository.findById(requestId);

        if (request == null) {

            throw new ResourceNotFoundException(
                    "Maintenance request not found with ID: " + requestId
            );

        }

        // 2. validate user who changes the status
        User changeBy = userRepository.findById(
                statusRequest.getChangeBy()
        );

        if (changeBy == null) {

            throw new ResourceNotFoundException(
                    "User not found with ID: " + statusRequest.getChangeBy()
            );

        }

        if (!Boolean.TRUE.equals(changeBy.getIsActive())) {

            throw new BusinessRuleException(
                    "Inactive user cannot update maintenance request status"
            );

        }

        // 3. normalize new status
        String newStatus = statusRequest.getStatus()
                .trim()
                .toUpperCase();

        String oldStatus = request.getStatus();

        // 4. validate status transition
        if (!isValidateStatusTransition(oldStatus, newStatus)) {

            throw new BusinessRuleException(
                    "Invalid maintenance status transition: " + oldStatus + " -> " + newStatus
            );

        }

        // 5. update maintenance request
        OffsetDateTime now = OffsetDateTime.now();

        request.setStatus(newStatus);
        request.setUpdatedAt(now);

        if ("IN_PROGRESS".equals(newStatus)) {

            request.setUpdatedAt(now);

        }

        if ("COMPRETED".equals(newStatus)) {

            request.setCompletedAt(now);

        }

        // 6. create maintenance history
        MaintenanceHistory history = new MaintenanceHistory();

        history.setMaintenance(request);
        history.setChangedBy(changeBy);
        history.setOldStatus(oldStatus);
        history.setNewStatus(newStatus);
        history.setNote(statusRequest.getNote());
        history.setCreatedAt(now);

        maintenanceHistoryRepository.persist(history);

        // 7. return response
        return mapToResponse(request);
    }

    // get request history maintenance request
    @Transactional
    public List<MaintenanceHistoryResponse> getRequestHistory(Long requestId) {

        MaintenanceRequest request = maintenanceRequestRepository.findById(requestId);

        if (request == null) {

            throw new ResourceNotFoundException(
                    "Maintenance request not found with ID " + requestId
            );

        }

        return maintenanceHistoryRepository
                .findByMaintenanceId(requestId)
                .stream()
                .map(history -> {

                    MaintenanceHistoryResponse response = new MaintenanceHistoryResponse();

                    response.setId(history.getId());
                    response.setMaintenanceId(history.getMaintenance().getId());
                    response.setOldStatus(history.getOldStatus());
                    response.setNewStatus(history.getNewStatus());
                    response.setChangeBy(history.getChangedBy().getId());
                    response.setChangeByName(history.getChangedBy().getName());
                    response.setNote(history.getNote());
                    response.setCreatedAt(history.getCreatedAt());

                    return response;

                }).collect(Collectors.toList());

    }

    // mapper response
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

        response.setCreatedAt(request.getCreatedAt());
        response.setUpdatedAt(request.getUpdatedAt());

        return response;

    }

    // method validate priority
    private void validatePriority(String priority) {

        Set<String> allowedPriorities = Set.of(

                "LOW",
                "MEDIUM",
                "HIGH",
                "URGENT"

        );

        if (!allowedPriorities.contains(priority)) {

            throw new BusinessRuleException(
                    "Invalid maintenance priority: " + priority
            );

        }

    }

    // validate transition status
    private boolean isValidateStatusTransition(
            String oldStatus,
            String newStatus
    ) {

        return switch (oldStatus) {

            case "REQUESTED" -> "APPROVED".equals(newStatus)
                    || "CANCELLED".equals(newStatus);

            case "APPROVED" -> "CANCELLED".equals(newStatus);

            case "ASSIGNED" -> "IN_PROGRESS".equals(newStatus);

            case "IN_PROGRESS" -> "COMPLETED".equals(newStatus)
                    || "CANCELLED".equals(newStatus);

            default -> false;

        };

    }

}
