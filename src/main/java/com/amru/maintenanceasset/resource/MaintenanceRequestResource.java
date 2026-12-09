package com.amru.maintenanceasset.resource;

import com.amru.maintenanceasset.dto.MaintenanceRequestRequest;
import com.amru.maintenanceasset.dto.MaintenanceRequestResponse;
import com.amru.maintenanceasset.service.MaintenanceRequestService;

import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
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

}
