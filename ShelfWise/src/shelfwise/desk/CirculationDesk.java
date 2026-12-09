package shelfwise.desk;

import shelfwise.exception.InsufficientBudgetException;
import shelfwise.exception.InsufficientCopiesException;
import shelfwise.model.LibraryRequest;
import shelfwise.service.InventoryManager;

public class CirculationDesk implements IDesk {

    @Override
    public boolean canHandle(LibraryRequest request) {
        throw new UnsupportedOperationException("TODO: implement");
    }

    @Override
    public void handle(LibraryRequest request, InventoryManager inventory)
            throws InsufficientCopiesException, InsufficientBudgetException {
        throw new UnsupportedOperationException("TODO: implement");
    }

    @Override
    public String getDeskName() {
        return "Circulation Desk";
    }
}
