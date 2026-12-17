
package shelfwise.service;

import shelfwise.exception.InsufficientBudgetException;
import shelfwise.model.Book;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class InventoryManager {

    private final Map<Book, Integer> copies;
    private BigDecimal budget;

    public InventoryManager(Map<Book, Integer> initialCopies, BigDecimal initialBudget) {
        this.copies = new HashMap<>(initialCopies);
        this.budget = initialBudget;
    }

    public boolean hasCopies(Map<Book, Integer> needed) {
        for (Map.Entry<Book, Integer> entry : needed.entrySet()) {
            int available = copies.getOrDefault(entry.getKey(), 0);

            if (available < entry.getValue()) {
                return false;
            }
        }

        return true;
    }

    public void removeCopies(Map<Book, Integer> needed) {
        if (!hasCopies(needed)) {
            throw new IllegalStateException("Not enough copies available.");
        }

        for (Map.Entry<Book, Integer> entry : needed.entrySet()) {
            Book book = entry.getKey();
            int quantity = entry.getValue();

            copies.put(book, copies.get(book) - quantity);
        }
    }

    public void addCopies(Book book, int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative.");
        }

        copies.put(book, copies.getOrDefault(book, 0) + quantity);
    }

    public void orderCopies(Book book, int quantity) throws InsufficientBudgetException {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive.");
        }

        BigDecimal cost = book.price().multiply(BigDecimal.valueOf(quantity));

        if (budget.compareTo(cost) < 0) {
            throw new InsufficientBudgetException("Insufficient budget to order copies.");
        }

        budget = budget.subtract(cost);
        addCopies(book, quantity);
    }

    public void addIncome(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Income cannot be negative.");
        }

        budget = budget.add(amount);
    }

    public BigDecimal getBudget() {
        return budget;
    }

    public Map<Book, Integer> getInventorySnapshot() {
        return Collections.unmodifiableMap(new HashMap<>(copies));
    }

    public int getCopiesOf(Book book) {
        return copies.getOrDefault(book, 0);
    }

    public void setCopies(Book book, int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative.");
        }

        copies.put(book, quantity);
    }

    public void setBudget(BigDecimal budget) {
        if (budget.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Budget cannot be negative.");
        }

        this.budget = budget;
    }
}
