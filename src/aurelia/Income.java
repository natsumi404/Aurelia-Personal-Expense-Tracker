package aurelia;
public class Income extends Transaction {
    private static final long serialVersionUID = 1L;
    public Income(String title, String category, String date, double amount) {
        super(title, category, date, amount);
    }
    @Override public String getType() { return "Income"; }
    @Override public double getSignedAmount() { return getAmount(); }
}

