package shelfwise.desk;

import shelfwise.exception.InsufficientBudgetException;
import shelfwise.exception.InsufficientCopiesException;
import shelfwise.model.Book;
import shelfwise.model.LibraryRequest;
import shelfwise.model.RequestType;
import shelfwise.service.InventoryManager;

import java.util.Map;

public class AcademicServicesDesk implements IDesk {

    @Override
    public boolean canHandle(LibraryRequest request) {
        return request.getType() == RequestType.READING_PACK;
    }

    @Override
    public void handle(LibraryRequest request, InventoryManager inventory)
            throws InsufficientCopiesException, InsufficientBudgetException {

        if (!inventory.hasCopies(request.getRequiredCopies())) {
            throw new InsufficientCopiesException("Not enough copies for the complete reading pack.");
        }

        inventory.removeCopies(request.getRequiredCopies());
        for (Map.Entry<Book, Integer> entry : request.getReturnedCopies().entrySet()) {
            inventory.addCopies(entry.getKey(), entry.getValue());
        }
        inventory.addIncome(request.getFee());
    }

    @Override
    public String getDeskName() {
        return "Academic Services Desk";
    }
}
