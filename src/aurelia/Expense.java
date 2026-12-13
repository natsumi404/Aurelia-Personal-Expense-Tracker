package aurelia;
public class Expense extends Transaction {
    private static final long serialVersionUID = 1L;
    public Expense(String title, String category, String date, double amount) {
        super(title, category, date, amount);
    }
    @Override public String getType() { return "Expense"; }
    @Override public double getSignedAmount() { return -getAmount(); }
}
