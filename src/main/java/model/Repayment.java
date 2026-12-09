package model;

import java.time.LocalDate;

/** A payment made by a member towards a loan. */
public class Repayment extends Transaction {
    private int loanId;

    public Repayment(int id, int memberId, int loanId, double amount,
                     LocalDate date, String note) {
        super(id, memberId, amount, date, note);
        this.loanId = loanId;
    }

    public int getLoanId() { return loanId; }

    @Override
    public String getType() { return "REPAYMENT"; }
}
