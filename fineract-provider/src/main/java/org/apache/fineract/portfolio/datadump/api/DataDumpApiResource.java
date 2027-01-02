/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements. See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership. The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License. You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 */
package org.apache.fineract.portfolio.datadump.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.io.File;
import java.util.List;
import org.apache.fineract.infrastructure.core.serialization.DefaultToApiJsonSerializer;
import org.apache.fineract.infrastructure.core.exception.PlatformDataIntegrityException;
import org.apache.fineract.infrastructure.core.service.ThreadLocalContextUtil;
import org.apache.fineract.infrastructure.security.service.PlatformSecurityContext;
import org.apache.fineract.portfolio.datadump.data.DataDumpFileData;
import org.apache.fineract.portfolio.datadump.data.DownloadData;
import org.apache.fineract.portfolio.datadump.service.DataDumpReadPlatformService;
import org.apache.fineract.portfolio.datadump.service.DataDumpWritePlatformService;
import org.springframework.stereotype.Component;

@Path("/v1/datadump")
@Component
@Tag(name = "Data dump", description = "Tenant database backup operations")
public class DataDumpApiResource {

    private static final String ADMIN_PERMISSION = "ALL_FUNCTIONS";

    private final PlatformSecurityContext context;
    private final DataDumpWritePlatformService writeService;
    private final DataDumpReadPlatformService readService;
    private final DefaultToApiJsonSerializer<DownloadData> serializer;

    public DataDumpApiResource(final PlatformSecurityContext context, final DataDumpWritePlatformService writeService,
            final DataDumpReadPlatformService readService,
            final DefaultToApiJsonSerializer<DownloadData> serializer) {
        this.context = context;
        this.writeService = writeService;
        this.readService = readService;
        this.serializer = serializer;
    }

    @POST
    @Path("createdump/{tenantId}")
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Create a tenant database dump")
    public String createDump(@PathParam("tenantId") final String tenantId) {
        context.authenticatedUser().validateHasPermissionTo(ADMIN_PERMISSION);
        if (ThreadLocalContextUtil.getTenant() == null || !tenantId.equals(ThreadLocalContextUtil.getTenant().getTenantIdentifier())) {
            throw new PlatformDataIntegrityException("error.msg.datadump.tenant.mismatch",
                    "The requested tenant does not match the authenticated tenant.");
        }
        return serializer.serialize(new DownloadData(writeService.createDump()));
    }

    @GET
    @Path("listdump/{tenantId}")
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "List tenant database dumps")
    public List<DataDumpFileData> listDumps(@PathParam("tenantId") final String tenantId) {
        context.authenticatedUser().validateHasPermissionTo(ADMIN_PERMISSION);
        if (ThreadLocalContextUtil.getTenant() == null || !tenantId.equals(ThreadLocalContextUtil.getTenant().getTenantIdentifier())) {
            throw new PlatformDataIntegrityException("error.msg.datadump.tenant.mismatch",
                    "The requested tenant does not match the authenticated tenant.");
        }
        return readService.getDumpFiles();
    }

    @GET
    @Path("downloaddump/{fileName}")
    @Produces(MediaType.APPLICATION_OCTET_STREAM)
    @Operation(summary = "Download a tenant database dump")
    public Response downloadDump(@PathParam("fileName") final String fileName) {
        context.authenticatedUser().validateHasPermissionTo(ADMIN_PERMISSION);
        final File file = readService.getDumpFile(fileName);
        final String contentType =
                fileName.endsWith(".gz") || fileName.endsWith(".gzip") ? "application/gzip" : "application/sql";
        return Response.ok(file).type(contentType).header("Content-Disposition", "attachment; filename=\"" + file.getName() + "\"")
                .header("Content-Length", file.length()).build();
    }
}
