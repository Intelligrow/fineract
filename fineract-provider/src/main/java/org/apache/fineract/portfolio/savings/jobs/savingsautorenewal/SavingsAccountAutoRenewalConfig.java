package org.apache.fineract.portfolio.savings.jobs.savingsautorenewal;
import lombok.RequiredArgsConstructor;

import org.apache.fineract.infrastructure.jobs.service.JobName;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
@RequiredArgsConstructor
public class SavingsAccountAutoRenewalConfig {
    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Autowired
    private SavingsAccountAutoRenewalTasklet savingsAccountAutoRenewalTasklet;

    @Bean
    protected Step savingsAccountAutoRenewalStep() {
        return new StepBuilder(
                JobName.SAVINGS_ACCOUNT_AUTO_RENEWAL.name(),
                jobRepository)
                .tasklet(savingsAccountAutoRenewalTasklet, transactionManager)
                .build();
    }

    @Bean
    public Job savingsAccountAutoRenewalJob() {
        return new JobBuilder(
                JobName.SAVINGS_ACCOUNT_AUTO_RENEWAL.name(),
                jobRepository)
                .start(savingsAccountAutoRenewalStep())
                .incrementer(new RunIdIncrementer())
                .build();
    }
}
