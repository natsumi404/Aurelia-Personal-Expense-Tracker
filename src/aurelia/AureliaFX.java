
package aurelia;

import javafx.scene.Node;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.ComboBoxBase;
import javafx.scene.control.ListCell;
import javafx.scene.media.AudioClip;
import javafx.scene.input.MouseEvent;
import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.chart.*;
import javafx.geometry.Insets;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.animation.FadeTransition;
import javafx.util.Duration;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.ArrayList;
import java.io.File;

public class AureliaFX extends Application {
	private AudioClip clickSound;
    private ExpenseTracker tracker;

    private final String path =
            System.getProperty("user.home")
            + File.separator + "aurelia-data.dat";

    private String loadError;
    private boolean safeToSave = true;

    private BorderPane root;
    private VBox page;
    private Scene scene;

    private boolean kawaii = false;

    private Label brand;
    private Label tagline;

    private final ArrayList<Button> navigation =
            new ArrayList<>();

    private Runnable currentPage;

    private final String[] categories = {
        "Food", "Shopping", "Transport",
        "Education", "Health", "Bills",
        "Entertainment", "Allowance",
        "Salary", "Other"
    };

    // ==========================================
    // THEME MANAGEMENT
    // ==========================================

    private String themed(String classic, String cute) {
        return kawaii ? cute : classic;
    }

    private void applyTheme(javafx.scene.Parent target) {

        target.getStylesheets().clear();

        java.net.URL url = getClass().getResource(
            kawaii ? "cotton-candy.css" : "style.css"
        );

        if (url != null) {
            target.getStylesheets().add(
                url.toExternalForm()
            );
        }
    }

    private void switchTheme(boolean cute) {
        boolean changed = kawaii != cute;
        kawaii = cute;
        applyTheme(root);

        brand.setText(
            themed("Aurelia", "♡ Aurelia ♡")
        );

        tagline.setText(
            themed(
                "THE ART OF SAVING",
                "MY LITTLE MONEY DIARY"
            )
        );

        String[] names;

        if (cute) {
            names = new String[] {
                "☁  Overview",
                "♡  Money diary",
                "🎀  Budgets",
                "🌷 Dream savings",
                "☆  Analytics"
            };
        } else {
            names = new String[] {
                "Overview",
                "Transactions",
                "Budgets",
                "Savings goals",
                "Analytics"
            };
        }

        for (int i = 0; i < navigation.size(); i++) {
            navigation.get(i).setText(names[i]);
        }

        if (currentPage != null) currentPage.run();

        if (changed && clickSound != null) {
            clickSound.play();
        }
    }

    // ==========================================
    // FILE HANDLING
    // ==========================================

    @Override
    public void init() {

        try {
            tracker = FileHandler.load(path);

        } catch (Exception e) {

            tracker = new ExpenseTracker();

            loadError = e.getMessage();

            safeToSave = false;
        }
    }

    @Override
    public void stop() {

        if (safeToSave) {

            try {
                FileHandler.save(tracker, path);

            } catch (Exception e) {

                System.err.println(
                    "Save failed: " + e.getMessage()
                );
            }
        }
    }

    private void save() {

        if (!safeToSave) {

            alert(
                "Original file could not be loaded. "
                + "Changes are not being saved."
            );

            return;
        }

        try {
            FileHandler.save(tracker, path);

        } catch (Exception e) {

            alert("Save failed: " + e.getMessage());
        }
    }

    // ==========================================
    // MAIN METHOD
    // ==========================================

    public static void main(String[] args) {
        Application.launch(args);
    }

    // ==========================================
    // APPLICATION WINDOW
    // ==========================================

