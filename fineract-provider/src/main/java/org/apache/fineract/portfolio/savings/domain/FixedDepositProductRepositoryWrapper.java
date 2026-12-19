/**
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
package org.apache.fineract.portfolio.savings.domain;

import org.apache.fineract.portfolio.charge.exception.SavingsAccountChargeNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * <p>
 * Wrapper for {@link SavingsAccountChargeRepository} that adds NULL checking
 * and Error handling capabilities
 * </p>
 */
@Service
public class FixedDepositProductRepositoryWrapper {

    private final FixedDepositProductRepository repository;

    @Autowired
    public FixedDepositProductRepositoryWrapper(final FixedDepositProductRepository repository) {
        this.repository = repository;
    }


    public FixedDepositProduct findOne(final Long id) {
        final FixedDepositProduct fixedDepositProduct = this.repository.findById(id).orElse(null);
        if (fixedDepositProduct == null) { throw new SavingsAccountChargeNotFoundException(id); }
        return fixedDepositProduct;
    }

    public FixedDepositProduct findOneWithNotFoundDetection(final Long id) {
        final FixedDepositProduct fixedDepositProduct = this.repository.findById(id).orElse(null);
        if (fixedDepositProduct == null) { throw new SavingsAccountChargeNotFoundException(id); }

        fixedDepositProduct.loadLazyCollections();

        return fixedDepositProduct;
    }

}