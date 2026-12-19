package org.apache.fineract.portfolio.savings.jobs.savingsautorenewal;

import com.google.gson.Gson;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.minidev.json.JSONObject;
import org.apache.fineract.commands.domain.CommandWrapper;
import org.apache.fineract.commands.service.CommandWrapperBuilder;
import org.apache.fineract.commands.service.PortfolioCommandSourceWritePlatformService;
import org.apache.fineract.infrastructure.configuration.domain.ConfigurationDomainService;
import org.apache.fineract.infrastructure.core.data.CommandProcessingResult;
import org.apache.fineract.infrastructure.core.service.ThreadLocalContextUtil;
import org.apache.fineract.portfolio.interestratechart.data.ChartData;
import org.apache.fineract.portfolio.savings.DepositAccountType;
import org.apache.fineract.portfolio.savings.data.DepositAccountData;
import org.apache.fineract.portfolio.savings.data.FixedDepositAccountCreateData;
import org.apache.fineract.portfolio.savings.data.FixedDepositAccountData;
import org.apache.fineract.portfolio.savings.domain.FixedDepositProductRepository;
import org.apache.fineract.portfolio.savings.domain.SavingsAccount;
import org.apache.fineract.portfolio.savings.domain.SavingsAccountAssembler;
import org.apache.fineract.portfolio.savings.domain.SavingsAccountRepositoryWrapper;
import org.apache.fineract.portfolio.savings.domain.SavingsAccountStatusType;
import org.apache.fineract.portfolio.savings.domain.SavingsProduct;
import org.apache.fineract.portfolio.savings.service.DepositAccountReadPlatformService;
import org.apache.fineract.portfolio.savings.service.DepositAccountWritePlatformService;
import org.apache.fineract.portfolio.savings.service.SavingsAccountReadPlatformService;
import org.apache.fineract.portfolio.savings.service.SavingsAccountWritePlatformService;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.stereotype.Component;

@Slf4j
@RequiredArgsConstructor
@Component
public class SavingsAccountAutoRenewalTasklet implements Tasklet {

    private final SavingsAccountAssembler savingAccountAssembler;
    private final SavingsAccountRepositoryWrapper savingAccountRepositoryWrapper;
    private final SavingsAccountWritePlatformService savingsAccountWritePlatformService;
    private final DepositAccountWritePlatformService depositAccountWritePlatformService;
    private final DepositAccountReadPlatformService depositAccountReadPlatformService;
    private final FixedDepositProductRepository fixedDepositProductRepository;
    private final SavingsAccountReadPlatformService savingAccountReadPlatformService;
    private final ConfigurationDomainService configurationDomainService;
    private final PortfolioCommandSourceWritePlatformService commandsSourceWritePlatformService;

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {

        final boolean isWaitPeriod = configurationDomainService.isWaitPeriodForFDAutoRenewal();
        final Integer waitPeriod = configurationDomainService.retrieveFdAutoRenewalValue();

        final StringBuilder errors = new StringBuilder();

        if (!isWaitPeriod) {

            processAutoRenewalWithoutWaitPeriod(errors);

        } else {

            processAutoRenewalWithWaitPeriod(waitPeriod, errors);

        }

        log.info("{}: Savings account auto renewal job completed.",
                ThreadLocalContextUtil.getTenant().getName());

        if (!errors.isEmpty()) {
            throw new IllegalStateException(errors.toString());
        }

        return RepeatStatus.FINISHED;
    }

