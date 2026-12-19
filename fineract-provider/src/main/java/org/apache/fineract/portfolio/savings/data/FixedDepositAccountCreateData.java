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

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

import org.apache.fineract.infrastructure.configuration.data.GlobalConfigurationPropertyData;
import org.apache.fineract.infrastructure.core.data.EnumOptionData;
import org.apache.fineract.infrastructure.dataqueries.data.ReportData;
import org.apache.fineract.portfolio.interestratechart.data.ChartData;
import org.apache.fineract.portfolio.paymenttype.data.PaymentTypeData;

/**
 * Immutable data object representing a Fixed Deposit account.
 */
public class FixedDepositAccountCreateData  {

    private boolean preClosurePenalApplicable;
    private BigDecimal preClosurePenalInterest;
    private Long preClosurePenalInterestOnTypeId;
    private Integer minDepositTerm;
    private Integer maxDepositTerm;
    private EnumOptionData minDepositTermType;
    private EnumOptionData maxDepositTermType;
    private Integer inMultiplesOfDepositTerm;
    private EnumOptionData inMultiplesOfDepositTermType;
    private BigDecimal depositAmount;
    private BigDecimal maturityAmount;
    private LocalDate maturityDate;
    private Integer depositPeriod;
    private EnumOptionData depositPeriodFrequency;
    private BigDecimal activationCharge;
    private Collection<ReportData> reports;

    // used for account close
    private EnumOptionData onAccountClosure;

    private Collection<EnumOptionData> preClosurePenalInterestOnTypeOptions;
    private Collection<EnumOptionData> periodFrequencyTypeOptions;
    private Collection<SavingsAccountData> savingsAccounts;

    // for account close
    private Collection<EnumOptionData> onAccountClosureOptions;
    private Collection<PaymentTypeData> paymentTypeOptions;

    //import fields
    private transient Integer rowIndex;
    private String dateFormat;
    private String locale;
    private String submittedOnDate;
    private Long depositPeriodFrequencyId;
    private BigInteger monthlyInterest;
    private List<DepositAccountAutoRenewalHistoryData> history;
    private LocalDate interestPostingDate;
    private GlobalConfigurationPropertyData lntMemberPortal;
    private Collection<ChartData> charts;
    private Long productId;
    private BigDecimal nominalAnnualInterestRate;
    private Long minDepositTermTypeId;
    private boolean transferInterestToSavings;
    private String monthDayFormat;
    private Long interestCompoundingPeriodType;
    private Long interestPostingPeriodType;
    private Long interestCalculationType;
    private Long interestCalculationDaysInYearType;
    private boolean withHoldTax;
    private boolean autoRenewal;
    private Long clientId;
    private String oldFDNo;

    public boolean isPreClosurePenalApplicable() {
        return preClosurePenalApplicable;
    }
    public void setPreClosurePenalApplicable(boolean preClosurePenalApplicable) {
        this.preClosurePenalApplicable = preClosurePenalApplicable;
    }
    public BigDecimal getPreClosurePenalInterest() {
        return preClosurePenalInterest;
    }
    public void setPreClosurePenalInterest(BigDecimal preClosurePenalInterest) {
        this.preClosurePenalInterest = preClosurePenalInterest;
    }

