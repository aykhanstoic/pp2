package shelfwise.desk;

import shelfwise.exception.InsufficientBudgetException;
import shelfwise.exception.InsufficientCopiesException;
import shelfwise.model.LibraryRequest;
import shelfwise.service.InventoryManager;

public class AcademicServicesDesk implements IDesk {

    @Override
    public boolean canHandle(LibraryRequest request) {
        return false;
    }

    @Override
    public void handle(LibraryRequest request, InventoryManager inventory)
            throws InsufficientCopiesException, InsufficientBudgetException {
    }

    @Override
    public String getDeskName() {
        return "Academic Services Desk";
    }
}
