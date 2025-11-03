import java.util.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

class Product {
    private int productId;
    private String productName;
    private int quantity;
    private double price;
    private String category;

    public Product(int productId, String productName, int quantity, double price, String category) {
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.price = price;
        this.category = category;
    }

    public int getProductId() { return productId; }
    public String getProductName() { return productName; }
    public int getQuantity() { return quantity; }
    public double getPrice() { return price; }
    public String getCategory() { return category; }

    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setPrice(double price) { this.price = price; }
    public String toString() {
        return String.format("ID: %d | Name: %-18s | Qty: %4d | Price: $%7.2f | Cat: %s",
            productId, productName, quantity, price, category);
    }
}

// Custom Exceptions
class InvalidInputException extends Exception {
    public InvalidInputException(String msg) { super(msg); }
}
class ProductNotFoundException extends Exception {
    public ProductNotFoundException(String msg) { super(msg); }
}
class InsufficientStockException extends Exception {
    public InsufficientStockException(String msg) { super(msg); }
}

// Transaction class 
class Transaction {
    private int transactionId;
    private int productId;
    private String productName;
    private int quantity;
    private String transactionType; // "BUY" or "SELL"
    private LocalDateTime date;
    private double amount;

    public Transaction(int tid, int pid, String pname, int qty, String ttype, double price, double amt) {
        this.transactionId = tid;
        this.productId = pid;
        this.productName = pname;
        this.quantity = qty;
        this.transactionType = ttype;
        this.amount = amt;
        this.date = LocalDateTime.now();
    }

    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return String.format("TxnID: %d | Product: %-15s | %4s | Qty: %4d | $%6.2f | %s",
            transactionId, productName, transactionType, quantity, amount, date.format(fmt));
    }
}

// Inventory Manager (Business logic)
class InventoryManager {
    private ArrayList<Product> products = new ArrayList<>();
    private ArrayList<Transaction> transactions = new ArrayList<>();
    private int nextProductId = 1001;
    private int nextTxnId = 5001;

    // Add sample data
    public void initializeSample() throws InvalidInputException {
        addProduct("Laptop", 10, 55000, "Electronics");
        addProduct("Mouse", 40, 500, "Accessories");
        addProduct("Chair", 8, 2000, "Furniture");
        addProduct("Monitor", 15, 12000, "Electronics");
    }

    public void addProduct(String name, int qty, double price, String cat) throws InvalidInputException {
        if(name == null || name.trim().isEmpty()) throw new InvalidInputException("Product name empty.");
        if(qty < 0) throw new InvalidInputException("Quantity cannot be negative.");
        if(price < 0) throw new InvalidInputException("Price cannot be negative.");
        if(cat == null || cat.trim().isEmpty()) throw new InvalidInputException("Category empty.");
        for (Product p : products)
            if (p.getProductName().equalsIgnoreCase(name))
                throw new InvalidInputException("Product with name already exists.");
        products.add(new Product(nextProductId++, name.trim(), qty, price, cat.trim()));
        System.out.println("✓ Product added.");
    }
    public void viewAll() {
        if(products.isEmpty()) System.out.println("Inventory Empty.");
        for(Product p : products) System.out.println(p);
    }
    public Product getProduct(int pid) throws ProductNotFoundException {
        for(Product p : products) if(p.getProductId()==pid) return p;
        throw new ProductNotFoundException("No such product with ID "+pid);
    }
    public void search(String q) {
        boolean found = false;
        for(Product p : products)
            if(p.getProductName().toLowerCase().contains(q.toLowerCase())) { System.out.println(p); found = true; }
        if(!found) System.out.println("No match for '"+q+"'.");
    }
    public void purchase(int pid, int qty) throws Exception {
        Product p = getProduct(pid);
        if(qty <= 0) throw new InvalidInputException("Quantity must be > 0.");
        if(p.getQuantity() < qty) throw new InsufficientStockException("Only " + p.getQuantity() + " available.");
        p.setQuantity(p.getQuantity()-qty);
        transactions.add(new Transaction(nextTxnId++, pid, p.getProductName(), qty,"SELL",p.getPrice(),p.getPrice()*qty));
        System.out.println("✓ Sold " + qty + " unit(s) of " + p.getProductName());
    }
    public void restock(int pid, int qty) throws Exception {
        Product p = getProduct(pid);
        if(qty <= 0) throw new InvalidInputException("Qty must be > 0.");
        p.setQuantity(p.getQuantity()+qty);
        transactions.add(new Transaction(nextTxnId++, pid, p.getProductName(), qty,"BUY",p.getPrice(),p.getPrice()*qty));
        System.out.println("✓ Received " + qty + " unit(s) of " + p.getProductName());
    }
    public void updateQty(int pid, int qty) throws Exception {
        Product p = getProduct(pid);
        if(qty < 0) throw new InvalidInputException("Qty cannot be < 0.");
        p.setQuantity(qty);
        System.out.println("✓ Quantity updated for " + p.getProductName());
    }
    public void updatePrice(int pid, double price) throws Exception {
        Product p = getProduct(pid);
        if(price < 0) throw new InvalidInputException("Price < 0 not allowed.");
        p.setPrice(price);
        System.out.println("✓ Price updated for " + p.getProductName());
    }
    public void lowStock(int threshold) {
        for(Product p : products) if(p.getQuantity() <= threshold) System.out.println("⚠ " + p);
    }
    public void removeProduct(int pid) throws Exception {
        Product p = getProduct(pid);
        products.remove(p);
        System.out.println("✓ Product removed.");
    }
    public void viewTransactions() {
        if(transactions.isEmpty()) System.out.println("No transactions yet.");
        for(Transaction t : transactions) System.out.println(t);
    }
    public void viewStats() {
        int total = 0, items = products.size();
        double value = 0;
        for(Product p : products) { total += p.getQuantity(); value += p.getPrice()*p.getQuantity(); }
        System.out.println("Total types: "+items+", Total stock: "+total+", Inventory value: \u20B9"+String.format("%.2f",value));
        System.out.println("Transactions: " + transactions.size());
    }
}

