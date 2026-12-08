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

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import java.util.zip.GZIPOutputStream;
import org.apache.fineract.infrastructure.core.domain.FineractPlatformTenant;
import org.apache.fineract.infrastructure.core.domain.FineractPlatformTenantConnection;
import org.apache.fineract.infrastructure.core.exception.PlatformInternalServerException;
import org.apache.fineract.infrastructure.core.service.ThreadLocalContextUtil;
import org.apache.fineract.infrastructure.core.service.database.DatabasePasswordEncryptor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

public class DataDumpReadPlatformServiceImpl implements DataDumpReadPlatformService {

    private static final Logger LOG = LoggerFactory.getLogger(DataDumpReadPlatformServiceImpl.class);
    private static final DateTimeFormatter FILE_TIME = DateTimeFormatter.ISO_INSTANT;

    private final DatabasePasswordEncryptor passwordEncryptor;
    private final Path dumpDirectory;
    private final Duration retention;
    private final long maximumFileSize;
    private final boolean compressionEnabled;
    private final boolean dockerEnabled;
    private final String dockerContainerName;
    private final String dockerHost;
    private final int dockerPort;
    private Duration pgDumpTimeout = Duration.ofHours(1);

    public DataDumpReadPlatformServiceImpl(final DatabasePasswordEncryptor passwordEncryptor, final String dumpDirectory,
                                           final Duration retention, final long maximumFileSize, final boolean compressionEnabled) {
        this(passwordEncryptor, dumpDirectory, retention, maximumFileSize, compressionEnabled, false, "postgres18", "localhost", 5432);
    }

    void setPgDumpTimeout(final Duration pgDumpTimeout) {
        this.pgDumpTimeout = pgDumpTimeout;
    }
    @Autowired
    public DataDumpReadPlatformServiceImpl(final DatabasePasswordEncryptor passwordEncryptor,
                                           @Value("${fineract.datadump.directory}") final String dumpDirectory,
                                           @Value("${fineract.datadump.retention}") final Duration retention,
                                           @Value("${fineract.datadump.max-file-size}") final long maximumFileSize,
                                           @Value("${fineract.datadump.compression-enabled}") final boolean compressionEnabled,
                                           @Value("${fineract.datadump.docker-enabled}") final boolean dockerEnabled,
                                           @Value("${fineract.datadump.docker-container-name}") final String dockerContainerName,
                                           @Value("${fineract.datadump.docker-host}") final String dockerHost,
                                           @Value("${fineract.datadump.docker-port}") final int dockerPort) {
        this.passwordEncryptor = passwordEncryptor;
        this.dumpDirectory = Path.of(dumpDirectory).toAbsolutePath().normalize();
        this.retention = retention;
        this.maximumFileSize = maximumFileSize;
        this.compressionEnabled = compressionEnabled;
        this.dockerEnabled = dockerEnabled;
        this.dockerContainerName = dockerContainerName;
        this.dockerHost = dockerHost;
        this.dockerPort = dockerPort;
    }

    @Override
    public String createDump() {
        final FineractPlatformTenant tenant = ThreadLocalContextUtil.getTenant();
        if (tenant == null || tenant.getConnection() == null) {
            throw new PlatformInternalServerException("error.msg.datadump.tenant.missing", "The tenant database is not available.");
        }

        final FineractPlatformTenantConnection connection = tenant.getConnection();
        final String timestamp = FILE_TIME.format(Instant.now()).replace(':', '-');
        final String safeTenantIdentifier = tenant.getTenantIdentifier().replaceAll("[^A-Za-z0-9_-]", "_");
        final String baseName = safeTenantIdentifier + "-" + timestamp + ".sql";
        final String fileName = compressionEnabled ? baseName + ".gz" : baseName;
        final Path output = safePath(fileName);
        final Path sqlOutput = compressionEnabled ? safePath(baseName) : output;

        try {
            Files.createDirectories(dumpDirectory);
            cleanupExpiredFiles();
            runPgDump(connection, sqlOutput);
            if (Files.size(sqlOutput) > maximumFileSize) {
                Files.deleteIfExists(sqlOutput);
                throw new PlatformInternalServerException("error.msg.datadump.file.too.large", "The generated dump exceeds the configured maximum size.");
            }
            if (compressionEnabled) {
                gzip(sqlOutput, output);
                Files.deleteIfExists(sqlOutput);
            }
            return fileName;
        } catch (final IOException e) {
            deleteQuietly(sqlOutput);
            deleteQuietly(output);
            throw new PlatformInternalServerException("error.msg.datadump.failed", "Unable to create the tenant database dump.");
        }
    }

