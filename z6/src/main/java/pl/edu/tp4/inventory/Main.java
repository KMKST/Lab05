package pl.edu.tp4.inventory;

import pl.edu.tp4.inventory.dao.ItemDao;
import pl.edu.tp4.inventory.view.MainFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                ItemDao itemDao = new ItemDao();
                itemDao.initDatabase();
                new MainFrame(itemDao).setVisible(true);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                        null,
                        "Błąd uruchomienia aplikacji:\n" + ex.getMessage(),
                        "Błąd",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
}
