package aurelia;
import java.io.*;
public class FileHandler {
    public static void save(ExpenseTracker tracker, String path) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(path))) {
            out.writeObject(tracker);
        }
    }
    public static ExpenseTracker load(String path) throws IOException, ClassNotFoundException {
        File file = new File(path);
        if (!file.exists()) return new ExpenseTracker();
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            return (ExpenseTracker) in.readObject();
        }
    }
}