    /**
     * Auto renewal without wait period.
     * Updates maturity date and amount and posts interest.
     */
    private void processAutoRenewalWithoutWaitPeriod(StringBuilder errors) {

        final List<SavingsAccount> savingsAccounts = savingAccountRepositoryWrapper.findSavingAccountByStatus(SavingsAccountStatusType.MATURED.getValue());

        for (final SavingsAccount savingsAccount : savingsAccounts) {

            if (!savingsAccount.isAutoRenewal()
                    || !savingsAccount.depositAccountType().isFixedDeposit()
                    || savingsAccount.getSummary().getAccountBalance().compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            try {

                savingAccountAssembler.assignSavingAccountHelpers(savingsAccount);

                final SavingsProduct product = fixedDepositProductRepository.findById(savingsAccount.productId()).orElse(null);

                savingsAccountWritePlatformService.updaterenewalMaturityDateAndAmount(savingsAccount, product);

                depositAccountWritePlatformService.postInterestAfterAutoRenewal(savingsAccount.getId(), DepositAccountType.FIXED_DEPOSIT);

                log.info("Auto renewal completed for FD account: {}", savingsAccount.getId());

            } catch (final Exception e) {

                final Throwable realCause = e.getCause() != null ? e.getCause() : e;

                errors.append("Failed to process auto renewal for Savings account with id ")
                        .append(savingsAccount.getId())
                        .append(" with message ")
                        .append(realCause.getMessage())
                        .append(System.lineSeparator());

                log.error("Auto renewal failed for Savings account: {}",
                        savingsAccount.getId(), e);
            }
        }

        log.info("FD accounts eligible for auto renewal: {}", savingsAccounts.size());
    }

    /**
     * Auto renewal with wait period.
     * Closes the existing FD and creates, approves and activates a new FD.
     */
    private void processAutoRenewalWithWaitPeriod(Integer waitPeriod, StringBuilder errors) {

        final Collection<DepositAccountData> savingsAccountData =
                depositAccountReadPlatformService.retrieveAllAccountsByStatusWithWaitPeriod(
                        DepositAccountType.FIXED_DEPOSIT,
                        SavingsAccountStatusType.MATURED.getValue(),
                        waitPeriod);


        for (final DepositAccountData acc : savingsAccountData) {

            final FixedDepositAccountData savingsAccount = (FixedDepositAccountData) acc;

            if (!savingsAccount.isAutoRenewal()) {
                continue;
            }

            try {

                // Close existing fixed deposit account.

                final JSONObject closeJson = new JSONObject();

                closeJson.put("closedOnDate", formatDate(new Date().toInstant().atZone(ZoneId.systemDefault()).toLocalDate()));
                closeJson.put("onAccountClosureId", 100);
                closeJson.put("paymentTypeId", 1L);
                closeJson.put("locale", "en");
                closeJson.put("dateFormat", "dd MMMM yyyy");

                final CommandWrapper closeCommand = new CommandWrapperBuilder()
                                .withJson(closeJson.toString())
                                .closeFixedDepositAccount(savingsAccount.getId())
                                .build();

                commandsSourceWritePlatformService.logCommandSource(closeCommand);

                // Retrieve FD account template.

                final FixedDepositAccountData account =
                        (FixedDepositAccountData) depositAccountReadPlatformService.retrieveTemplate(
                                DepositAccountType.FIXED_DEPOSIT,
                                savingsAccount.getClientId(),
                                null,
                                savingsAccount.getDepositProductId(),
                                false);

                // Prepare new FD account.

                final FixedDepositAccountCreateData createData = new FixedDepositAccountCreateData();

                final ChartData chart = new ChartData();
                final List<ChartData> charts = new ArrayList<>();

                chart.setActiveChart(true);
                chart.setDateFormat("dd MMMM yyyy");
                chart.setLocale("en");

                chart.setFromDate(formatDate(account.getAccountChart().fromDate()));

                if (account.getAccountChart().endDate() != null) {
                    chart.setEndDate(formatDate(account.getAccountChart().endDate()));
                }

                chart.setChartSlabs(account.getAccountChart().getChartSlabs());

                charts.add(chart);

                createData.setProductId(savingsAccount.getDepositProductId());
                createData.setNominalAnnualInterestRate(account.getNominalAnnualInterestRate());
                createData.setWithHoldTax(account.isWithHoldTax());
                createData.setAutoRenewal(account.isAutoRenewal());

                createData.setInterestCompoundingPeriodType(account.getInterestCompoundingPeriodType().getId());

                createData.setInterestPostingPeriodType(account.getInterestPostingPeriodType().getId());

                createData.setInterestCalculationType(account.getInterestCalculationType().getId());

                createData.setInterestCalculationDaysInYearType(account.getInterestCalculationDaysInYearType().getId());

                createData.setPreClosurePenalApplicable(account.isPreClosurePenalApplicable());
                createData.setPreClosurePenalInterest(account.getPreClosurePenalInterest());

                createData.setPreClosurePenalInterestOnTypeId(
                        account.getPreClosurePenalInterestOnType() != null
                                ? account.getPreClosurePenalInterestOnType().getId() : null);

                createData.setMinDepositTerm(account.getMinDepositTerm());

                createData.setMinDepositTermTypeId(account.getMinDepositTermType().getId());

                createData.setTransferInterestToSavings(account.getTransferInterestToSavings());

                createData.setDepositAmount(savingsAccount.getMaturityAmount());
                createData.setDepositPeriod(savingsAccount.getDepositPeriod());

                createData.setDepositPeriodFrequencyId(savingsAccount.getDepositPeriodFrequency().getId());

                createData.setSubmittedOnDate(formatDate(new Date().toInstant().atZone(ZoneId.systemDefault()).toLocalDate()));
                createData.setLocale("en");
                createData.setDateFormat("dd MMMM yyyy");
                createData.setMonthDayFormat("dd MMM");
                createData.setClientId(savingsAccount.getClientId());
                createData.setCharts(charts);

                final String newAccJson = new Gson().toJson(createData);

                // Create new FD account.

                final CommandWrapper newAccCommand = new CommandWrapperBuilder()
                                .withJson(newAccJson)
                                .createFixedDepositAccount()
                                .build();

                final CommandProcessingResult newAccResult =
                        commandsSourceWritePlatformService.logCommandSource(newAccCommand);

                // Approve new FD account.

                final JSONObject approveJson = new JSONObject();

                approveJson.put("approvedOnDate", formatDate(new Date().toInstant().atZone(ZoneId.systemDefault()).toLocalDate()));
                approveJson.put("locale", "en");
                approveJson.put("dateFormat", "dd MMMM yyyy");

                final CommandWrapper approveCommand = new CommandWrapperBuilder()
                                .withJson(approveJson.toString())
                                .approveFixedDepositAccountApplication(newAccResult.getResourceId())
                                .build();

                final CommandProcessingResult approveResult = commandsSourceWritePlatformService.logCommandSource(approveCommand);

                // Activate new FD account.

                final JSONObject activateJson = new JSONObject();

                activateJson.put("activatedOnDate", formatDate(new Date().toInstant().atZone(ZoneId.systemDefault()).toLocalDate()));
                activateJson.put("locale", "en");
                activateJson.put("dateFormat", "dd MMMM yyyy");

                final CommandWrapper activateCommand = new CommandWrapperBuilder()
                                .withJson(activateJson.toString())
                                .fixedDepositAccountActivation(approveResult.getResourceId())
                                .build();

                commandsSourceWritePlatformService.logCommandSource(activateCommand);

                log.info("FD auto renewal completed. Old account: {}, New account: {}",
                        savingsAccount.getId(), newAccResult.getResourceId());

            } catch (final Exception e) {

                final Throwable realCause = e.getCause() != null ? e.getCause() : e;

                errors.append("Failed to process auto renewal for Savings account with id ")
                        .append(savingsAccount.getId())
                        .append(" with message ")
                        .append(realCause.getMessage())
                        .append(System.lineSeparator());

                log.error("FD auto renewal failed for account: {}",
                        savingsAccount.getId(), e);
            }
        }

        log.info("FD accounts eligible for wait-period auto renewal: {}",
                savingsAccountData.size());
    }

    private String formatDate(LocalDate date) {
        return date != null ? date.format(DateTimeFormatter.ofPattern("dd MMMM yyyy")) : null;
    }
}