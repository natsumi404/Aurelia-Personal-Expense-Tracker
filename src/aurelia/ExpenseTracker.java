package aurelia;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
public class ExpenseTracker implements Serializable {
    private static final long serialVersionUID = 1L;
    private ArrayList<Transaction> transactions = new ArrayList<>();
    private ArrayList<Budget> budgets = new ArrayList<>();
    private ArrayList<SavingsGoal> goals = new ArrayList<>();
    public void addTransaction(Transaction t) { transactions.add(t); }
    public void deleteTransaction(Transaction t) { transactions.remove(t); }
    public ArrayList<Transaction> getTransactions() { return new ArrayList<>(transactions); }
    public ArrayList<Transaction> search(String keyword) {
        ArrayList<Transaction> results = new ArrayList<>();
        for (Transaction t : transactions) {
            if ((t.getTitle()+" "+t.getCategory()+" "+t.getDate()+" "+t.getType()).toLowerCase().contains(keyword.toLowerCase())) results.add(t);
        }
        return results;
    }
    public double getIncome() {
        double total = 0;
        for (Transaction t : transactions) if (t instanceof Income) total += t.getAmount();
        return total;
    }
    public double getExpenses() {
        double total = 0;
        for (Transaction t : transactions) if (t instanceof Expense) total += t.getAmount();
        return total;
    }
    public double getBalance() {
        double total = 0;
        for (Transaction t : transactions) total += t.getSignedAmount();
        return total;
    }
    public HashMap<String, Double> getCategoryTotals() {
        HashMap<String, Double> totals = new HashMap<>();
        for (Transaction t : transactions) {
            if (t instanceof Expense) {
                String c = t.getCategory();
                if (!totals.containsKey(c)) totals.put(c, 0.0);
                totals.put(c, totals.get(c) + t.getAmount());
            }
        }
        return totals;
    }
    public void addBudget(Budget b) {
        for (Budget old : budgets) {
            if (old.getCategory().equalsIgnoreCase(b.getCategory()) && old.getMonth().equals(b.getMonth())) {
                old.setLimit(b.getLimit()); return;
            }
        }
        budgets.add(b);
    }
    public ArrayList<Budget> getBudgets() { return new ArrayList<>(budgets); }
    public void deleteBudget(Budget b) { budgets.remove(b); }
    public double getSpent(Budget b) {
        double total = 0;
        for (Transaction t : transactions) {
            if (t instanceof Expense && t.getCategory().equalsIgnoreCase(b.getCategory()) && t.getDate().startsWith(b.getMonth())) total += t.getAmount();
        }
        return total;
    }
    public void addGoal(SavingsGoal g) { goals.add(g); }
    public void deleteGoal(SavingsGoal g) { goals.remove(g); }
    public ArrayList<SavingsGoal> getGoals() { return new ArrayList<>(goals); }
}