    @Override
    public File getDumpFile(final String fileName) {
        final Path path = safePath(fileName);
        if (!Files.isRegularFile(path)) {
            throw new PlatformInternalServerException("error.msg.datadump.file.not.found", "The requested database dump does not exist.");
        }
        return path.toFile();
    }

    void runPgDump(final FineractPlatformTenantConnection connection, final Path output) throws IOException {
        final Path errorLog = Files.createTempFile("fineract-pgdump-", ".err");
        try {
            final ProcessBuilder processBuilder = new ProcessBuilder(buildPgDumpCommand(connection, output));
            processBuilder.environment().put("PGPASSWORD", passwordEncryptor.decrypt(connection.getSchemaPassword()));
            // Docker: the dump arrives on stdout and goes straight to the host file.
            // Local: pg_dump writes --file itself, nothing useful on stdout.
            processBuilder.redirectOutput(dockerEnabled ? ProcessBuilder.Redirect.to(output.toFile()) : ProcessBuilder.Redirect.DISCARD);
            // stderr always goes to its own file, so it can never end up inside the SQL dump.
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

    List<String> buildPgDumpCommand(final FineractPlatformTenantConnection connection, final Path output) {
        final List<String> command = new ArrayList<>();
        if (dockerEnabled) {
            command.add("docker");
            command.add("exec");
            command.add("-e");
            command.add("PGPASSWORD"); // no value: docker copies it from our process environment, never from argv
            command.add(dockerContainerName);
        }
        command.add("pg_dump");
        command.add("--no-password");
        command.add("--format=plain");
        if (!dockerEnabled) {
            command.add("--file=" + output);
        }
        command.add("--host=" + (dockerEnabled ? dockerHost : connection.getSchemaServer()));
        command.add("--port=" + (dockerEnabled ? String.valueOf(dockerPort) : connection.getSchemaServerPort()));
        command.add("--username=" + connection.getSchemaUsername());
        command.add(connection.getSchemaName());
        return command;
    }

    private void gzip(final Path source, final Path target) throws IOException {
        try (OutputStream output = new GZIPOutputStream(Files.newOutputStream(target))) {
            Files.copy(source, output);
        }
    }

    private Path safePath(final String fileName) {
        if (fileName == null || fileName.isBlank() || !fileName.matches("[A-Za-z0-9._-]+")) {
            throw new PlatformInternalServerException("error.msg.datadump.invalid.filename", "The dump filename is invalid.");
        }
        final Path path = dumpDirectory.resolve(fileName).normalize();
        if (!path.startsWith(dumpDirectory)) {
            throw new PlatformInternalServerException("error.msg.datadump.invalid.filename", "The dump filename is invalid.");
        }
        return path;
    }

    private void cleanupExpiredFiles() throws IOException {
        final Instant cutoff = Instant.now().minus(retention);
        try (Stream<Path> files = Files.list(dumpDirectory)) {
            files.filter(Files::isRegularFile).filter(path -> {
                try {
                    return Files.getLastModifiedTime(path).toInstant().isBefore(cutoff);
                } catch (final IOException e) {
                    return false;
                }
            }).sorted(Comparator.comparing(Path::toString)).forEach(this::deleteQuietly);
        }
    }

    private void deleteQuietly(final Path path) {
        try {
            Files.deleteIfExists(path);
        } catch (final IOException e) {
            LOG.warn("Unable to remove data dump file {}", path, e);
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
            final long start = Math.max(0, raf.length() - 8192);
            final byte[] bytes = new byte[(int) (raf.length() - start)];
            raf.seek(start);
            raf.readFully(bytes);
            return new String(bytes, StandardCharsets.UTF_8).trim();
        } catch (final IOException e) {
            return "";
        }
    }
}