    public Integer getMinDepositTerm() {
        return minDepositTerm;
    }
    public void setMinDepositTerm(Integer minDepositTerm) {
        this.minDepositTerm = minDepositTerm;
    }
    public Integer getMaxDepositTerm() {
        return maxDepositTerm;
    }
    public void setMaxDepositTerm(Integer maxDepositTerm) {
        this.maxDepositTerm = maxDepositTerm;
    }
    public EnumOptionData getMinDepositTermType() {
        return minDepositTermType;
    }
    public void setMinDepositTermType(EnumOptionData minDepositTermType) {
        this.minDepositTermType = minDepositTermType;
    }
    public EnumOptionData getMaxDepositTermType() {
        return maxDepositTermType;
    }
    public void setMaxDepositTermType(EnumOptionData maxDepositTermType) {
        this.maxDepositTermType = maxDepositTermType;
    }
    public Integer getInMultiplesOfDepositTerm() {
        return inMultiplesOfDepositTerm;
    }
    public void setInMultiplesOfDepositTerm(Integer inMultiplesOfDepositTerm) {
        this.inMultiplesOfDepositTerm = inMultiplesOfDepositTerm;
    }
    public EnumOptionData getInMultiplesOfDepositTermType() {
        return inMultiplesOfDepositTermType;
    }
    public void setInMultiplesOfDepositTermType(EnumOptionData inMultiplesOfDepositTermType) {
        this.inMultiplesOfDepositTermType = inMultiplesOfDepositTermType;
    }
    public BigDecimal getDepositAmount() {
        return depositAmount;
    }
    public void setDepositAmount(BigDecimal depositAmount) {
        this.depositAmount = depositAmount;
    }
    public BigDecimal getMaturityAmount() {
        return maturityAmount;
    }
    public void setMaturityAmount(BigDecimal maturityAmount) {
        this.maturityAmount = maturityAmount;
    }
    public LocalDate getMaturityDate() {
        return maturityDate;
    }
    public void setMaturityDate(LocalDate maturityDate) {
        this.maturityDate = maturityDate;
    }
    public Integer getDepositPeriod() {
        return depositPeriod;
    }
    public void setDepositPeriod(Integer depositPeriod) {
        this.depositPeriod = depositPeriod;
    }
    public EnumOptionData getDepositPeriodFrequency() {
        return depositPeriodFrequency;
    }
    public void setDepositPeriodFrequency(EnumOptionData depositPeriodFrequency) {
        this.depositPeriodFrequency = depositPeriodFrequency;
    }
    public BigDecimal getActivationCharge() {
        return activationCharge;
    }
    public void setActivationCharge(BigDecimal activationCharge) {
        this.activationCharge = activationCharge;
    }
    public Collection<ReportData> getReports() {
        return reports;
    }
    public void setReports(Collection<ReportData> reports) {
        this.reports = reports;
    }
    public EnumOptionData getOnAccountClosure() {
        return onAccountClosure;
    }
    public void setOnAccountClosure(EnumOptionData onAccountClosure) {
        this.onAccountClosure = onAccountClosure;
    }
    public Collection<EnumOptionData> getPreClosurePenalInterestOnTypeOptions() {
        return preClosurePenalInterestOnTypeOptions;
    }
    public void setPreClosurePenalInterestOnTypeOptions(Collection<EnumOptionData> preClosurePenalInterestOnTypeOptions) {
        this.preClosurePenalInterestOnTypeOptions = preClosurePenalInterestOnTypeOptions;
    }
    public Collection<EnumOptionData> getPeriodFrequencyTypeOptions() {
        return periodFrequencyTypeOptions;
    }
    public void setPeriodFrequencyTypeOptions(Collection<EnumOptionData> periodFrequencyTypeOptions) {
        this.periodFrequencyTypeOptions = periodFrequencyTypeOptions;
    }
    public Collection<SavingsAccountData> getSavingsAccounts() {
        return savingsAccounts;
    }
    public void setSavingsAccounts(Collection<SavingsAccountData> savingsAccounts) {
        this.savingsAccounts = savingsAccounts;
    }
    public Collection<EnumOptionData> getOnAccountClosureOptions() {
        return onAccountClosureOptions;
    }
    public void setOnAccountClosureOptions(Collection<EnumOptionData> onAccountClosureOptions) {
        this.onAccountClosureOptions = onAccountClosureOptions;
    }
    public Collection<PaymentTypeData> getPaymentTypeOptions() {
        return paymentTypeOptions;
    }
    public void setPaymentTypeOptions(Collection<PaymentTypeData> paymentTypeOptions) {
        this.paymentTypeOptions = paymentTypeOptions;
    }
    public Integer getRowIndex() {
        return rowIndex;
    }
    public void setRowIndex(Integer rowIndex) {
        this.rowIndex = rowIndex;
    }
    public String getDateFormat() {
        return dateFormat;
    }
    public void setDateFormat(String dateFormat) {
        this.dateFormat = dateFormat;
    }
    public String getLocale() {
        return locale;
    }
    public void setLocale(String locale) {
        this.locale = locale;
    }
    public String getSubmittedOnDate() {
        return submittedOnDate;
    }
    public void setSubmittedOnDate(String submittedOnDate) {
        this.submittedOnDate = submittedOnDate;
    }
    public Long getDepositPeriodFrequencyId() {
        return depositPeriodFrequencyId;
    }
    public void setDepositPeriodFrequencyId(Long depositPeriodFrequencyId) {
        this.depositPeriodFrequencyId = depositPeriodFrequencyId;
    }
    public BigInteger getMonthlyInterest() {
        return monthlyInterest;
    }
    public void setMonthlyInterest(BigInteger monthlyInterest) {
        this.monthlyInterest = monthlyInterest;
    }
    public List<DepositAccountAutoRenewalHistoryData> getHistory() {
        return history;
    }
    public void setHistory(List<DepositAccountAutoRenewalHistoryData> history) {
        this.history = history;
    }
    public LocalDate getInterestPostingDate() {
        return interestPostingDate;
    }
    public void setInterestPostingDate(LocalDate interestPostingDate) {
        this.interestPostingDate = interestPostingDate;
    }
    public GlobalConfigurationPropertyData getLntMemberPortal() {
        return lntMemberPortal;
    }
    public void setLntMemberPortal(GlobalConfigurationPropertyData lntMemberPortal) {
        this.lntMemberPortal = lntMemberPortal;
    }
    public Collection<ChartData> getCharts() {
        return charts;
    }
    public void setCharts(Collection<ChartData> charts) {
        this.charts = charts;
    }

