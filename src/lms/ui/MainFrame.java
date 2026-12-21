
package lms.ui;

import lms.service.Library;
import lms.model.LibraryItem;
import lms.model.Book;
import lms.model.DVD;
import lms.model.Magazine;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class MainFrame extends JFrame {

    private Library library;
    private DefaultTableModel model;
    private JTable table;

    public MainFrame(Library library) {

        this.library = library;

        // Main Window
        setTitle("Library Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(820, 460);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());


        // NORTH - Heading
        JLabel heading = new JLabel(
                "Library Management System",
                SwingConstants.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 20));
        add(heading, BorderLayout.NORTH);

        // CENTER - Table
        String[] columns = {
                "ID", "Title", "Type", "Detail", "Status"
        };

        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // WEST - Form
        JPanel form = new JPanel(
                new GridLayout(0, 2, 6, 8)
        );

        form.setBorder(
                BorderFactory.createTitledBorder("New Item")
        );

        JComboBox<String> typeBox = new JComboBox<>(
                new String[]{"Book", "DVD", "Magazine"}
        );

        JTextField idField = new JTextField();
        JTextField titleField = new JTextField();
        JTextField detailField = new JTextField();
        JButton addButton = new JButton("Add Item");

        form.add(new JLabel("Type:"));
        form.add(typeBox);

        form.add(new JLabel("ID:"));
        form.add(idField);

        form.add(new JLabel("Title:"));
        form.add(titleField);

        form.add(new JLabel("Detail:"));
        form.add(detailField);

        form.add(new JLabel(""));
        form.add(addButton);


        JPanel westPanel = new JPanel(new BorderLayout());
        westPanel.add(form, BorderLayout.NORTH);
        add(westPanel, BorderLayout.WEST);

        // SOUTH - Status and Buttons
        JPanel southPanel = new JPanel(new BorderLayout());
        JLabel status = new JLabel("Ready");
        southPanel.add(status, BorderLayout.WEST);

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        JButton borrowButton = new JButton("Borrow");
        JButton returnButton = new JButton("Return");
        buttonPanel.add(borrowButton);
        buttonPanel.add(returnButton);
        southPanel.add(buttonPanel, BorderLayout.EAST);
        add(southPanel, BorderLayout.SOUTH);

        refreshTable();
    }

    private void refreshTable() {
        model.setRowCount(0);
        for (LibraryItem item : library.getItems()) {
            String detail = "";
            String type = "";

            if (item instanceof Book) {
                Book book = (Book) item;
                type = "Book";
                detail = book.getAuthor();

            } else if (item instanceof DVD) {

                DVD dvd = (DVD) item;
                type = "DVD";
                detail = dvd.getDurationMinutes() + " min";

            } else if (item instanceof Magazine) {

                Magazine magazine = (Magazine) item;
                type = "Magazine";
                detail = "Issue " + magazine.getIssueNumber();
            }


            String status;

            if (item.isBorrowed()) {
                status = "On loan";

            } else {
                status = "Available";
            }

            model.addRow(new Object[]{
                    item.getId(),
                    item.getTitle(),
                    type,
                    detail,
                    status
            });
        }
    }
}
