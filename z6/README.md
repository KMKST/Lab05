# Magazyn produktów — Lab05 (Java Swing + JDBC/MVC)

Prosta aplikacja desktopowa w Java Swing + SQLite JDBC:

- `model/Item.java` — encja (`id`, `name`, `price`, `quantity`)
- `model/ItemTableModel.java` — własny `AbstractTableModel`
- `dao/ItemDao.java` — obsługa SQLite przez `PreparedStatement` (tworzenie tabeli + CRUD)
- `validation/ItemFormValidator.java` — walidacja pól formularza
- `view/MainFrame.java` — okno Swing (`JTable` z sortowaniem i `convertRowIndexToModel`, formularz, `Enter` / `Escape`, `JOptionPane`)
- `Main.java` — uruchomienie aplikacji

## Uruchomienie

```bash
mvn test
mvn compile exec:java
```
