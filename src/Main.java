```java
    import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ReservationFrame frame = new ReservationFrame();
            frame.setVisible(true);
        });
    }
}
```