    @Override
    public void start(Stage stage) {
    	try {
    	    clickSound = new AudioClip(
    	        getClass().getResource("ios-style-click.wav")
    	        .toExternalForm()
    	    );

    	    clickSound.setVolume(0.15);

    	} catch (Exception ex) {
    	    System.out.println("Audio loading failed: "
    	        + ex.getMessage());
    	}

        root = new BorderPane();

        VBox side = new VBox(14);

        side.getStyleClass().add("sidebar");

        side.setPrefWidth(220);

        brand = new Label("Aurelia");

        brand.getStyleClass().add("brand");

        tagline = new Label("PERSONAL FINANCE");

        side.getChildren().addAll(
            brand,
            tagline,
            new Separator()
        );

        nav(side, "Overview", this::dashboard);

        nav(side, "Transactions", this::transactions);

        nav(side, "Budgets", this::budgets);

        nav(side, "Savings goals", this::goals);

        nav(side, "Analytics", this::analytics);

        Region spacer = new Region();

        VBox.setVgrow(spacer, Priority.ALWAYS);

        // Theme selector

        ComboBox<String> theme = new ComboBox<>(
            FXCollections.observableArrayList(
                "Champagne Noir",
                "Cotton Candy"
            )
        );

        theme.setValue("Champagne Noir");

        theme.setMaxWidth(Double.MAX_VALUE);

        theme.setOnAction(e ->
            switchTheme(
                "Cotton Candy".equals(theme.getValue())
            )
        );

        side.getChildren().addAll(
            spacer,
            new Label("APPEARANCE"),
            theme,
            new Label("PRIVATE / LOCAL STORAGE"),
            new Label("Tasspia & Nahida")
        );

        root.setLeft(side);

        dashboard();

        scene = new Scene(root, 1180, 760);

        applyTheme(root);

        stage.setTitle(
            "Aurelia | Personal Expense Tracker"
        );

        stage.setMinWidth(850);

        stage.setMinHeight(600);

        stage.setScene(scene);
        
        scene.addEventFilter(MouseEvent.MOUSE_CLICKED, e -> {

            Node node = e.getPickResult().getIntersectedNode();

            // Ignore clicks inside dropdowns
            Node current = node;

            while (current != null) {
                if (current instanceof ComboBoxBase ||
                    current instanceof ListCell) {
                    return;
                }

                current = current.getParent();
            }

            // Play sound for normal buttons
            while (node != null) {

                if (node instanceof ButtonBase) {

                    if (clickSound != null) {
                        clickSound.play();
                    }

                    break;
                }

                node = node.getParent();
            }
        });

        stage.show();

        if (!safeToSave) {

            alert(
                "Could not restore data. "
                + "Original file preserved. "
                + loadError
            );
        }
    }

    // ==========================================
    // NAVIGATION
    // ==========================================

    private void nav(
            VBox side,
            String name,
            Runnable action) {

        Button b = new Button(name);

        b.getStyleClass().add("nav");

        b.setMaxWidth(Double.MAX_VALUE);

        b.setOnAction(e -> action.run());

        side.getChildren().add(b);

        navigation.add(b);
    }

    // ==========================================
    // PAGE DESIGN
    // ==========================================

    private void begin(String title, String subtitle) {

        page = new VBox(20);

        page.setPadding(new Insets(32));

        Label h = new Label(title);

        h.getStyleClass().add("heading");

        Label s = new Label(subtitle);

        s.getStyleClass().add("muted");

        page.getChildren().addAll(h, s);

        ScrollPane scroll = new ScrollPane(page);

        scroll.setFitToWidth(true);

        root.setCenter(scroll);

        // Cotton Candy fade-in animation

        if (kawaii) {

            FadeTransition fade = new FadeTransition(
                Duration.millis(280),
                page
            );

            fade.setFromValue(0.35);

            fade.setToValue(1);

            fade.play();
        }
    }

    private String money(double n) {

        return String.format("Tk %,.2f", n);
    }

    private VBox card(String title, String value) {

        Label t = new Label(title);

        t.getStyleClass().add("muted");

        Label v = new Label(value);

        v.getStyleClass().add("amount");

        VBox box = new VBox(12, t, v);

        box.getStyleClass().add("panel");

        box.setMaxWidth(Double.MAX_VALUE);

        HBox.setHgrow(box, Priority.ALWAYS);

        return box;
    }

    private Button button(
            String name,
            Runnable action) {

        Button b = new Button(name);

        b.setOnAction(e -> action.run());

        return b;
    }

    // ==========================================
    // DASHBOARD
    // ==========================================

