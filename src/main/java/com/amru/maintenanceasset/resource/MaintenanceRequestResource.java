package com.amru.maintenanceasset.resource;

import com.amru.maintenanceasset.dto.MaintenanceRequestRequest;
import com.amru.maintenanceasset.dto.MaintenanceRequestResponse;
import com.amru.maintenanceasset.dto.MaintenanceRequestAssignRequest;
import com.amru.maintenanceasset.service.MaintenanceRequestService;

import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/api/maintenance-requests")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class MaintenanceRequestResource {

    @Inject
    MaintenanceRequestService maintenanceRequestService;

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

}
