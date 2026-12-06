import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;

public class GameWindow extends JFrame {

    private JLabel dayLabel;
    private JLabel goldLabel;
    private JLabel weatherLabel;
    private WeatherSystem weatherSystem;

    private Player player;
    private InventoryData inventoryData;
    private List<Plot> plots;

    private int presentDay = 1;

    private FarmPanel farmPanel;

    private JDialog shopDialog;
    private JDialog inventoryDialog;
    private ShopPanel shopPanel;
    private InventoryPanel inventoryPanel;

    private boolean isFullscreen = false;
    private Rectangle oldBounds;
    private boolean oldUndecorated;

    private JDialog createDialog(
        String title,
        int width,
        int height
        ) {

        JDialog dialog = new JDialog(this, title, true);

        dialog.setSize(width, height);

        dialog.setMinimumSize(
                new Dimension(600, 500)
        );

        dialog.setDefaultCloseOperation(
                WindowConstants.HIDE_ON_CLOSE
        );

        dialog.setLocationRelativeTo(this);

        return dialog;
        }

    public GameWindow() {

        setTitle("Farm-IE");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);

        // Initialize existing game objects
        player = new Player();
        inventoryData = new InventoryData();
        weatherSystem = new WeatherSystem();

        plots = new ArrayList<>();

        // Start with four plots
        for (int i = 0; i < 4; i++) {
            plots.add(new Plot());
        }

        setLayout(new BorderLayout());

        // Top bar
        add(createTopBar(), BorderLayout.NORTH);

        // Farm area
        farmPanel = new FarmPanel(
                plots,
                inventoryData,
                this::purchaseLand
        );

        add(farmPanel, BorderLayout.CENTER);

        // Bottom bar
        add(createBottomBar(), BorderLayout.SOUTH);

        setupFullscreenKeyBinding();

        refreshTopBar();

        setVisible(true);
    }
 
        private JPanel createTopBar() {

        Image background = AssetLoader.loadImage(
                "assets/wood-frame-2.png"
        );

        JPanel panel = new JPanel(new BorderLayout()) {

        @Override
        protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                AssetLoader.drawCover(
                        g, this, background, 0.0f
                );
        }
        };

        panel.setPreferredSize(new Dimension(0, 65));
        panel.setOpaque(true);

        dayLabel = new JLabel("Day: 1");
        dayLabel.setFont(new Font("Arial", Font.BOLD, 19));
        dayLabel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
        dayLabel.setForeground(Color.WHITE);

        weatherLabel = new JLabel();
        weatherLabel.setFont(new Font("Arial", Font.BOLD, 14));
        weatherLabel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
        weatherLabel.setForeground(new Color(220, 230, 190));

        goldLabel = new JLabel();
        goldLabel.setFont(new Font("Arial", Font.BOLD, 18));
        goldLabel.setForeground(Color.YELLOW);

        JButton shopButton = new JButton("SHOP");
        JButton inventoryButton = new JButton("INVENTORY");
        JButton waterButton = new JButton("WATER PLANTS");

        styleTopButton(shopButton);
        styleTopButton(inventoryButton);
        styleTopButton(waterButton);

        shopButton.addActionListener(e -> openShop());
        inventoryButton.addActionListener(e -> openInventory());
        waterButton.addActionListener(e -> waterPlants());

        JPanel rightPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 0)
        );

        rightPanel.setOpaque(false);

        rightPanel.add(shopButton);
        rightPanel.add(inventoryButton);
        rightPanel.add(waterButton);
        rightPanel.add(goldLabel);

        panel.add(dayLabel, BorderLayout.WEST);
        panel.add(weatherLabel, BorderLayout.CENTER);
        panel.add(rightPanel, BorderLayout.EAST);
        
        return panel;
}

