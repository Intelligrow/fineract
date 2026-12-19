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
package org.apache.fineract.portfolio.interestratechart.data;

import java.util.Collection;


import org.apache.fineract.portfolio.savings.data.DepositAccountInterestRateChartSlabData;

/**
 * Immutable data object representing a InterestRateChart.
 */
public class ChartData {

    private  String fromDate;
    private  String endDate;
    private  String locale;
    private  String dateFormat;
    private  boolean isActiveChart;

    // associations
    private Collection<DepositAccountInterestRateChartSlabData> chartSlabs;

    public String getFromDate() {
        return fromDate;
    }

    public void setFromDate(String fromDate) {
        this.fromDate = fromDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public String getLocale() {
        return locale;
    }

    public void setLocale(String locale) {
        this.locale = locale;
    }

    public String getDateFormat() {
        return dateFormat;
    }

    public void setDateFormat(String dateFormat) {
        this.dateFormat = dateFormat;
    }

    public boolean isActiveChart() {
        return isActiveChart;
    }

    public void setActiveChart(boolean isActiveChart) {
        this.isActiveChart = isActiveChart;
    }

    public Collection<DepositAccountInterestRateChartSlabData> getChartSlabs() {
        return chartSlabs;
    }

    public void setChartSlabs(Collection<DepositAccountInterestRateChartSlabData> chartSlabs) {
        this.chartSlabs = chartSlabs;
    }

}