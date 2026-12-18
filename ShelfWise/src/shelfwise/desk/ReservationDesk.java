package shelfwise.desk;

import shelfwise.exception.InsufficientBudgetException;
import shelfwise.exception.InsufficientCopiesException;
import shelfwise.model.Book;
import shelfwise.model.LibraryRequest;
import shelfwise.model.RequestType;
import shelfwise.service.InventoryManager;

import java.util.Map;

public class ReservationDesk implements IDesk {

    @Override
    public boolean canHandle(LibraryRequest request) {
        return request.getType() == RequestType.RESERVATION;
    }

    @Override
    public void handle(LibraryRequest request, InventoryManager inventory)
            throws InsufficientCopiesException, InsufficientBudgetException {

        if (!inventory.hasCopies(request.getRequiredCopies())) {
            throw new InsufficientCopiesException("Book is not available for reservation.");
        }

        inventory.removeCopies(request.getRequiredCopies());
        for (Map.Entry<Book, Integer> entry : request.getReturnedCopies().entrySet()) {
            inventory.addCopies(entry.getKey(), entry.getValue());
        }
        inventory.addIncome(request.getFee());
    }

    @Override
    public String getDeskName() {
        return "Reservation Desk";
    }
}
