
import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.ArrayList;
import java.util.Locale;

public class FarmPanel extends JPanel {

    private final List<Plot> plots;
    private final InventoryData inventoryData;
    private final Runnable onExpand;

    private JPanel plotGrid;

    private final Image backgroundImage;
    private final ImageIcon emptyPlotIcon;
    private final ImageIcon growingIcon;
    private final ImageIcon readyIcon;

    private final List<JButton> plotButtons = new ArrayList<>();

    public FarmPanel(
            List<Plot> plots,
            InventoryData inventoryData,
            Runnable onExpand
    ) {
        this.plots = plots;
        this.inventoryData = inventoryData;
        this.onExpand = onExpand;

        // Load plot sprites once.
        emptyPlotIcon = AssetLoader.loadIcon(
                "assets/plot-soil.png", 105, 105
        );

        growingIcon = AssetLoader.loadIcon(
                "assets/sprout-tiny.png", 105, 105
        );

        readyIcon = AssetLoader.loadIcon(
                "assets/Wheat_Age_7_JE7.png", 105, 105
        );

        backgroundImage = AssetLoader.loadImage(
                "assets/bg-soil.jpg"
        );

        setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel("YOUR FARM");

        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(Color.WHITE);

        title.setBorder(
                BorderFactory.createEmptyBorder(10, 15, 5, 15)
        );

        add(title, BorderLayout.NORTH);

        // Plot grid
        plotGrid = new JPanel(
                new GridLayout(0, 4, 15, 15)
        );

        plotGrid.setOpaque(false);

        JScrollPane scrollPane = new JScrollPane(plotGrid);

        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);

        scrollPane.setBorder(null);

        scrollPane.getVerticalScrollBar().setUnitIncrement(20);

        add(scrollPane, BorderLayout.CENTER);

        // Purchase land button
        JButton expandButton = new JButton("PURCHASE LAND");

        expandButton.setFont(
                new Font("Arial", Font.BOLD, 15)
        );

        expandButton.addActionListener(e -> onExpand.run());

