package lms.ui;

import lms.service.LibraryController;
import lms.model.LibraryItem;
import lms.model.Member;

import lms.exception.ItemNotAvailableException;
import lms.exception.MemberNotFoundException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class MainFrame extends JFrame {

    private LibraryController controller;

    private DefaultTableModel model;
    private JTable table;

    private JComboBox<String> typeBox;
    private JComboBox<String> memberBox;

    private JTextField idField;
    private JTextField titleField;
    private JTextField detailField;

    private JLabel statusLabel;

    public MainFrame(LibraryController controller) {

        this.controller = controller;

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

        // WEST - New Item Form

        JPanel form = new JPanel(
                new GridLayout(0, 2, 6, 8)
        );

        form.setBorder(
                BorderFactory.createTitledBorder("New Item")
        );

        typeBox = new JComboBox<>(
                new String[]{"Book", "DVD", "Magazine"}
        );

        idField = new JTextField();
        titleField = new JTextField();
        detailField = new JTextField();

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

        JPanel westPanel = new JPanel(
                new BorderLayout()
        );

        westPanel.add(form, BorderLayout.NORTH);

        add(westPanel, BorderLayout.WEST);

        // SOUTH - Status and Buttons

        JPanel southPanel = new JPanel(
                new BorderLayout()
        );

        statusLabel = new JLabel("Ready");

        southPanel.add(
                statusLabel,
                BorderLayout.WEST
        );

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        // Member Picker

        memberBox = new JComboBox<>();

        refreshMembers();

        buttonPanel.add(new JLabel("Member:"));
        buttonPanel.add(memberBox);

        // Borrow and Return buttons

        JButton borrowButton = new JButton("Borrow");
        JButton returnButton = new JButton("Return");

        buttonPanel.add(borrowButton);
        buttonPanel.add(returnButton);

        southPanel.add(
                buttonPanel,
                BorderLayout.EAST
        );

        add(southPanel, BorderLayout.SOUTH);

        // EVENT LISTENERS

        addButton.addActionListener(e -> onAdd());

        borrowButton.addActionListener(e -> onBorrow());

        returnButton.addActionListener(e -> onReturn());

        refreshTable();
    }

    // TASK 4 - ADD ITEM

    private void onAdd() {

        try {

            String type = (String) typeBox.getSelectedItem();

            String id = idField.getText().trim();

            String title = titleField.getText().trim();

            String detail = detailField.getText().trim();

            controller.addItem(
                    type,
                    id,
                    title,
                    detail
            );

            // Clear fields

            idField.setText("");
            titleField.setText("");
            detailField.setText("");

            // Refresh table

            refreshTable();

            statusLabel.setText(
                    "Added item: " + id
            );

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Invalid Input",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    // TASK 4 - BORROW ITEM

    private void onBorrow() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select an item first.",
                    "No Item Selected",
                    JOptionPane.INFORMATION_MESSAGE
            );

            return;
        }

        try {

            String itemId = model.getValueAt(
                    selectedRow, 0
            ).toString();

            String selectedMember =
                    (String) memberBox.getSelectedItem();

            if (selectedMember == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Please select a member.",
                        "No Member Selected",
                        JOptionPane.INFORMATION_MESSAGE
                );

                return;
            }

            String memberId = selectedMember.split(" - ", 2)[0];

            controller.borrow(
                    itemId,
                    memberId
            );

            refreshTable();

            statusLabel.setText(
                    itemId + " borrowed by " + memberId
            );

        } catch (ItemNotAvailableException |
                 MemberNotFoundException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Borrow Error",
                    JOptionPane.WARNING_MESSAGE
            );

            refreshTable();
        }
    }

    // TASK 4 - RETURN ITEM

    private void onReturn() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select an item first.",
                    "No Item Selected",
                    JOptionPane.INFORMATION_MESSAGE
            );

            return;
        }

        try {

            String itemId = model.getValueAt(
                    selectedRow, 0
            ).toString();

            controller.giveBack(itemId);

            refreshTable();

            statusLabel.setText(
                    itemId + " returned successfully."
            );

        } catch (ItemNotAvailableException |
                 MemberNotFoundException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Return Error",
                    JOptionPane.WARNING_MESSAGE
            );

            refreshTable();
        }
    }

    // REFRESH TABLE

    private void refreshTable() {

        model.setRowCount(0);

        for (LibraryItem item : controller.getItems()) {

            String type = controller.getItemType(item);

            String detail = controller.getItemDetail(item);

            String status = controller.getItemStatus(item);

            model.addRow(new Object[]{
                    item.getId(),
                    item.getTitle(),
                    type,
                    detail,
                    status
            });
        }
    }

    // REFRESH MEMBER PICKER

    private void refreshMembers() {

        memberBox.removeAllItems();

        for (Member member : controller.getMembers()) {

            memberBox.addItem(
                    member.getMemberId()
                            + " - "
                            + member.getName()
            );
        }
    }
}