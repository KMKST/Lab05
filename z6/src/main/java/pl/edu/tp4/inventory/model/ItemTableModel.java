package pl.edu.tp4.inventory.model;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class ItemTableModel extends AbstractTableModel {
    private final String[] columns = {"ID", "Nazwa", "Cena [zł]", "Ilość"};
    private List<Item> items = new ArrayList<>();

    public void setItems(List<Item> newItems) {
        this.items = (newItems != null) ? newItems : new ArrayList<>();
        fireTableDataChanged();
    }

    public Item getItemAt(int rowIndex) {
        if (rowIndex < 0 || rowIndex >= items.size()) {
            return null;
        }
        return items.get(rowIndex);
    }

    @Override
    public int getRowCount() {
        return items.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public String getColumnName(int column) {
        return columns[column];
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        return switch (columnIndex) {
            case 0 -> Integer.class;
            case 1 -> String.class;
            case 2 -> Double.class;
            case 3 -> Integer.class;
            default -> Object.class;
        };
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Item item = items.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> item.getId();
            case 1 -> item.getName();
            case 2 -> item.getPrice();
            case 3 -> item.getQuantity();
            default -> null;
        };
    }
}
