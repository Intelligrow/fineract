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
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied. See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */
package org.apache.fineract.portfolio.datadump.service;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DateTimeException;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import org.apache.fineract.infrastructure.core.domain.FineractPlatformTenant;
import org.apache.fineract.infrastructure.core.domain.FineractPlatformTenantConnection;
import org.apache.fineract.infrastructure.core.exception.PlatformInternalServerException;
import org.apache.fineract.infrastructure.core.service.ThreadLocalContextUtil;
import org.apache.fineract.infrastructure.core.service.database.DatabasePasswordEncryptor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/** Creates tenant database dumps and retains the five newest files for each tenant. */
@Service
public class DataDumpWritePlatformServiceImpl implements DataDumpWritePlatformService {

    private static final Logger LOG = LoggerFactory.getLogger(DataDumpWritePlatformServiceImpl.class);
    // e.g. default_2026-12-10_14-35-22.gzip
    private static final DateTimeFormatter FILE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");
    private static final String DUMP_EXTENSION = ".sql.gzip";
    private static final int MAX_LOGGED_STDERR_BYTES = 8192;

    private final DatabasePasswordEncryptor passwordEncryptor;
    private final Path dumpDirectory;
    private final int maxDumpFiles;
    private Duration pgDumpTimeout = Duration.ofHours(1);

    @Autowired
    public DataDumpWritePlatformServiceImpl(final DatabasePasswordEncryptor passwordEncryptor,
            @Value("${fineract.datadump.directory}") final String dumpDirectory,
            @Value("${fineract.datadump.max-files:5}") final int maxDumpFiles) {
        this.passwordEncryptor = passwordEncryptor;
        this.dumpDirectory = Path.of(dumpDirectory).toAbsolutePath().normalize();
        this.maxDumpFiles=maxDumpFiles;
    }

    @Override
    public String createDump() {
        final FineractPlatformTenant tenant = ThreadLocalContextUtil.getTenant();
        if (tenant == null || tenant.getConnection() == null) {
            throw new PlatformInternalServerException("error.msg.datadump.tenant.missing", "The tenant database is not available.");
        }

        final String timestamp = FILE_TIME.format(ZonedDateTime.now(tenantZone(tenant)));
        final String fileName = safeTenantIdentifier(tenant) + "_" + timestamp + DUMP_EXTENSION;
        final Path output = safePath(fileName, tenant);
        final Path tenantDirectory = tenantDumpDirectory(tenant);

        boolean success = false;
        try {
            Files.createDirectories(tenantDirectory);
            runPgDump(tenant.getConnection(), output);
            success = true;
            pruneOldDumps(tenantDirectory);
            return fileName;
        } catch (final IOException e) {
            LOG.error("Data dump failed for tenant {}", tenant.getTenantIdentifier(), e);
            throw new PlatformInternalServerException("error.msg.datadump.failed", "Unable to create the tenant database dump.");
        } finally {
            if (!success) {
                deleteQuietly(output);
            }
        }
    }

    private void runPgDump(final FineractPlatformTenantConnection connection, final Path output) throws IOException {
        final Path errorLog = Files.createTempFile("fineract-pgdump-", ".err");
        try {
            final ProcessBuilder processBuilder = new ProcessBuilder(buildPgDumpCommand(connection, output));
            processBuilder.environment().put("PGPASSWORD", passwordEncryptor.decrypt(connection.getSchemaPassword()));
            processBuilder.redirectOutput(ProcessBuilder.Redirect.DISCARD);
            processBuilder.redirectError(ProcessBuilder.Redirect.to(errorLog.toFile()));

            final Process process = processBuilder.start();
            try {
                if (!process.waitFor(pgDumpTimeout.toMillis(), TimeUnit.MILLISECONDS)) {
                    terminate(process);
                    LOG.warn("pg_dump timed out for tenant {}: {}", tenantIdentifier(), tail(errorLog));
                    throw new IOException("pg_dump timed out after " + pgDumpTimeout);
                }
            } catch (final InterruptedException e) {
                Thread.currentThread().interrupt();
                terminate(process);
                throw new IOException("pg_dump interrupted", e);
            }

            final int exitCode = process.exitValue();
            final String stderr = tail(errorLog);
            if (exitCode != 0) {
                LOG.warn("pg_dump failed for tenant {} with exit code {}: {}", tenantIdentifier(), exitCode, stderr);
                throw new IOException("pg_dump failed with exit code " + exitCode);
            }
            if (!stderr.isBlank()) {
                LOG.warn("pg_dump reported warnings for tenant {}: {}", tenantIdentifier(), stderr);
            }
        } finally {
            deleteQuietly(errorLog);
        }
    }

    private List<String> buildPgDumpCommand(final FineractPlatformTenantConnection connection, final Path output) {
        final List<String> command = new ArrayList<>();
        command.add("pg_dump");
        command.add("--no-password");
        command.add("--format=plain");
        command.add("--clean");
        command.add("--if-exists");
        command.add("--compress=gzip");
        command.add("--file=" + output);
        command.add("--host=" + connection.getSchemaServer());
        command.add("--port=" + connection.getSchemaServerPort());
        command.add("--username=" + connection.getSchemaUsername());
        command.add("--dbname=" + connection.getSchemaName());
        return command;
    }

    private Path safePath(final String fileName, final FineractPlatformTenant tenant) {
        if (fileName == null || fileName.isBlank() || !fileName.matches("[A-Za-z0-9._-]+")) {
            throw new PlatformInternalServerException("error.msg.datadump.invalid.filename", "The dump filename is invalid.");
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

    private void pruneOldDumps(final Path tenantDirectory) {
        try (Stream<Path> files = Files.list(tenantDirectory)) {
            files.filter(Files::isRegularFile).filter(path -> path.getFileName().toString().endsWith(DUMP_EXTENSION))
                    .sorted(Comparator.comparing(this::lastModified, Comparator.reverseOrder())).skip(maxDumpFiles)
                    .forEach(this::deleteQuietly);
        } catch (final IOException e) {
            LOG.warn("Unable to prune old database dumps for tenant {}", tenantIdentifier(), e);
        }
    }

    private Instant lastModified(final Path path) {
        try {
            return Files.getLastModifiedTime(path).toInstant();
        } catch (final IOException e) {
            return Instant.EPOCH;
        }
    }

    private void deleteQuietly(final Path path) {
        try {
            Files.deleteIfExists(path);
        } catch (final IOException e) {
            LOG.warn("Unable to remove database dump file {}", path, e);
        }
    }

    private void terminate(final Process process) {
        process.destroy();
        try {
            if (!process.waitFor(10, TimeUnit.SECONDS)) {
                process.destroyForcibly();
            }
        } catch (final InterruptedException e) {
            process.destroyForcibly();
            Thread.currentThread().interrupt();
        }
    }

    private String tenantIdentifier() {
        final FineractPlatformTenant tenant = ThreadLocalContextUtil.getTenant();
        return tenant == null ? "unknown" : tenant.getTenantIdentifier();
    }

    /** Last 8 KB of the file, so a runaway error stream can't blow up memory or the log. */
    private String tail(final Path file) {
        try (RandomAccessFile raf = new RandomAccessFile(file.toFile(), "r")) {
            final long start = Math.max(0, raf.length() - MAX_LOGGED_STDERR_BYTES);
            final byte[] bytes = new byte[(int) (raf.length() - start)];
            raf.seek(start);
            raf.readFully(bytes);
            return new String(bytes, StandardCharsets.UTF_8).trim();
        } catch (final IOException e) {
            return "";
        }
    }
}
