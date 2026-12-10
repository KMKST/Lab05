package pl.edu.tp4.inventory.view;

import pl.edu.tp4.inventory.dao.ItemDao;
import pl.edu.tp4.inventory.model.Item;
import pl.edu.tp4.inventory.model.ItemTableModel;
import pl.edu.tp4.inventory.validation.ItemFormValidator;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.sql.SQLException;

public class MainFrame extends JFrame {

    private final JPanel rootPanel = new JPanel(new BorderLayout(10, 10));
    private final JTable tableItems = new JTable();
    private final JTextField txtName = new JTextField(18);
    private final JTextField txtPrice = new JTextField(18);
    private final JTextField txtQuantity = new JTextField(18);

    private final JButton btnSave = new JButton("Zapisz");
    private final JButton btnDelete = new JButton("Usuń");
    private final JButton btnClear = new JButton("Wyczyść / Nowy");

    private final ItemTableModel tableModel = new ItemTableModel();
    private final ItemDao itemDao;
    private Integer selectedItemId = null;

    public MainFrame(ItemDao itemDao) {
        super("Magazyn produktów — Lab05");
        this.itemDao = itemDao;

        buildUI();
        initTableAndErgonomics();
        refreshTableFromDatabase();

        SwingUtilities.invokeLater(txtName::requestFocusInWindow);
    }

    private void buildUI() {
        rootPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setContentPane(rootPanel);

        JScrollPane scrollPane = new JScrollPane(tableItems);
        scrollPane.setPreferredSize(new Dimension(450, 300));
        rootPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Dane produktu"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addRow(formPanel, gbc, 0, "Nazwa:", txtName);
        addRow(formPanel, gbc, 1, "Cena [zł]:", txtPrice);
        addRow(formPanel, gbc, 2, "Ilość:", txtQuantity);

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        buttonsPanel.add(btnClear);
        buttonsPanel.add(btnDelete);
        buttonsPanel.add(btnSave);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        formPanel.add(buttonsPanel, gbc);

        rootPanel.add(formPanel, BorderLayout.EAST);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, JTextField field) {
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(field, gbc);
    }

    private void initTableAndErgonomics() {
        tableItems.setModel(tableModel);
        tableItems.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableItems.setAutoCreateRowSorter(true);

        // Enter uruchamia Zapisz
        getRootPane().setDefaultButton(btnSave);

        // Escape czyści formularz i odznacza wiersz
        rootPanel.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "clearForm");
        rootPanel.getActionMap().put("clearForm", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearForm();
            }
        });

        // Kliknięcie wiersza w JTable wypełnia formularz (z przeliczeniem indeksu po sortowaniu)
        tableItems.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            int viewRow = tableItems.getSelectedRow();
            if (viewRow < 0) {
                btnDelete.setEnabled(false);
                return;
            }
            int modelRow = tableItems.convertRowIndexToModel(viewRow);
            Item selected = tableModel.getItemAt(modelRow);
            if (selected != null) {
                selectedItemId = selected.getId();
                txtName.setText(selected.getName());
                txtPrice.setText(String.valueOf(selected.getPrice()));
                txtQuantity.setText(String.valueOf(selected.getQuantity()));
                btnDelete.setEnabled(true);
                txtName.requestFocusInWindow();
            }
        });

        btnSave.addActionListener(e -> onSaveClicked());
        btnDelete.addActionListener(e -> onDeleteClicked());
        btnClear.addActionListener(e -> clearForm());

        btnDelete.setEnabled(false);
    }

    private void onSaveClicked() {
        ItemFormValidator.ValidationResult validation = ItemFormValidator.validateAndBuild(
                selectedItemId,
                txtName.getText(),
                txtPrice.getText(),
                txtQuantity.getText()
        );

        if (!validation.isValid()) {
            String message = "Popraw poniższe błędy formularza:\n• " + String.join("\n• ", validation.getErrors());
            JOptionPane.showMessageDialog(rootPanel, message, "Błąd walidacji", JOptionPane.WARNING_MESSAGE);
            txtName.requestFocusInWindow();
            return;
        }

        try {
            itemDao.save(validation.getValidItem());
            refreshTableFromDatabase();
            JOptionPane.showMessageDialog(
                    rootPanel,
                    "Dane zostały poprawnie zapisane.",
                    "Sukces",
                    JOptionPane.INFORMATION_MESSAGE
            );
            clearForm();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    rootPanel,
                    "Nie udało się zapisać danych w bazie:\n" + ex.getMessage(),
                    "Błąd bazy danych",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void onDeleteClicked() {
        if (selectedItemId == null) {
            JOptionPane.showMessageDialog(
                    rootPanel,
                    "Najpierw wybierz rekord z tabeli.",
                    "Brak zaznaczenia",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                rootPanel,
                "Czy na pewno chcesz usunąć wybrany rekord?",
                "Potwierdzenie usunięcia",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (choice == JOptionPane.YES_OPTION) {
            try {
                itemDao.deleteById(selectedItemId);
                refreshTableFromDatabase();
                JOptionPane.showMessageDialog(
                        rootPanel,
                        "Rekord został usunięty.",
                        "Usunięto",
                        JOptionPane.INFORMATION_MESSAGE
                );
                clearForm();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(
                        rootPanel,
                        "Błąd podczas usuwania rekordu:\n" + ex.getMessage(),
                        "Błąd",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    private void refreshTableFromDatabase() {
        try {
            tableModel.setItems(itemDao.findAll());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    rootPanel,
                    "Nie udało się wczytać danych z bazy:\n" + ex.getMessage(),
                    "Błąd bazy danych",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void clearForm() {
        selectedItemId = null;
        txtName.setText("");
        txtPrice.setText("");
        txtQuantity.setText("");
        tableItems.clearSelection();
        btnDelete.setEnabled(false);
        txtName.requestFocusInWindow();
    }
}
