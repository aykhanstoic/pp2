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
        throw new UnsupportedOperationException("TODO: implement");
    }

    public void removeCopies(Map<Book, Integer> needed) {
        throw new UnsupportedOperationException("TODO: implement");
    }

    public void addCopies(Book book, int quantity) {
        throw new UnsupportedOperationException("TODO: implement");
    }

    public void orderCopies(Book book, int quantity) throws InsufficientBudgetException {
        throw new UnsupportedOperationException("TODO: implement");
    }

    public void addIncome(BigDecimal amount) {
        throw new UnsupportedOperationException("TODO: implement");
    }

    public BigDecimal getBudget() {
        throw new UnsupportedOperationException("TODO: implement");
    }

    public Map<Book, Integer> getInventorySnapshot() {
        throw new UnsupportedOperationException("TODO: implement");
    }

    public int getCopiesOf(Book book) {
        throw new UnsupportedOperationException("TODO: implement");
    }

    public void setCopies(Book book, int quantity) {
        throw new UnsupportedOperationException("TODO: implement");
    }

    public void setBudget(BigDecimal budget) {
        throw new UnsupportedOperationException("TODO: implement");
    }
}
