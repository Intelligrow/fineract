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
package org.apache.fineract.portfolio.savings.data;

import org.apache.fineract.organisation.monetary.domain.MonetaryCurrency;
import org.apache.fineract.organisation.monetary.domain.Money;

import java.math.BigDecimal;
import java.time.LocalDate;

public class DepositAccountAutoRenewalHistoryData {

    private Long savingsAccountId;
    private BigDecimal amount;
    private BigDecimal interestRate;
    private LocalDate maturityDate;
    private Integer renewalCycle;
    private String period;
    private LocalDate activationDate;
    private LocalDate closeDate;
    private BigDecimal principalAmount;
    private BigDecimal interestAmount;
    private BigDecimal closeAmount;
    private BigDecimal preMatureInterestRate;
    private BigDecimal fullInterestRate;

    public DepositAccountAutoRenewalHistoryData() {}


    public BigDecimal getAmount() {
        return this.amount;
    }

    public Money getAmountMoney(final MonetaryCurrency currency) {
        return Money.of(currency, this.amount);
    }

    public BigDecimal getInterestRate() {
        return interestRate;
    }


    public void setInterestRate(BigDecimal interestRate) {
        this.interestRate = interestRate;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }


    public Integer getRenewalCycle() {
        return renewalCycle;
    }


    public void setRenewalCycle(Integer renewalCycle) {
        this.renewalCycle = renewalCycle;
    }


    public Long getSavingsAccountId() {
        return savingsAccountId;
    }


    public void setSavingsAccountId(Long savingsAccountId) {
        this.savingsAccountId = savingsAccountId;
    }


    public LocalDate getMaturityDate() {
        return maturityDate;
    }


    public void setMaturityDate(LocalDate maturityDate) {
        this.maturityDate = maturityDate;
    }


    public String getPeriod() {
        return period;
    }


    public void setPeriod(String period) {
        this.period = period;
    }


    public LocalDate getActivationDate() {
        return activationDate;
    }


    public void setActivationDate(LocalDate activationDate) {
        this.activationDate = activationDate;
    }


    public LocalDate getCloseDate() {
        return closeDate;
    }


    public void setCloseDate(LocalDate closeDate) {
        this.closeDate = closeDate;
    }


    public BigDecimal getPrincipalAmount() {
        return principalAmount;
    }


    public void setPrincipalAmount(BigDecimal principalAmount) {
        this.principalAmount = principalAmount;
    }


    public BigDecimal getInterestAmount() {
        return interestAmount;
    }


    public void setInterestAmount(BigDecimal interestAmount) {
        this.interestAmount = interestAmount;
    }


    public BigDecimal getCloseAmount() {
        return closeAmount;
    }


    public void setCloseAmount(BigDecimal closeAmount) {
        this.closeAmount = closeAmount;
    }


    public BigDecimal getPreMatureInterestRate() {
        return preMatureInterestRate;
    }


    public void setPreMatureInterestRate(BigDecimal preMatureInterestRate) {
        this.preMatureInterestRate = preMatureInterestRate;
    }


    public BigDecimal getFullInterestRate() {
        return fullInterestRate;
    }


    public void setFullInterestRate(BigDecimal fullInterestRate) {
        this.fullInterestRate = fullInterestRate;
    }



}
