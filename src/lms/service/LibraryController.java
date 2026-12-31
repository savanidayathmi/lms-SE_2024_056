
package lms.service;

import lms.model.LibraryItem;
import lms.model.Book;
import lms.model.DVD;
import lms.model.Magazine;
import lms.model.Member;

import lms.exception.ItemNotAvailableException;

import java.util.List;
import java.util.Map;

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
                            "Issue number must be a whole number"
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


    public List<LibraryItem> search(String text) {

        if (text == null || text.isBlank()) {
            return library.getItems();
        }

        return library.search(text.trim());
    }

    public String loanReport() {

        Map<String, Long> loans =
                library.loansPerMember();

        StringBuilder report = new StringBuilder();

        report.append("Items currently on loan:\n\n");

        if (loans.isEmpty()) {
            report.append("No items are currently on loan.\n");
        } else {

            loans.forEach((name, count) ->
                    report.append(name)
                            .append(": ")
                            .append(count)
                            .append("\n")
            );
        }

        report.append("\nAvailable: ")
                .append(library.availableItems().size());

        return report.toString();
    }

    public String borrowedBooksReport() {

        List<String> titles =
                library.borrowedBookTitles();

        if (titles.isEmpty()) {
            return "No borrowed books.";
        }

        return "Borrowed book titles:\n\n"
                + String.join("\n", titles);
    }
}