    public Long getProductId() {
        return productId;
    }
    public void setProductId(Long productId) {
        this.productId = productId;
    }
    public BigDecimal getNominalAnnualInterestRate() {
        return nominalAnnualInterestRate;
    }
    public void setNominalAnnualInterestRate(BigDecimal nominalAnnualInterestRate) {
        this.nominalAnnualInterestRate = nominalAnnualInterestRate;
    }
    public Long getMinDepositTermTypeId() {
        return minDepositTermTypeId;
    }
    public void setMinDepositTermTypeId(Long minDepositTermTypeId) {
        this.minDepositTermTypeId = minDepositTermTypeId;
    }
    public boolean isTransferInterestToSavings() {
        return transferInterestToSavings;
    }
    public void setTransferInterestToSavings(boolean transferInterestToSavings) {
        this.transferInterestToSavings = transferInterestToSavings;
    }
    public String getMonthDayFormat() {
        return monthDayFormat;
    }
    public void setMonthDayFormat(String monthDayFormat) {
        this.monthDayFormat = monthDayFormat;
    }

    public Long getPreClosurePenalInterestOnTypeId() {
        return preClosurePenalInterestOnTypeId;
    }
    public void setPreClosurePenalInterestOnTypeId(Long preClosurePenalInterestOnTypeId) {
        this.preClosurePenalInterestOnTypeId = preClosurePenalInterestOnTypeId;
    }
    public Long getInterestCompoundingPeriodType() {
        return interestCompoundingPeriodType;
    }
    public void setInterestCompoundingPeriodType(Long interestCompoundingPeriodType) {
        this.interestCompoundingPeriodType = interestCompoundingPeriodType;
    }
    public Long getInterestPostingPeriodType() {
        return interestPostingPeriodType;
    }
    public void setInterestPostingPeriodType(Long interestPostingPeriodType) {
        this.interestPostingPeriodType = interestPostingPeriodType;
    }
    public Long getInterestCalculationType() {
        return interestCalculationType;
    }
    public void setInterestCalculationType(Long interestCalculationType) {
        this.interestCalculationType = interestCalculationType;
    }
    public Long getInterestCalculationDaysInYearType() {
        return interestCalculationDaysInYearType;
    }
    public void setInterestCalculationDaysInYearType(Long interestCalculationDaysInYearType) {
        this.interestCalculationDaysInYearType = interestCalculationDaysInYearType;
    }
    public boolean isWithHoldTax() {
        return withHoldTax;
    }
    public void setWithHoldTax(boolean withHoldTax) {
        this.withHoldTax = withHoldTax;
    }
    public boolean isAutoRenewal() {
        return autoRenewal;
    }
    public void setAutoRenewal(boolean autoRenewal) {
        this.autoRenewal = autoRenewal;
    }
    public Long getClientId() {
        return clientId;
    }
    public void setClientId(Long clientId) {
        this.clientId = clientId;
    }
    public String getOldFDNo() {
        return oldFDNo;
    }
    public void setOldFDNo(String oldFDNo) {
        this.oldFDNo = oldFDNo;
    }


}
