package model;

import java.time.LocalDate;

/** Money paid out to a member when an approved loan is disbursed. */
public class LoanDisbursement extends Transaction {
    private int loanId;

    public LoanDisbursement(int id, int memberId, int loanId, double amount,
                            LocalDate date, String note) {
        super(id, memberId, amount, date, note);
        this.loanId = loanId;
    }

    public int getLoanId() { return loanId; }

    @Override
    public String getType() { return "DISBURSEMENT"; }
}
