package com.amru.maintenanceasset.resource;

import com.amru.maintenanceasset.dto.*;
import com.amru.maintenanceasset.service.MaintenanceRequestService;

import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/api/maintenance-requests")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class MaintenanceRequestResource {

    @Inject
    MaintenanceRequestService maintenanceRequestService;

    // method for get all data
    @GET
    public Response getAllRequest() {

        List<MaintenanceRequestResponse> response = maintenanceRequestService.getAllRequest();

        return Response.ok(response).build();

    }

    // method for get by id
    @GET
    @Path("/{id}")
    public Response getRequestById(@PathParam("id") Long id) {

        MaintenanceRequestResponse response = maintenanceRequestService.getRequestById(id);

        return Response.ok(response).build();

    }

    // method for get history maintenance
    @GET
    @Path("/{id}/history")
    public Response getRequestHistory(@PathParam("id") Long id) {

        List<MaintenanceHistoryResponse> response = maintenanceRequestService.getRequestHistory(id);

        return Response.ok(response).build();

    }

    // method for create new data
    @POST
    public Response createRequest(@Valid MaintenanceRequestRequest request) {

        MaintenanceRequestResponse response = maintenanceRequestService.createRequest(request);

        return Response.status(Response.Status.CREATED)
                .entity(response)
                .build();

    }

    // method for assignment
    @PUT
    @Path("/{id}/assign")
    public Response assignTechnician(
            @PathParam("id") Long id,
            @Valid MaintenanceRequestAssignRequest request
    ) {

        MaintenanceRequestResponse response = maintenanceRequestService.assignTechnician(id, request);

        return Response.ok(response).build();

    }

    // method update request status
    @PATCH
    @Path("/{id}/status")
    public Response updateRequestStatus(
            @PathParam("id") Long id,
            @Valid MaintenanceRequestStatusUpdateRequest request
    ) {

        MaintenanceRequestResponse response = maintenanceRequestService.updateRequestStatus(id, request);

        return Response.ok(response).build();

    }

}
