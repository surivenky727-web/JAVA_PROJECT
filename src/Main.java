public class Main {

    public static void main(String[] args) {

        javax.swing.SwingUtilities.invokeLater(() -> {
            // keep a reference to prevent unused-instance warning
            @SuppressWarnings("unused")
            MainFrame frame = new MainFrame();
        });

    }

}