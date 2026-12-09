package model;

import java.time.LocalDate;

/** A savings contribution made by a member. */
public class Contribution extends Transaction {

    public Contribution(int id, int memberId, double amount, LocalDate date, String note) {
        super(id, memberId, amount, date, note);
    }

    /** METHOD OVERLOADING: shorter constructor for "today's" contribution. */
    public Contribution(int memberId, double amount) {
        this(0, memberId, amount, LocalDate.now(), "");
    }

    @Override
    public String getType() { return "CONTRIBUTION"; }
}
