package it.vistafamiglia.student.service;


/**
 * Classe pour les statistiques d'onboarding
 */
public  class OnboardingStats {
    private final long total;
    private final long blocked;
    private final long pendingB2;
    private final long completed;

    public OnboardingStats(long total, long blocked, long pendingB2, long completed) {
        this.total = total;
        this.blocked = blocked;
        this.pendingB2 = pendingB2;
        this.completed = completed;
    }

    public long getTotal() { return total; }
    public long getBlocked() { return blocked; }
    public long getPendingB2() { return pendingB2; }
    public long getCompleted() { return completed; }
}
