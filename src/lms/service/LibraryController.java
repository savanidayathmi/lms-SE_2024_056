package lms.service;

import lms.model.LibraryItem;
import lms.model.Book;
import lms.model.DVD;
import lms.model.Magazine;
import lms.model.Member;

import lms.exception.ItemNotAvailableException;

import java.util.List;

public class LibraryController {

    private final Library library;

    public LibraryController(Library library) {
        this.library = library;
    }

    public void addItem(
            String type,
            String id,
            String title,
            String detail) {

        if (library.hasItem(id)) {
            throw new IllegalArgumentException(
                    "Item ID already exists"
            );
        }

        switch (type) {

            case "Book":
                library.addItem(
                        new Book(id, title, detail)
                );
                break;

            case "DVD":

                try {
                    int duration = Integer.parseInt(detail);

                    library.addItem(
                            new DVD(id, title, duration)
                    );

                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException(
                            "Duration must be a whole number"
                    );
                }

                break;

            case "Magazine":

                try {
                    int issue = Integer.parseInt(detail);

                    library.addItem(
                            new Magazine(id, title, issue)
                    );

                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException(
                            "Duration must be a whole number"
                    );
                }

                break;

            default:
                throw new IllegalArgumentException(
                        "Invalid item type"
                );
        }
    }

    public void borrow(String itemId, String memberId)
            throws ItemNotAvailableException {

        library.borrowItem(itemId, memberId);
    }

    public void giveBack(String itemId)
            throws ItemNotAvailableException {

        library.returnItem(itemId);
    }

    public List<LibraryItem> getItems() {
        return library.getItems();
    }

    public List<Member> getMembers() {
        return library.getMembers();
    }

    public String getItemType(LibraryItem item) {

        if (item instanceof Book) {
            return "Book";
        }
        if (item instanceof DVD) {
            return "DVD";
        }
        if (item instanceof Magazine) {
            return "Magazine";
        }

        return "Unknown";
    }

    public String getItemDetail(LibraryItem item) {

        if (item instanceof Book) {
            return ((Book) item).getAuthor();
        }

        if (item instanceof DVD) {
            return ((DVD) item).getDurationMinutes() + " min";
        }

        if (item instanceof Magazine) {
            return "Issue "
                    + ((Magazine) item).getIssueNumber();
        }

        return "";
    }

    public String getItemStatus(LibraryItem item) {

        if (item.isBorrowed()) {
            return "On loan: "
                    + item.getBorrower().getName();
        }

        return "Available";
    }
}