    private void dashboard() {

        currentPage = this::dashboard;

        begin(
            themed(
            	"The Wealth Edit.",
                "Hello, sunshine! ♡"
            ),
            themed(
            	"Spend mindfully. Save beautifully.",
                "Little savings, big dreams. ☁"
            )
        );
        
        HBox cards = new HBox(
        	    16,

        	    card(
        	        "TOTAL INCOME",
        	        money(tracker.getIncome())
        	    ),

        	    card(
        	        "TOTAL EXPENSES",
        	        money(tracker.getExpenses())
        	    ),

        	    card(
        	        "TOTAL BALANCE",
        	        money(tracker.getBalance())
        	    )
        	);

        page.getChildren().addAll(

            cards,

            button(
                themed(
                    "+ New transaction",
                    "♡ Add transaction"
                ),
                this::addTransaction
            ),

            chart(),

            new Label("TRANSACTION HISTORY"),

            table(tracker.getTransactions())
        );
    }

    // ==========================================
    // PIE CHART
    // ==========================================

    private PieChart chart() {

        PieChart pie = new PieChart();

        HashMap<String, Double> totals =
                tracker.getCategoryTotals();

        for (String c : totals.keySet()) {

            pie.getData().add(
                new PieChart.Data(c, totals.get(c))
            );
        }

        if (totals.isEmpty()) {

            pie.setTitle(
                themed(
                    "No expenses yet",
                    "Your spending diary is empty ♡"
                )
            );

        } else {

            pie.setTitle(
                themed(
                    "Spending by category",
                    "My spending diary ♡"
                )
            );
        }

        pie.setPrefHeight(280);

        pie.setAnimated(false);

        return pie;
    }

    // ==========================================
    // TRANSACTION TABLE
    // ==========================================

    private TableView<Transaction> table(
            java.util.List<Transaction> items) {

        TableView<Transaction> t = new TableView<>(
            FXCollections.observableArrayList(items)
        );

        column(t, "Date", Transaction::getDate);

        column(
            t,
            "Description",
            Transaction::getTitle
        );

        column(
            t,
            "Category",
            Transaction::getCategory
        );

        column(t, "Type", Transaction::getType);

        column(
            t,
            "Amount",
            x -> money(x.getSignedAmount())
        );

        t.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        t.setPrefHeight(300);

        return t;
    }

    private void column(
            TableView<Transaction> table,
            String title,
            java.util.function.Function<
                Transaction, String
            > getter) {

        TableColumn<Transaction, String> c =
                new TableColumn<>(title);

        c.setCellValueFactory(
            x -> new SimpleStringProperty(
                getter.apply(x.getValue())
            )
        );

        table.getColumns().add(c);
    }

    // ==========================================
    // TRANSACTIONS PAGE
    // ==========================================

    private void transactions() {

        currentPage = this::transactions;

        begin(
            themed(
                "Transactions",
                "♡ Money diary"
            ),
            "Manage and search your income and expenses."
        );

        TableView<Transaction> t =
                table(tracker.getTransactions());

        TextField search = new TextField();

        search.setPromptText(
            "Search title, category, date or type"
        );

        HBox.setHgrow(search, Priority.ALWAYS);

        search.textProperty().addListener(
            (o, a, b) ->
                t.getItems().setAll(tracker.search(b))
        );

        Button addButton = button(
            themed("+ Add", "♡ Add"),
            this::addTransaction
        );

        Button deleteButton = button(
            "Delete selected",

            () -> {

                Transaction selected =
                    t.getSelectionModel().getSelectedItem();

                if (selected == null) {

                    alert("Select a transaction first.");

                    return;
                }

                if (confirm("Delete this transaction?")) {

                    tracker.deleteTransaction(selected);

                    save();

                    transactions();
                }
            }
        );

        page.getChildren().addAll(

            new HBox(
                12,
                search,
                addButton,
                deleteButton
            ),

            t
        );
    }

    // ==========================================
    // ADD TRANSACTION
    // ==========================================

