import javax.swing.*;
import java.awt.*;

public class GuiMain {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
                
            // Indicator for preloading assets
            JWindow loading = new JWindow();

            JPanel panel = new JPanel(
                    new GridLayout(2, 1, 5, 5)
            );

            panel.setBackground(new Color(45, 55, 35));

            panel.setBorder(
                    BorderFactory.createEmptyBorder(
                            20, 35, 20, 35
                    )
            );

            JLabel title = new JLabel(
                    "FARM-IE",
                    SwingConstants.CENTER
            );

            title.setFont(
                    new Font("Arial", Font.BOLD, 24)
            );

            title.setForeground(Color.WHITE);

            JLabel status = new JLabel(
                    "Loading farm assets...",
                    SwingConstants.CENTER
            );

            status.setForeground(
                    new Color(210, 220, 190)
            );

            panel.add(title);
            panel.add(status);

            loading.setContentPane(panel);
            loading.setSize(320, 120);
            loading.setLocationRelativeTo(null);
            loading.setVisible(true);

            new SwingWorker<Void, Void>() {

                @Override
                protected Void doInBackground() {
                    AssetLoader.preloadAssets();
                    return null;
                }

                // Close indicator
                @Override
                protected void done() {
                    try {
                        get();
                        loading.dispose();
                        new GameWindow();

                    } catch (Exception e) {
                        loading.dispose();

                        JOptionPane.showMessageDialog(
                                null,
                                "Unable to load game assets: "
                                        + e.getMessage(),
                                "Loading Error",
                                JOptionPane.ERROR_MESSAGE
                        );

                        e.printStackTrace();
                    }
                }

            }.execute();
        });
    }
}