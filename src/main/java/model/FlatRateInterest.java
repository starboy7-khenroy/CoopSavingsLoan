package model;

/** Flat interest: a fixed percentage of the loan amount (default 10%). */
public class FlatRateInterest implements InterestPolicy {
    private final double rate;

    public FlatRateInterest(double rate) { this.rate = rate; }

    public FlatRateInterest() { this(Loan.DEFAULT_INTEREST_RATE); }

    public double getRate() { return rate; }

    @Override
    public double calculateInterest(double principal, int months) {
        return principal * rate;   // flat: months does not change the interest
    }
}
