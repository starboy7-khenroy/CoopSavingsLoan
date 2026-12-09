package model;

/**
 * ABSTRACTION via an interface: any way of calculating interest must follow this contract.
 * Today we only use flat interest, but another policy could be added without changing Loan.
 */
public interface InterestPolicy {
    double calculateInterest(double principal, int months);
}
