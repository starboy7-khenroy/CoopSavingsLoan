package service;

import dao.ContributionDao;
import dao.MemberDao;
import model.Contribution;
import model.Member;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Validates business rules for member contributions before delegating to ContributionDao.
 */
public class ContributionService {

    // Used to verify that a member exists and is active before recording a deposit.
    private final MemberDao memberDao;

    // Data-access dependency used to persist and query contribution records in SQLite.
    private final ContributionDao contributionDao;

    public ContributionService(MemberDao memberDao, ContributionDao contributionDao) {
        this.memberDao = memberDao;
        this.contributionDao = contributionDao;
    }

    /** Records a new contribution after checking member status, positive amount, and note. */
    public Contribution recordContribution(int memberId, double amount, String note) throws SQLException {
        requireValidId(memberId);
        requirePositiveAmount(amount);

        // Ensure the member exists and is active, so inactive or unknown accounts cannot deposit.
        Member member = memberDao.findById(memberId);
        if (member == null) {
            throw new IllegalArgumentException("Member not found with ID: " + memberId);
        }
        if (!member.isActive()) {
            throw new IllegalStateException("Cannot record contribution for an inactive member.");
        }

        // Pass note directly into the 5-arg constructor because Transaction has no setNote setter.
        String cleanedNote = (note == null) ? "" : note.trim();
        Contribution contribution = new Contribution(
                0,
                memberId,
                amount,
                LocalDate.now(),
                cleanedNote
        );

        return contributionDao.insert(contribution);
    }

    /** Returns all contributions recorded for a member. */
    public List<Contribution> getMemberContributions(int memberId) throws SQLException {
        requireValidId(memberId);
        return contributionDao.findByMemberId(memberId);
    }

    /** Returns the cumulative savings balance for a member. */
    public double getTotalSavings(int memberId) throws SQLException {
        requireValidId(memberId);
        return contributionDao.getTotalByMemberId(memberId);
    }

    /** Ensures IDs passed into contribution operations are positive numbers. */
    private void requireValidId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Member ID must be greater than zero.");
        }
    }

    /** Ensures contribution amounts are strictly greater than zero. */
    private void requirePositiveAmount(double amount) {
        if (amount <= 0 || Double.isNaN(amount) || Double.isInfinite(amount)) {
            throw new IllegalArgumentException("Contribution amount must be greater than zero.");
        }
    }
}