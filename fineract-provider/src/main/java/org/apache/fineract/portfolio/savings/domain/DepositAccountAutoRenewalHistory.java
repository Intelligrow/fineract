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

import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.apache.fineract.organisation.monetary.domain.MonetaryCurrency;
import org.apache.fineract.organisation.monetary.domain.Money;
import org.apache.fineract.infrastructure.core.domain.AbstractPersistableCustom;

import jakarta.persistence.Column;

import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;

import java.math.BigDecimal;
import java.util.Date;

@Entity
@Table(name = "m_deposit_account_auto_renewal_history")
public class DepositAccountAutoRenewalHistory extends AbstractPersistableCustom<Long> {

    @ManyToOne
    @JoinColumn(name = "savings_account_id", nullable = false)
    private SavingsAccount savingsAccount;

    @Column(name = "maturity_amount", scale = 6, precision = 19,  nullable = true)
    private BigDecimal amount;

    @Column(name = "maturity_interest_rate", scale = 6, precision = 19, nullable = true)
    private BigDecimal interestRate;

    @Temporal(TemporalType.DATE)
    @Column(name = "maturity_date", nullable = true)
    private Date maturityDate;

    @Column(name = "renewal_cycle", nullable = true)
    private Integer renewalCycle;

    @Column(name = "period", length = 50, nullable = true)
    private String period;

    @Temporal(TemporalType.DATE)
    @Column(name = "activation_date", nullable = true)
    private Date activationDate;

    @Temporal(TemporalType.DATE)
    @Column(name = "close_date")
    private Date closeDate;

    @Column(name = "principal_amount", scale = 6, precision = 19, nullable = true)
    private BigDecimal principalAmount;

    @Column(name = "interest_amount", scale = 6, precision = 19, nullable = true)
    private BigDecimal interestAmount;

    @Column(name = "close_amount", scale = 6, precision = 19)
    private BigDecimal closeAmount;

    @Column(name = "pre_mature_interest_rate", scale = 6, precision = 19, nullable = true)
    private BigDecimal preMatureInterestRate;

    public DepositAccountAutoRenewalHistory() {}


    public BigDecimal getAmount() {
        return this.amount;
    }

    public Money getAmountMoney(final MonetaryCurrency currency) {
        return Money.of(currency, this.amount);
    }


    public SavingsAccount getSavingsAccount() {
        return savingsAccount;
    }


    public void setSavingsAccount(SavingsAccount savingsAccount) {
        this.savingsAccount = savingsAccount;
    }


    public BigDecimal getInterestRate() {
        return interestRate;
    }


    public void setInterestRate(BigDecimal interestRate) {
        this.interestRate = interestRate;
    }


    public Date getMaturityDate() {
        return maturityDate;
    }


    public void setMaturityDate(Date maturityDate) {
        this.maturityDate = maturityDate;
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


    public String getPeriod() {
        return period;
    }


    public void setPeriod(String period) {
        this.period = period;
    }


    public Date getActivationDate() {
        return activationDate;
    }


    public void setActivationDate(Date activationDate) {
        this.activationDate = activationDate;
    }


    public Date getCloseDate() {
        return closeDate;
    }


    public void setCloseDate(Date closeDate) {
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


}
