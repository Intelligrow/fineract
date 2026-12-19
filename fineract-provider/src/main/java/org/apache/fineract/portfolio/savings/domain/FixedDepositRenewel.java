package org.apache.fineract.portfolio.savings.domain;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import org.apache.fineract.infrastructure.core.domain.AbstractPersistableCustom;
import org.apache.fineract.portfolio.savings.data.FixedDepositAccountData;

@Entity
@Table(name = "m_fixed_deposit_renewel")
public class FixedDepositRenewel extends AbstractPersistableCustom<Long>{

    @Column(name = "fd_id")
    private Long fdtype;

    @Column(name = "renewel_id")
    private Long reneweltype;

    @Column(name = "withdraw_amount")
    private BigDecimal withdrawamount;

    @Column(name = "renewal_amount")
    private BigDecimal transactionamount;


    @Column(name = "full_renewal")
    private Integer fullrenewal;


    @ManyToOne
    @JoinColumn(name = "id",  nullable = true)
    private static FixedDepositAccountData savingsAccount;

    public FixedDepositRenewel(){}

    public static FixedDepositRenewel RenewalDetails(Long fdtype,Long reneweltype, BigDecimal withdrawamount, BigDecimal transactionamount,
                                                     FixedDepositAccountData savingsAccount2,Integer fullrenewal) {
        return new FixedDepositRenewel(fdtype,reneweltype,withdrawamount,transactionamount,savingsAccount2,fullrenewal);
    }

    public FixedDepositRenewel(Long fdtype,Long reneweltype, BigDecimal withdrawamount, BigDecimal transactionamount,
                               FixedDepositAccountData savingsAccount2,Integer fullrenewal) {
        this.fdtype=fdtype;
        this.reneweltype = reneweltype;
        this.withdrawamount = withdrawamount;
        this.transactionamount = transactionamount;
        this.savingsAccount = savingsAccount2;
        this.fullrenewal=fullrenewal;
    }





    public Long getFdtype() {
        return fdtype;
    }

    public void setFdtype(Long fdtype) {
        this.fdtype = fdtype;
    }

    public Long getReneweltype() {
        return reneweltype;
    }

    public void setReneweltype(Long reneweltype) {
        this.reneweltype = reneweltype;
    }

    public BigDecimal getWithdrawamount() {
        return withdrawamount;
    }

    public void setWithdrawamount(BigDecimal withdrawamount) {
        this.withdrawamount = withdrawamount;
    }

    public BigDecimal getTransactionamount() {
        return transactionamount;
    }

    public void setTransactionamount(BigDecimal transactionamount) {
        this.transactionamount = transactionamount;
    }

    public Integer getFullrenewal() {
        return fullrenewal;
    }

    public void setFullrenewal(Integer fullrenewal) {
        this.fullrenewal = fullrenewal;
    }

}