    private void addTransaction() {

        Dialog<ButtonType> d = dialog(
            themed(
                "New transaction",
                "♡ New diary entry"
            )
        );

        ComboBox<String> type = new ComboBox<>(
            FXCollections.observableArrayList(
                "Expense",
                "Income"
            )
        );

        type.setValue("Expense");

        TextField title = new TextField();

        title.setPromptText("Description");

        ComboBox<String> cat = new ComboBox<>(
            FXCollections.observableArrayList(categories)
        );

        cat.setValue("Food");

        cat.setEditable(true);

        DatePicker date = new DatePicker(
            LocalDate.now()
        );

        TextField amount = new TextField();

        amount.setPromptText("Amount in BDT");

        VBox form = new VBox(

            10,

            new Label("Type"),
            type,

            new Label("Description"),
            title,

            new Label("Category"),
            cat,

            new Label("Date"),
            date,

            new Label("Amount (BDT)"),
            amount
        );

        form.setPadding(new Insets(15));

        d.getDialogPane().setContent(form);

        d.getDialogPane()
            .lookupButton(ButtonType.OK)
            .addEventFilter(

                javafx.event.ActionEvent.ACTION,

                e -> {

                    try {

                        if (date.getValue() == null) {

                            throw new IllegalArgumentException(
                                "Select date."
                            );
                        }

                        double n = Double.parseDouble(
                            amount.getText()
                        );

                        String c = cat.getEditor().getText();

                        Transaction tr;

                        if (type.getValue().equals("Income")) {

                            tr = new Income(
                                title.getText(),
                                c,
                                date.getValue().toString(),
                                n
                            );

                        } else {

                            tr = new Expense(
                                title.getText(),
                                c,
                                date.getValue().toString(),
                                n
                            );
                        }

                        tracker.addTransaction(tr);

                        save();

                    } catch (NumberFormatException ex) {

                        alert("Enter a valid number.");

                        e.consume();

                    } catch (IllegalArgumentException ex) {

                        alert(ex.getMessage());

                        e.consume();
                    }
                }
            );

        if (
            d.showAndWait().orElse(ButtonType.CANCEL)
            == ButtonType.OK
        ) {
            transactions();
        }
    }

    // ==========================================
    // DIALOG DESIGN
    // ==========================================

    private Dialog<ButtonType> dialog(String title) {

        Dialog<ButtonType> d = new Dialog<>();

        d.setTitle(title);

        d.getDialogPane().getButtonTypes().addAll(
            ButtonType.OK,
            ButtonType.CANCEL
        );

        applyTheme(d.getDialogPane());

        return d;
    }

    // ==========================================
    // MONTHLY BUDGETS
    // ==========================================

    private void budgets() {

        currentPage = this::budgets;

        begin(
            themed(
                "Monthly budgets",
                "🎀 Spending planner"
            ),
            "Set spending limits and track your progress."
        );

        TextField cat = new TextField();

        cat.setPromptText("Category");

        TextField month = new TextField(
            YearMonth.now().toString()
        );

        TextField limit = new TextField();

        limit.setPromptText("Limit (BDT)");

        Button setBudget = button(

            themed("Set budget", "♡ Set budget"),

            () -> {

                try {

                    Budget b = new Budget(
                        cat.getText(),
                        month.getText(),
                        Double.parseDouble(limit.getText())
                    );

                    tracker.addBudget(b);

                    save();

                    budgets();

                } catch (IllegalArgumentException e) {

                    alert(
                        "Invalid budget: " + e.getMessage()
                    );
                }
            }
        );

        page.getChildren().add(

            new HBox(
                10,
                cat,
                month,
                limit,
                setBudget
            )
        );

        for (Budget b : tracker.getBudgets()) {

            double spent = tracker.getSpent(b);

            ProgressBar p = new ProgressBar(
                Math.min(1, spent / b.getLimit())
            );

            p.setMaxWidth(Double.MAX_VALUE);

            String status = "";

            if (spent > b.getLimit()) {

                status = themed(
                    "  • OVER BUDGET",
                    "  ♡ Budget exceeded!"
                );
            }

            Button remove = button(

                "Remove",

                () -> {

                    tracker.deleteBudget(b);

                    save();

                    budgets();
                }
            );

            VBox panel = new VBox(

                12,

                new Label(
                    b.getCategory()
                    + " / "
                    + b.getMonth()
                ),

                new Label(
                    money(spent)
                    + " of "
                    + money(b.getLimit())
                    + status
                ),

                p,

                remove
            );

            panel.getStyleClass().add("panel");

            page.getChildren().add(panel);
        }
    }

    // ==========================================
    // SAVINGS GOALS
    // ==========================================

