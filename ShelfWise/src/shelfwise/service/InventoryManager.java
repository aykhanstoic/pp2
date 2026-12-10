package shelfwise.service;

import shelfwise.exception.InsufficientBudgetException;
import shelfwise.model.Book;

import java.math.BigDecimal;
import java.util.Map;

public class InventoryManager {

    private final Map<Book, Integer> copies;
    private BigDecimal budget;

    public InventoryManager(Map<Book, Integer> initialCopies, BigDecimal initialBudget) {
        this.copies = initialCopies;
        this.budget = initialBudget;
    }

    public boolean hasCopies(Map<Book, Integer> needed) {
        return false;
    }

    public void removeCopies(Map<Book, Integer> needed) {
    }

    public void addCopies(Book book, int quantity) {
    }

    public void orderCopies(Book book, int quantity) throws InsufficientBudgetException {
    }

    public void addIncome(BigDecimal amount) {
    }

    public BigDecimal getBudget() {
        return null;
    }

    public Map<Book, Integer> getInventorySnapshot() {
        return null;
    }

    public int getCopiesOf(Book book) {
        return 0;
    }

    public void setCopies(Book book, int quantity) {
    }

    public void setBudget(BigDecimal budget) {
    }
}
