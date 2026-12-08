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

import java.time.Duration;
import org.apache.fineract.infrastructure.core.service.database.DatabasePasswordEncryptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Creates and stores tenant database dumps.
 *
 * <p>The implementation delegates to the existing, tested dump implementation so the API keeps the same
 * retention, compression, path-safety, timeout, and pg_dump behavior while exposing the operation through a
 * write-platform service.</p>
 */
@Service
public class DataDumpWritePlatformServiceImpl extends DataDumpReadPlatformServiceImpl
        implements DataDumpWritePlatformService {

    public DataDumpWritePlatformServiceImpl(final DatabasePasswordEncryptor passwordEncryptor, final String dumpDirectory,
            final Duration retention, final long maximumFileSize, final boolean compressionEnabled) {
        super(passwordEncryptor, dumpDirectory, retention, maximumFileSize, compressionEnabled);
    }

    @Autowired
    public DataDumpWritePlatformServiceImpl(final DatabasePasswordEncryptor passwordEncryptor,
            @Value("${fineract.datadump.directory}") final String dumpDirectory,
            @Value("${fineract.datadump.retention}") final Duration retention,
            @Value("${fineract.datadump.max-file-size}") final long maximumFileSize,
            @Value("${fineract.datadump.compression-enabled}") final boolean compressionEnabled,
            @Value("${fineract.datadump.docker-enabled}") final boolean dockerEnabled,
            @Value("${fineract.datadump.docker-container-name}") final String dockerContainerName,
            @Value("${fineract.datadump.docker-host}") final String dockerHost,
            @Value("${fineract.datadump.docker-port}") final int dockerPort) {
        super(passwordEncryptor, dumpDirectory, retention, maximumFileSize, compressionEnabled, dockerEnabled,
                dockerContainerName, dockerHost, dockerPort);
    }
}