    private void goals() {

        currentPage = this::goals;

        begin(

            themed(
                "Savings goals",
                "🌷 Dream savings"
            ),

            themed(
                "Make room for what matters. Progress is tracked separately from your balance.",
                "Every little saving brings you closer to your dreams! ♡"
            )
        );

        TextField name = new TextField();

        name.setPromptText("Goal name");

        TextField target = new TextField();

        target.setPromptText("Target (BDT)");

        Button createGoal = button(

            themed(
                "Create goal",
                "♡ Create a dream"
            ),

            () -> {

                try {

                    SavingsGoal goal = new SavingsGoal(
                        name.getText(),
                        Double.parseDouble(target.getText())
                    );

                    tracker.addGoal(goal);

                    save();

                    goals();

                } catch (IllegalArgumentException e) {

                    alert(e.getMessage());
                }
            }
        );

        page.getChildren().add(

            new HBox(
                10,
                name,
                target,
                createGoal
            )
        );

        for (SavingsGoal g : tracker.getGoals()) {

            ProgressBar p = new ProgressBar(
                g.getSaved() / g.getTarget()
            );

            p.setMaxWidth(Double.MAX_VALUE);

            TextField amount = new TextField();

            amount.setPromptText("Contribution");

            Button addSavings = button(

                themed(
                    "Add savings",
                    "♡ Add savings"
                ),

                () -> {

                    try {

                        g.addSavings(
                            Double.parseDouble(
                                amount.getText()
                            )
                        );

                        save();

                        goals();

                        if (kawaii) {

                            if (g.getSaved() >= g.getTarget()) {

                                celebrate(
                                    "Yay! You achieved your dream! 🎀"
                                );

                            } else {

                                celebrate(
                                    "Yay! You are closer to your dream! ♡"
                                );
                            }
                        }

                    } catch (IllegalArgumentException e) {

                        alert(e.getMessage());
                    }
                }
            );

            Button remove = button(

                "Remove",

                () -> {

                    tracker.deleteGoal(g);

                    save();

                    goals();
                }
            );

            VBox panel = new VBox(

                12,

                new Label(
                	themed("", "🌷 ") + g.getName()
                ),

                new Label(
                    money(g.getSaved())
                    + " / "
                    + money(g.getTarget())
                ),

                p,

                new HBox(
                    10,
                    amount,
                    addSavings
                ),

                remove
            );

            panel.getStyleClass().add("panel");

            page.getChildren().add(panel);
        }
    }

    // ==========================================
    // ANALYTICS PAGE
    // ==========================================

    private void analytics() {

        currentPage = this::analytics;

        begin(

            themed(
                "Spending analytics",
                "☆ Money insights"
            ),

            "Understand where your money goes."
        );

        CategoryAxis x = new CategoryAxis();

        NumberAxis y = new NumberAxis();

        BarChart<String, Number> bar =
                new BarChart<>(x, y);

        XYChart.Series<String, Number> series =
                new XYChart.Series<>();

        series.setName("All-time totals (BDT)");

        series.getData().addAll(

            new XYChart.Data<>(
                "Income",
                tracker.getIncome()
            ),

            new XYChart.Data<>(
                "Expenses",
                tracker.getExpenses()
            )
        );

        bar.getData().add(series);

        bar.setAnimated(false);

        page.getChildren().addAll(
            chart(),
            bar
        );
    }

    // ==========================================
    // ALERTS
    // ==========================================

    private void alert(String message) {

        Alert a = new Alert(
            Alert.AlertType.WARNING,
            message,
            ButtonType.OK
        );

        applyTheme(a.getDialogPane());

        a.showAndWait();
    }

    private void celebrate(String message) {

        Alert a = new Alert(
            Alert.AlertType.INFORMATION,
            message,
            ButtonType.OK
        );

        a.setTitle("Little victories ♡");

        a.setHeaderText(null);

        applyTheme(a.getDialogPane());

        a.showAndWait();
    }

    private boolean confirm(String message) {

        Alert a = new Alert(
            Alert.AlertType.CONFIRMATION,
            message,
            ButtonType.YES,
            ButtonType.NO
        );

        applyTheme(a.getDialogPane());

        return a.showAndWait()
                .orElse(ButtonType.NO)
                == ButtonType.YES;
    }
}
