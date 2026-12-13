package aurelia;
import java.io.Serializable;

public abstract class Transaction implements Serializable {
    private static final long serialVersionUID = 1L;
    private String title, category, date;
    private double amount;
    public Transaction(String title, String category, String date, double amount) {
        setTitle(title); setCategory(category); setDate(date); setAmount(amount);
    }
    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public String getDate() { return date; }
    public double getAmount() { return amount; }
    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) throw new IllegalArgumentException("Enter a title.");
        this.title = title.trim();
    }
    public void setCategory(String category) {
        if (category == null || category.trim().isEmpty()) throw new IllegalArgumentException("Enter a category.");
        this.category = category.trim();
    }
    public void setDate(String date) {
        if (date == null || date.trim().isEmpty()) throw new IllegalArgumentException("Select a date.");
        this.date = date;
    }
    public void setAmount(double amount) {
        if (!Double.isFinite(amount) || amount <= 0) throw new IllegalArgumentException("Amount must be positive and finite.");
        this.amount = amount;
    }
    public abstract String getType();
    public abstract double getSignedAmount();
    public String displayInfo() { return getType() + " | " + title + " | " + amount; }
    @Override public String toString() { return displayInfo(); }
}
