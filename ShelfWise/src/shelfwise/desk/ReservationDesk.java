
package shelfwise.desk;

import shelfwise.exception.InsufficientBudgetException;
import shelfwise.exception.InsufficientCopiesException;
import shelfwise.model.LibraryRequest;
import shelfwise.model.ReservationRequest;
import shelfwise.model.RequestType;
import shelfwise.service.InventoryManager;

public class ReservationDesk implements IDesk {

    @Override
    public boolean canHandle(LibraryRequest request) {
        return request.getType() == RequestType.RESERVATION;
    }

    @Override
    public void handle(LibraryRequest request, InventoryManager inventory)
            throws InsufficientCopiesException, InsufficientBudgetException {

        if (request instanceof ReservationRequest reservationRequest) {

            if (!inventory.hasCopies(reservationRequest.getRequiredCopies())) {
                throw new InsufficientCopiesException("Book is not available for reservation.");
            }

            inventory.removeCopies(reservationRequest.getRequiredCopies());
            inventory.addIncome(reservationRequest.getFee());
        }
    }

    @Override
    public String getDeskName() {
        return "Reservation Desk";
    }
}
