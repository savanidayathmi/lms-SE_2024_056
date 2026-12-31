
package lms.service;

import lms.model.LibraryItem;
import lms.model.Member;
import lms.model.Loanable;
import lms.model.Book;
import lms.model.DVD;
import lms.model.Magazine;
import lms.model.Reservable;

import lms.exception.ItemNotAvailableException;
import lms.exception.MemberNotFoundException;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.Locale;

public class Library {

    private final Repository<LibraryItem> items =
            new Repository<>(LibraryItem::getId);

    private final Repository<Member> members =
            new Repository<>(Member::getMemberId);

    public void addItem(LibraryItem item) {
        items.add(item);
    }

    public void addItem(Book book) {
        addItem((LibraryItem) book);
    }

    public void addItem(DVD dvd) {
        addItem((LibraryItem) dvd);
    }

    public void addItem(Magazine magazine) {
        addItem((LibraryItem) magazine);
    }

    public List<LibraryItem> getItems() {
        return items.findAll();
    }

    public List<Member> getMembers() {
        return members.findAll();
    }

    public boolean hasItem(String id) {
        return items.exists(id);
    }

    public void addMember(Member member) {
        members.add(member);
    }

    public void listItems() {
        System.out.println("--- Items in the library ---");

        items.findAll().forEach(System.out::println);
    }

    public void listMembers() {
        System.out.println("--- Registered members ---");
        members.findAll().forEach(System.out::println);
    }

    public void printAllLateFees(int daysLate) {
        System.out.println("--- Late fees if " + daysLate + " day(s) late ---");

        items.findAll().forEach(item -> System.out.println(item.getTitle() + ": " + item.calculateLateFee(daysLate)));
    }

    public void lend(Loanable thing, Member member) throws ItemNotAvailableException {
        thing.loan(member);
    }

    public Member findMember(String memberId) {

        return members.findById(memberId)
                .orElseThrow( () -> new MemberNotFoundException(memberId));
    }

    public LibraryItem findItem(String itemId) throws ItemNotAvailableException {

        return items.findById(itemId).orElseThrow(() -> new ItemNotAvailableException("No item with id '" + itemId + "'"));
    }

    public void borrowItem(String itemId, String memberId) throws ItemNotAvailableException {
        LibraryItem item = findItem(itemId);
        Member member = findMember(memberId);
        lend(item, member);
    }

    public void returnItem(String itemId) throws ItemNotAvailableException {
        LibraryItem item = findItem(itemId);
        item.returnItem();
    }

    public void reserveIfPossible(LibraryItem item, Member member) {

        if (item instanceof Reservable r) {
            r.reserve(member);
        } else {
            System.out.println(
                    item.getTitle() + " cannot be reserved."
            );
        }
    }

    public void printMembersByActivity() {

        members.findAll().stream().sorted().forEach(member -> System.out.println(
                                member.getName() + " (" + member.getBorrowedCount() + " borrowed)") );
    }


    public List<LibraryItem> search(String text) {

        String keyword = text.toLowerCase(Locale.ROOT);

        return items.search(item -> {

            boolean titleMatch = item.getTitle().toLowerCase(Locale.ROOT).contains(keyword);

            boolean idMatch = item.getId().toLowerCase(Locale.ROOT).contains(keyword);

            boolean authorMatch = item instanceof Book book && book.getAuthor().toLowerCase(Locale.ROOT).contains(keyword);

            return titleMatch || idMatch || authorMatch;
        });
    }


    public Map<String, Long> loansPerMember() {

        return items.findAll().stream()
                .filter(LibraryItem::isBorrowed)
                .collect(Collectors.groupingBy(
                        item -> item.getBorrower().getName(),
                        TreeMap::new,
                        Collectors.counting()
                ));
    }


    public List<LibraryItem> availableItems() {

        return items.findAll().stream()
                .filter(item -> !item.isBorrowed())

                .sorted((a, b) -> a.getTitle().compareToIgnoreCase(b.getTitle() ) ).toList();
    }


    public List<String> borrowedBookTitles() {

        return items.findAll().stream()
                .filter(item -> item instanceof Book)
                .filter(LibraryItem::isBorrowed)
                .map(LibraryItem::getTitle)
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();
    }
}
