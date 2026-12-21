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
package org.apache.fineract.portfolio.datadump.service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DateTimeException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;
import org.apache.fineract.infrastructure.core.domain.FineractPlatformTenant;
import org.apache.fineract.infrastructure.core.exception.PlatformInternalServerException;
import org.apache.fineract.infrastructure.core.service.ThreadLocalContextUtil;
import org.apache.fineract.portfolio.datadump.data.DataDumpFileData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class DataDumpReadPlatformServiceImpl implements DataDumpReadPlatformService {

    private static final String DUMP_EXTENSION = ".gzip";
    private static final DateTimeFormatter DISPLAY_DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("d MMMM yyyy HH:mm", Locale.ENGLISH);

    private final Path dumpDirectory;

    @Autowired
    public DataDumpReadPlatformServiceImpl(@Value("${fineract.datadump.directory}") final String dumpDirectory) {
        this.dumpDirectory = Path.of(dumpDirectory).toAbsolutePath().normalize();
    }

    @Override
    public File getDumpFile(final String fileName) {
        // Resolve inside the current tenant's own directory, so other tenants' dumps are unreachable.
        final Path path = safePath(fileName);
        if (!Files.isRegularFile(path)) {
            throw new PlatformInternalServerException("error.msg.datadump.file.not.found", "The requested database dump does not exist.");
        }
        return path.toFile();
    }

    @Override
    public List<DataDumpFileData> getDumpFiles() {
        final FineractPlatformTenant tenant = ThreadLocalContextUtil.getTenant();
        if (tenant == null) {
            throw new PlatformInternalServerException("error.msg.datadump.tenant.missing", "The tenant database is not available.");
        }
        final Path tenantDirectory = tenantDumpDirectory(tenant);
        if (!Files.isDirectory(tenantDirectory)) {
            return List.of();
        }
        final ZoneId zone = tenantZone(tenant);
        try (Stream<Path> files = Files.list(tenantDirectory)) {
            return files.filter(Files::isRegularFile).filter(path -> path.getFileName().toString().endsWith(DUMP_EXTENSION))
                    .sorted(Comparator.comparing(this::lastModified, Comparator.reverseOrder()))
                    .map(path -> {
                        final Instant modified = lastModified(path);
                        final String createdOn = formatDateTime(modified, zone);
                        return new DataDumpFileData(path.getFileName().toString(), createdOn,
                                formatDisplayDateTime(modified, zone));
                    }).toList();
        } catch (final IOException e) {
            throw new PlatformInternalServerException("error.msg.datadump.list.failed", "Unable to list tenant database dumps.");
        }
    }

    private Path safePath(final String fileName) {
        if (fileName == null || fileName.isBlank() || !fileName.matches("[A-Za-z0-9._-]+")) {
            throw new PlatformInternalServerException("error.msg.datadump.invalid.filename", "The dump filename is invalid.");
        }
        final FineractPlatformTenant tenant = ThreadLocalContextUtil.getTenant();
        if (tenant == null) {
            throw new PlatformInternalServerException("error.msg.datadump.tenant.missing", "The tenant database is not available.");
        }
        final Path tenantDirectory = tenantDumpDirectory(tenant);
        final Path path = tenantDirectory.resolve(fileName).normalize();
        if (!path.startsWith(tenantDirectory)) {
            throw new PlatformInternalServerException("error.msg.datadump.invalid.filename", "The dump filename is invalid.");
        }
        return path;
    }

    private Path tenantDumpDirectory(final FineractPlatformTenant tenant) {
        final Path tenantDirectory = dumpDirectory.resolve(safeTenantIdentifier(tenant)).normalize();
        if (!tenantDirectory.startsWith(dumpDirectory)) {
            throw new PlatformInternalServerException("error.msg.datadump.tenant.invalid", "The tenant identifier is invalid.");
        }
        return tenantDirectory;
    }

    private String safeTenantIdentifier(final FineractPlatformTenant tenant) {
        return tenant.getTenantIdentifier().replaceAll("[^A-Za-z0-9_-]", "_");
    }

    /** The tenant's own time zone, falling back to UTC when it is missing or invalid. */
    private ZoneId tenantZone(final FineractPlatformTenant tenant) {
        final String timezoneId = tenant.getTimezoneId();
        if (timezoneId == null || timezoneId.isBlank()) {
            return ZoneOffset.UTC;
        }
        try {
            return ZoneId.of(timezoneId);
        } catch (final DateTimeException e) {
            return ZoneOffset.UTC;
        }
    }

    private String formatDateTime(final Instant instant, final ZoneId zone) {
        return DateTimeFormatter.ISO_OFFSET_DATE_TIME.format(instant.atZone(zone).truncatedTo(ChronoUnit.SECONDS));
    }

    private String formatDisplayDateTime(final Instant instant, final ZoneId zone) {
        return DISPLAY_DATE_TIME_FORMATTER.format(instant.atZone(zone).truncatedTo(ChronoUnit.MINUTES));
    }

    private Instant lastModified(final Path path) {
        try {
            return Files.getLastModifiedTime(path).toInstant();
        } catch (final IOException e) {
            return Instant.EPOCH;
        }
    }
}
