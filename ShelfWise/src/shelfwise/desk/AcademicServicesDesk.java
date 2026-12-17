
package shelfwise.desk;

import shelfwise.exception.InsufficientBudgetException;
import shelfwise.exception.InsufficientCopiesException;
import shelfwise.model.LibraryRequest;
import shelfwise.model.CourseReadingPackRequest;
import shelfwise.model.RequestType;
import shelfwise.service.InventoryManager;

public class AcademicServicesDesk implements IDesk {

    @Override
    public boolean canHandle(LibraryRequest request) {
        return request.getType() == RequestType.READING_PACK;
    }

    @Override
    public void handle(LibraryRequest request, InventoryManager inventory)
            throws InsufficientCopiesException, InsufficientBudgetException {

        if (request instanceof CourseReadingPackRequest readingPackRequest) {

            if (!inventory.hasCopies(readingPackRequest.getRequiredCopies())) {
                throw new InsufficientCopiesException(
                        "Not enough copies for the complete reading pack."
                );
            }

            inventory.removeCopies(readingPackRequest.getRequiredCopies());
            inventory.addIncome(readingPackRequest.getFee());
        }
    }

    @Override
    public String getDeskName() {
        return "Academic Services Desk";
    }
}
