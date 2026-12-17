
package shelfwise.desk;

import shelfwise.exception.InsufficientBudgetException;
import shelfwise.exception.InsufficientCopiesException;
import shelfwise.model.LibraryRequest;
import shelfwise.model.BorrowRequest;
import shelfwise.model.ReturnRequest;
import shelfwise.model.RequestType;
import shelfwise.service.InventoryManager;

public class CirculationDesk implements IDesk {

    @Override
    public boolean canHandle(LibraryRequest request) {
        return request.getType() == RequestType.BORROW
                || request.getType() == RequestType.RETURN;
    }

    @Override
    public void handle(LibraryRequest request, InventoryManager inventory)
            throws InsufficientCopiesException, InsufficientBudgetException {

        if (request instanceof BorrowRequest borrowRequest) {

            if (!inventory.hasCopies(borrowRequest.getRequiredCopies())) {
                throw new InsufficientCopiesException("Book is not available.");
            }

            inventory.removeCopies(borrowRequest.getRequiredCopies());
            inventory.addIncome(borrowRequest.getFee());

        } else if (request instanceof ReturnRequest returnRequest) {

            inventory.addCopies(returnRequest.getBook(), 1);
            inventory.addIncome(returnRequest.getFee());
        }
    }

    @Override
    public String getDeskName() {
        return "Circulation Desk";
    }
}
