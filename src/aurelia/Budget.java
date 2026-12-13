package aurelia;
import java.io.Serializable;
public class Budget implements Serializable {
    private static final long serialVersionUID = 1L;
    private String category, month;
    private double limit;
    public Budget(String category, String month, double limit) {
        if (category == null || category.trim().isEmpty()) throw new IllegalArgumentException("Enter category.");
        if (month == null || !month.matches("[0-9]{4}-(0[1-9]|1[0-2])")) throw new IllegalArgumentException("Use YYYY-MM.");
        this.category = category.trim(); this.month = month; setLimit(limit);
    }
    public String getCategory() { return category; }
    public String getMonth() { return month; }
    public double getLimit() { return limit; }
    public void setLimit(double limit) {
        if (!Double.isFinite(limit) || limit <= 0) throw new IllegalArgumentException("Invalid budget limit.");
        this.limit = limit;
    }
}
