package aurelia;
import java.io.Serializable;
public class SavingsGoal implements Serializable {
    private static final long serialVersionUID = 1L;
    private String name;
    private double target, saved;
    public SavingsGoal(String name, double target) {
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Enter goal name.");
        if (!Double.isFinite(target) || target <= 0) throw new IllegalArgumentException("Invalid target.");
        this.name = name.trim(); this.target = target;
    }
    public String getName() { return name; }
    public double getTarget() { return target; }
    public double getSaved() { return saved; }
    public void addSavings(double amount) {
        if (!Double.isFinite(amount) || amount <= 0 || amount > target - saved) throw new IllegalArgumentException("Enter a positive amount within the remaining target.");
        saved += amount;
    }
}