        JPanel bottomPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER)
        );

        bottomPanel.setOpaque(false);
        bottomPanel.add(expandButton);

        add(bottomPanel, BorderLayout.SOUTH);

        refreshFarm();
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        if (backgroundImage != null) {

            int tileSize = 160;

            for (int x = 0; x < getWidth(); x += tileSize) {

                for (int y = 0; y < getHeight(); y += tileSize) {

                    g.drawImage(
                            backgroundImage,
                            x,
                            y,
                            tileSize,
                            tileSize,
                            this
                    );
                }
            }

        } else {

            g.setColor(new Color(100, 65, 35));
            g.fillRect(0, 0, getWidth(), getHeight());
        }
    }

        public void refreshFarm() {

        // Add buttons only when new plots are purchased.
        while (plotButtons.size() < plots.size()) {

                int index = plotButtons.size();

                JButton button = createPlotButton(index);

                plotButtons.add(button);
                plotGrid.add(button);
        }

        // Remove buttons only if plots are removed.
        while (plotButtons.size() > plots.size()) {

                int lastIndex = plotButtons.size() - 1;

                JButton button = plotButtons.remove(lastIndex);

                plotGrid.remove(button);
        }

        // Update existing buttons.
        for (int i = 0; i < plots.size(); i++) {

                updatePlotButton(
                        plotButtons.get(i),
                        i,
                        plots.get(i)
                );
        }

        plotGrid.revalidate();
        plotGrid.repaint();
        }

        private JButton createPlotButton(int plotIndex) {

        JButton button = new JButton();

        button.setPreferredSize(
                new Dimension(145, 165)
        );

        button.setFocusPainted(false);
        button.setContentAreaFilled(false);

        button.setBorder(
                BorderFactory.createEmptyBorder()
        );

        button.setHorizontalTextPosition(
                SwingConstants.CENTER
        );

        button.setVerticalTextPosition(
                SwingConstants.BOTTOM
        );

        button.setForeground(Color.WHITE);

        button.addActionListener(e ->
                interactWithPlot(plotIndex)
        );

        return button;
        }

        private void updatePlotButton(
                JButton button,
                int index,
                Plot plot) {

        ImageIcon icon;
        String status;

        if (plot.isEmpty()) {

                icon = emptyPlotIcon;
                status = "Empty";

        } else if (plot.isReady()) {

                icon = readyIcon;
                status = "Ready to harvest!";

        } else {

                icon = growingIcon;

                String health = plot.isDamaged()
                        ? "<font color='#FF6666'>DAMAGED</font>"
                        : "Healthy";

                status = plot.getSeed().getName()
                        + "<br>"
                        + String.format(
                                Locale.ROOT,
                                "%.0f%% | %.1f days left",
                                plot.getGrowthPercentage(),
                                plot.getExactDaysLeft()
                        )
                        + "<br>"
                        + "Moisture: "
                        + plot.getMoisture()
                        + "/5 ("
                        + plot.getMoistureLabel()
                        + ")"
                        + "<br>"
                        + health;
        }

        button.setIcon(icon);

        button.setText(
                "<html><center>Plot "
                        + (index + 1)
                        + "<br>"
                        + status
                        + "</center></html>"
        );
        }

    private void interactWithPlot(int index) {

        Plot plot = plots.get(index);

        // HARVEST
        if (plot.isReady()) {

            Plant harvested = plot.harvest();

            if (harvested != null) {

                inventoryData.addPlant(harvested);

                JOptionPane.showMessageDialog(
                        this,
                        "Harvested "
                                + harvested.getRarity()
                                + " "
                                + harvested.getName()
                                + "!"
                );
            }
        }

        // PLANT
        else if (plot.isEmpty()) {

            List<Seed> seeds = inventoryData.getSeeds();

            if (seeds.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "You don't have any seeds!\n"
                                + "Visit the shop first."
                );

                return;
            }

            String[] seedOptions = new String[seeds.size()];

            for (int i = 0; i < seeds.size(); i++) {

                Seed seed = seeds.get(i);

                seedOptions[i] = seed.getName()
                        + " - "
                        + seed.getGrowthDays()
                        + " days";
            }

            String selected = (String) JOptionPane.showInputDialog(
                    this,
                    "Choose a seed to plant:",
                    "Plant Seed",
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    seedOptions,
                    seedOptions[0]
            );

            if (selected != null) {

                int selectedIndex = -1;

                for (int i = 0; i < seedOptions.length; i++) {

                    if (seedOptions[i].equals(selected)) {
                        selectedIndex = i;
                        break;
                    }
                }

                if (selectedIndex != -1) {

                    Seed chosenSeed = seeds.get(selectedIndex);

                    if (plot.plant(chosenSeed)) {

                        inventoryData.removeSeed(chosenSeed);
                    }
                }
            }
        }

        // MANAGE GROWING CROP
        else {

            manageGrowingPlot(index, plot);
        }

        refreshFarm();
    }

    private void manageGrowingPlot(int index, Plot plot) {

        String[] actions = {
                "WATER",
                "APPLY SPEED FERTILIZER",
                "APPLY QUALITY FERTILIZER",
                "CLOSE"
        };

        while (!plot.isEmpty() && !plot.isReady()) {

            String health = plot.isDamaged()
                    ? "DAMAGED"
                    : "Healthy";

            String information = String.format(
                    "Plot %d\n"
                            + "Crop: %s\n"
                            + "Growth: %.1f%%\n"
                            + "Time remaining: %.1f days\n"
                            + "Soil moisture: %d/5 (%s)\n"
                            + "Crop condition: %s\n\n"
                            + "Speed Fertilizer: %s\n"
                            + "Quality Fertilizer: %s\n\n"
                            + "Available Speed Fertilizer: %d\n"
                            + "Available Quality Fertilizer: %d",
                    index + 1,
                    plot.getSeed().getName(),
                    plot.getGrowthPercentage(),
                    plot.getExactDaysLeft(),
                    plot.getMoisture(),
                    plot.getMoistureLabel(),
                    health,
                    plot.hasSpeedFertilizerApplied()
                            ? "Applied" : "Not applied",
                    plot.hasQualityFertilizerApplied()
                            ? "Applied" : "Not applied",
                    inventoryData.getItemCount(
                            FarmItem.BASIC_SPEED_FERTILIZER
                    ),
                    inventoryData.getItemCount(
                            FarmItem.BASIC_QUALITY_FERTILIZER
                    )
            );

            int choice = JOptionPane.showOptionDialog(
                    this,
                    information,
                    "Manage Plot " + (index + 1),
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    actions,
                    actions[3]
            );

            if (choice == 0) {

                if (plot.water()) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Crop watered successfully!\n"
                                    + "Moisture: "
                                    + plot.getMoisture() + "/5"
                    );

                } else {

                    JOptionPane.showMessageDialog(
                            this,
                            "The soil is already fully watered."
                    );
                }

            } else if (choice == 1) {

                if (plot.hasSpeedFertilizerApplied()) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Speed Fertilizer has already been applied."
                    );

                } else if (inventoryData.getItemCount(
                        FarmItem.BASIC_SPEED_FERTILIZER
                ) == 0) {

                    JOptionPane.showMessageDialog(
                            this,
                            "You don't have any Speed Fertilizer."
                    );

                } else if (plot.applySpeedFertilizer(inventoryData)) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Speed Fertilizer applied!\n"
                                    + "Growth time reduced by one day."
                    );
                }

            } else if (choice == 2) {

                if (plot.hasQualityFertilizerApplied()) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Quality Fertilizer has already been applied."
                    );

                } else if (inventoryData.getItemCount(
                        FarmItem.BASIC_QUALITY_FERTILIZER
                ) == 0) {

                    JOptionPane.showMessageDialog(
                            this,
                            "You don't have any Quality Fertilizer."
                    );

                } else if (plot.applyQualityFertilizer(inventoryData)) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Quality Fertilizer applied!\n"
                                    + "Rare and Legendary chances improved."
                    );
                }

            } else {

                break;
            }
        }
    }
}