public class Inventory {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        InventoryManager im = new InventoryManager();
        try { im.initializeSample(); } catch(Exception ignored){}

        String menu = "\n--- INVENTORY CLI SYSTEM ---" +
                "\n1. Add Product" +
                "\n2. View All Products" +
                "\n3. Search Product" +
                "\n4. Purchase/Sell Product" +
                "\n5. Receive Stock" +
                "\n6. Update Product Quantity" +
                "\n7. Update Product Price" +
                "\n8. Check Low Stock" +
                "\n9. Remove Product" +
                "\n10. View Total Inventory Value/Stats" +
                "\n11. View Transactions" +
                "\n0. Exit" +
                "\nEnter choice: ";

        while (true) {
            try {
                System.out.print(menu);
                int ch = Integer.parseInt(sc.nextLine().trim());
                if (ch == 0) break;
                switch (ch) {
                    case 1:
                        System.out.print("Name: "); String n=sc.nextLine();
                        System.out.print("Qty: "); int q=Integer.parseInt(sc.nextLine());
                        System.out.print("Price: "); double pr=Double.parseDouble(sc.nextLine());
                        System.out.print("Category: "); String cat=sc.nextLine();
                        im.addProduct(n, q, pr, cat); break;
                    case 2: im.viewAll(); break;
                    case 3: System.out.print("Search name: "); im.search(sc.nextLine()); break;
                    case 4: System.out.print("Product ID: "); int idp=Integer.parseInt(sc.nextLine());
                            System.out.print("Qty to sell: "); int qsp=Integer.parseInt(sc.nextLine());
                            im.purchase(idp, qsp); break;
                    case 5: System.out.print("Product ID: "); int idr=Integer.parseInt(sc.nextLine());
                            System.out.print("Qty received: "); int qsr=Integer.parseInt(sc.nextLine());
                            im.restock(idr, qsr); break;
                    case 6: System.out.print("Product ID: "); int idu=Integer.parseInt(sc.nextLine());
                            System.out.print("New qty: "); int nqu=Integer.parseInt(sc.nextLine());
                            im.updateQty(idu, nqu); break;
                    case 7: System.out.print("Product ID: "); int idpr=Integer.parseInt(sc.nextLine());
                            System.out.print("New price: "); double np=Double.parseDouble(sc.nextLine());
                            im.updatePrice(idpr, np); break;
                    case 8: System.out.print("Low stock threshold: "); int t=Integer.parseInt(sc.nextLine());
                            im.lowStock(t); break;
                    case 9: System.out.print("Product ID to remove: "); int idrm=Integer.parseInt(sc.nextLine());
                            im.removeProduct(idrm); break;
                    case 10: im.viewStats(); break;
                    case 11: im.viewTransactions(); break;
                    default: System.out.println("Invalid choice!");
                }
            } catch(NumberFormatException e) {
                System.out.println("❌ Please enter valid numbers.");
            } catch(Exception e) {
                System.out.println("❌ Error: "+e.getMessage());
            }
        }
        System.out.println("--- Goodbye! ---");
    }
}
