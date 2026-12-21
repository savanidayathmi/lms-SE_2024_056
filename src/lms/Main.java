
package lms;

import lms.model.Book;
import lms.model.DVD;
import lms.model.Student;
import lms.model.Staff;
import lms.model.Magazine;
import lms.model.Member;
import lms.service.Library;
import lms.exception.ItemNotAvailableException;
import lms.exception.MemberNotFoundException;

public class Main {

    private static void attempt(
            Library library,
            String itemId,
            String memberId) {

        try {
            library.borrowItem(itemId, memberId);
        }
        catch (ItemNotAvailableException e) {
            System.out.println("Cannot borrow: " +e.getMessage());
        }
        catch (MemberNotFoundException e) {
            System.out.println("Unknown member: " + e.getMemberId());
        }
        finally {
            System.out.println(
                    "(attempt finished: item " +
                            itemId + ", member " + memberId + ")"
            );
        }
    }

    public static void main(String[] args) {

        Library library = new Library();

        Book book1 = new Book(
                "B001",
                "Clean Code",
                "Robert C. Martin"
        );

        Book book2 = new Book(
                "B002",
                "Effective Java",
                "Joshua Bloch"
        );

        Book book3 = new Book(
                "B004",
                "Head First Java",
                "Kathy Sierra"
        );

        DVD dvd1 = new DVD(
                "D001",
                "Introduction to Algorithms",
                120
        );

        Magazine magazine = new Magazine(
                "M001",
                "Software Weekly",
                15
        );

        library.addItem(book1);
        library.addItem(book2);
        library.addItem(book3);
        library.addItem(dvd1);
        library.addItem(magazine);



        Student student = new Student(
                "M001",
                "Nadeesha Perera"
        );

        Staff staff = new Staff(
                "M002",
                "Mr. Kasun Silva"
        );

        library.addMember(student);
        library.addMember(staff);

        library.listItems();

        library.listMembers();

        library.printAllLateFees(3);

        System.out.println("\n--- Reservations ---");

        library.reserveIfPossible(book1, staff);
        library.reserveIfPossible(dvd1, staff);

        System.out.println("\n--- 1. Successful borrowing ---");

        attempt(library, "B001", "M001");

        System.out.println("\n--- 2. Already on loan (checked exception) ---");

        attempt(library, "B001", "M002");


        System.out.println("\n--- 3. Unknown member (unchecked exception) ---");

        attempt(library, "D001", "M999");


        System.out.println("\n--- 4. Unknown item ---");

        attempt(library, "X404", "M001");


        System.out.println("\n--- 5. Returning something not on loan ---");

        try {
            library.returnItem("D001");
        }
        catch (ItemNotAvailableException e) {
            System.out.println("Cannot return: " + e.getMessage());
        }


        System.out.println("\n--- 6. Bad data (IllegalArgumentException) ---");

        try {
            Book invalidBook = new Book(
                    "B002",
                    " ",
                    "Someone"
            );
        }
        catch (IllegalArgumentException e) {
            System.out.println("Invalid book: " + e.getMessage());
        }


        System.out.println("\n--- 7. Student borrowing limit (3) ---");

        attempt(library, "B002", "M001");
        attempt(library, "M001", "M001");
        attempt(library, "D001", "M001");


        System.out.println("\n--- 8. Return frees a slot ---");

        try {
            library.returnItem("B001");
        }
        catch (ItemNotAvailableException e) {
            System.out.println("Cannot return: " + e.getMessage());
        }

        attempt(library, "B004", "M001");


        System.out.println("\n--- Members ranked by activity ---");

        library.printMembersByActivity();
    }
}