private void styleTopButton(JButton button) {
        
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setBackground(new Color(190, 150, 95));
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        }

        private JPanel createBottomBar() {

                Image background = AssetLoader.loadImage(
                "assets/wood-frame.png"
        );

        JPanel panel = new JPanel(
                new FlowLayout(FlowLayout.CENTER)
        ) {

        @Override
        protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                AssetLoader.drawCover(
                        g, this, background, 1.0f
                );
        }
        };

        panel.setPreferredSize(new Dimension(0, 80));
        panel.setOpaque(true);

        JButton sleepButton = new JButton();

        ImageIcon sleepIcon = AssetLoader.loadTrimmedIcon(
                "assets/wood-sleep-button.png",
                400,
                95
        );

        if (sleepIcon != null) {

                sleepButton.setIcon(sleepIcon);
                sleepButton.setText("");

                sleepButton.setPreferredSize(
                        new Dimension(200, 55)
                );

                // Remove the default button appearance.
                sleepButton.setBorderPainted(false);
                sleepButton.setContentAreaFilled(false);
                sleepButton.setOpaque(false);

                // Remove extra spacing around the image.
                sleepButton.setMargin(
                        new Insets(0, 0, 0, 0)
                );

                sleepButton.setHorizontalAlignment(
                        SwingConstants.CENTER
                );

                sleepButton.setVerticalAlignment(
                        SwingConstants.CENTER
                );

        } else {
                sleepButton.setText("SLEEP");
        }

        sleepButton.setFocusPainted(false);

        sleepButton.addActionListener(e -> sleep());

        panel.add(sleepButton);

        return panel;
        }

        private void waterPlants() {

        while (true) {

                List<Plot> availablePlots = new ArrayList<>();
                List<String> options = new ArrayList<>();

                boolean hasGrowingCrop = false;

                for (int i = 0; i < plots.size(); i++) {

                Plot plot = plots.get(i);

                if (plot.isEmpty() || plot.isReady()) {
                        continue;
                }

                hasGrowingCrop = true;

                if (plot.getMoisture() < 5) {

                        availablePlots.add(plot);

                        options.add(
                                "Plot " + (i + 1)
                                        + " - " + plot.getSeed().getName()
                                        + " | Moisture: "
                                        + plot.getMoisture() + "/5 ("
                                        + plot.getMoistureLabel() + ")"
                        );
                }
                }

                if (availablePlots.isEmpty()) {

                String message = hasGrowingCrop
                        ? "All growing crops are fully watered."
                        : "There are no growing crops to water.";

                JOptionPane.showMessageDialog(
                        this,
                        message,
                        "Water Plants",
                        JOptionPane.INFORMATION_MESSAGE
                );

                break;
                }

                String selected = (String) JOptionPane.showInputDialog(
                        this,
                        "Select a crop to water.\n"
                                + "Watering adds 2 moisture.",
                        "Water Plants",
                        JOptionPane.PLAIN_MESSAGE,
                        null,
                        options.toArray(new String[0]),
                        options.get(0)
                );

                // Cancel returns to the farm.
                if (selected == null) {
                break;
                }

                int selectedIndex = options.indexOf(selected);

                if (selectedIndex >= 0) {

                Plot selectedPlot = availablePlots.get(selectedIndex);

                if (selectedPlot.water()) {
                        farmPanel.refreshFarm();
                }
                }
        }
        }

    private void purchaseLand() {

        int cost = plots.size() * 50;

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Purchase another plot for " + cost + " Gold?",
                "Farm Expansion",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            player.spendGold(cost);

            plots.add(new Plot());

            farmPanel.refreshFarm();
            refreshTopBar();

            JOptionPane.showMessageDialog(
                    this,
                    "Land purchased successfully!"
            );

        } catch (InsufficientFundsException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Expansion Failed",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private void openShop() {

        if (shopDialog == null) {

                shopDialog = createDialog(
                        "Farm-IE | Shop", 720, 620
                );

                shopPanel = new ShopPanel(
                        player,
                        inventoryData,
                        this::refreshTopBar,
                        () -> shopDialog.setVisible(false)
                );

                shopDialog.setContentPane(shopPanel);

        } else {

                shopPanel.refreshShop();
        }

        shopDialog.setVisible(true);
        }

    private void openInventory() {

        if (inventoryDialog == null) {

                inventoryDialog = createDialog(
                        "Farm-IE | Inventory", 720, 650
                );

                inventoryPanel = new InventoryPanel(
                        player,
                        inventoryData,
                        this::refreshTopBar
                );

                inventoryDialog.setContentPane(inventoryPanel);

        } else {

                inventoryPanel.refreshInventory();
        }

        inventoryDialog.setVisible(true);
        }

   
        private void sleep() {

        boolean[] hadCrop = new boolean[plots.size()];
        boolean[] wasDamaged = new boolean[plots.size()];
        String[] cropNames = new String[plots.size()];

        // Record the condition of every crop before sleeping.
        for (int i = 0; i < plots.size(); i++) {

                Plot plot = plots.get(i);

                hadCrop[i] = !plot.isEmpty();
                wasDamaged[i] = plot.isDamaged();

                if (hadCrop[i]) {
                cropNames[i] = plot.getSeed().getName();
                }
        }

        // Advance to the next day using the new weather system.
        presentDay++;

        weatherSystem.nextDay(presentDay, plots);

        List<String> events = new ArrayList<>();

        // Check what happened to each crop overnight.
        for (int i = 0; i < plots.size(); i++) {

                Plot plot = plots.get(i);

                if (!hadCrop[i]) {
                continue;
                }

                if (plot.isEmpty()) {

                events.add(
                        cropNames[i] + " in Plot " + (i + 1)
                                + " died because of weather conditions."
                );

                } else if (!wasDamaged[i] && plot.isDamaged()) {

                events.add(
                        cropNames[i] + " in Plot " + (i + 1)
                                + " became damaged."
                );

                } else if (wasDamaged[i] && !plot.isDamaged()) {

                events.add(
                        cropNames[i] + " in Plot " + (i + 1)
                                + " recovered!"
                );
                }
        }

        if (presentDay == 11) {
                events.add(
                        "Extreme weather can now appear. Protect your crops!"
                );
        }

        farmPanel.refreshFarm();
        refreshTopBar();

        StringBuilder message = new StringBuilder();

        message.append("A new day begins!")
                .append("\nDay ").append(presentDay)
                .append("\n")
                .append(weatherSystem.getWeatherReport());

        if (!events.isEmpty()) {

                message.append("\n\nFarm Events:");

                for (String event : events) {
                message.append("\n• ").append(event);
                }
        }

        JOptionPane.showMessageDialog(
                this,
                message.toString(),
                "New Day",
                JOptionPane.INFORMATION_MESSAGE
        );
        }

    private void refreshTopBar() {

        dayLabel.setText("Day: " + presentDay);
        goldLabel.setText("Gold: " + player.getGold());

        weatherLabel.setText(
                weatherSystem.getWeatherReport()
        );
        }

    private void setupFullscreenKeyBinding() {

        String actionKey = "toggleFullscreen";

        InputMap inputMap = getRootPane().getInputMap(
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        ActionMap actionMap = getRootPane().getActionMap();

        inputMap.put(
                KeyStroke.getKeyStroke("F11"),
                actionKey
        );

        actionMap.put(actionKey, new AbstractAction() {

            @Override
            public void actionPerformed(ActionEvent e) {
                toggleFullscreen();
            }
        });
    }

    // Messing around the java graphics env, this will use GPU info
    // Adds "f11" as keybind to fullscreen
    private void toggleFullscreen() {

        if (!isFullscreen) {

            oldBounds = getBounds();
            oldUndecorated = isUndecorated();

            dispose();

            setUndecorated(true);
            setResizable(false);

            GraphicsEnvironment environment =
                    GraphicsEnvironment.getLocalGraphicsEnvironment();

            Rectangle screenBounds =
                    environment.getDefaultScreenDevice()
                            .getDefaultConfiguration()
                            .getBounds();

            setBounds(screenBounds);
            setExtendedState(JFrame.NORMAL);
            setVisible(true);

            isFullscreen = true;

        } else {

            dispose();

            setUndecorated(oldUndecorated);
            setResizable(true);

            setBounds(oldBounds);
            setExtendedState(JFrame.NORMAL);
            setVisible(true);

            isFullscreen = false;
        }
    }
}