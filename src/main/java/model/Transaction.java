package model;

import java.time.LocalDate;

/**
 * Abstract parent of every money movement (contribution, disbursement, repayment).
 * ABSTRACTION + INHERITANCE: the three subclasses share the common fields here.
 */
public abstract class Transaction {
    private int id;
    private int memberId;
    private double amount;
    private LocalDate date;
    private String note;

    public Transaction(int id, int memberId, double amount, LocalDate date, String note) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        this.id = id;
        this.memberId = memberId;
        this.amount = amount;
        this.date = date;
        this.note = note;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getMemberId() { return memberId; }
    public double getAmount() { return amount; }
    public LocalDate getDate() { return date; }
    public String getNote() { return note; }

    /** Each subclass answers differently (POLYMORPHISM). */
    public abstract String getType();

    public String getSummary() {
        return getType() + ": NGN " + String.format("%,.2f", amount) + " on " + date;
    }
}
