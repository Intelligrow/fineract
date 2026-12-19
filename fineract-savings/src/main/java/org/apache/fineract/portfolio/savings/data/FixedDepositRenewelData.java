package org.apache.fineract.portfolio.savings.data;

import java.math.BigDecimal;

public class FixedDepositRenewelData {

    private Long fdtype;
    private Long reneweltype;
    private BigDecimal withdrawamount;
    private BigDecimal transactionamount;
    private Integer fullrenewal;


    public FixedDepositRenewelData(Long fdtype, Long reneweltype, BigDecimal withdrawamount,
                                   BigDecimal transactionamount, Integer fullrenewal) {
        super();
        this.fdtype = fdtype;
        this.reneweltype = reneweltype;
        this.withdrawamount = withdrawamount;
        this.transactionamount = transactionamount;
        this.fullrenewal = fullrenewal;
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
