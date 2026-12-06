import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.util.List;

public class InventoryPanel extends JPanel {

    private final Player player;
    private final InventoryData inventoryData;
    private final Runnable onDataChanged;
    
    private JLabel goldLabel;
    private JPanel inventoryList;
    
    private final Image backgroundImage;
    private final Color Green = new Color(26, 101, 24);
    private final Color lightBackground = new Color(232, 218, 184);
    private final Color cardBackground = new Color(203, 203, 203);
    private final Color buttonGreen = new Color(76, 100, 48);

    // init inventory panel just in case...
    public InventoryPanel(
            Player player,
            InventoryData inventoryData,
            Runnable onDataChanged
    ) {
        this.player = player;
        this.inventoryData = inventoryData;
        this.onDataChanged = onDataChanged;

        backgroundImage = AssetLoader.loadImage(
                "assets/fence-wall.png"
        );

        setLayout(new BorderLayout(0, 12));
        setBackground(lightBackground);
        
        setBorder(
                new EmptyBorder(18, 20, 18, 20)
        );
        
        add(createHeader(), BorderLayout.NORTH);
        
        inventoryList = new JPanel();
        
        inventoryList.setLayout(
                new BoxLayout(inventoryList, BoxLayout.Y_AXIS)
        );
        
        inventoryList.setOpaque(false);
        
        JScrollPane scrollPane = new JScrollPane(inventoryList);
        
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        
        scrollPane.setBorder(null);

        scrollPane.getVerticalScrollBar().setUnitIncrement(20);

        add(scrollPane, BorderLayout.CENTER);

        refreshInventory();
    }

    //mmmmmm Greennnn
    private JPanel createHeader() {

        JPanel header = new JPanel(new BorderLayout());

        header.setBackground(Green);

        header.setBorder(
                new EmptyBorder(14, 18, 14, 18)
        );

        JPanel titlePanel = new JPanel();

        titlePanel.setOpaque(false);

        titlePanel.setLayout(
                new BoxLayout(titlePanel, BoxLayout.Y_AXIS)
        );

        JLabel title = new JLabel("INVENTORY");

        title.setFont(
                new Font("Arial", Font.BOLD, 25)
        );

        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
                "Your collected farming supplies"
        );

        subtitle.setFont(
                new Font("Arial", Font.PLAIN, 13)
        );

        subtitle.setForeground(
                new Color(210, 220, 190)
        );

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(4));
        titlePanel.add(subtitle);

        goldLabel = new JLabel(
                "GOLD: " + player.getGold()
        );

        goldLabel.setFont(
                new Font("Arial", Font.BOLD, 17)
        );

        goldLabel.setForeground(Color.YELLOW);

        header.add(titlePanel, BorderLayout.WEST);
        header.add(goldLabel, BorderLayout.EAST);

        return header;
    }

    public void refreshInventory() {

        inventoryList.removeAll();

        // SEEDS
        addSectionTitle("SEEDS");

        inventoryList.add(createCountCard(
                "Basic Seed",
                "Growth time: 2 days",
                inventoryData.getSeedCount("Basic Seed")
        ));

        inventoryList.add(Box.createVerticalStrut(8));

        inventoryList.add(createCountCard(
                "Silver Seed",
                "Growth time: 3 days",
                inventoryData.getSeedCount("Silver Seed")
        ));

        inventoryList.add(Box.createVerticalStrut(8));

        inventoryList.add(createCountCard(
                "Golden Seed",
                "Growth time: 4 days",
                inventoryData.getSeedCount("Golden Seed")
        ));

        inventoryList.add(Box.createVerticalStrut(20));

        // FERTILIZERS
        addSectionTitle("FERTILIZERS");

        inventoryList.add(createCountCard(
                FarmItem.BASIC_SPEED_FERTILIZER.getName(),
                FarmItem.BASIC_SPEED_FERTILIZER.getDescription(),
                inventoryData.getItemCount(
                        FarmItem.BASIC_SPEED_FERTILIZER
                )
        ));

        inventoryList.add(Box.createVerticalStrut(8));

        inventoryList.add(createCountCard(
                FarmItem.BASIC_QUALITY_FERTILIZER.getName(),
                FarmItem.BASIC_QUALITY_FERTILIZER.getDescription(),
                inventoryData.getItemCount(
                        FarmItem.BASIC_QUALITY_FERTILIZER
                )
        ));

        inventoryList.add(Box.createVerticalStrut(20));

        // HARVESTED PLANTS
        addSectionTitle(
                "HARVESTED PLANTS ("
                        + inventoryData.getPlantCount() + ")"
        );

        List<Plant> plants = inventoryData.getPlants();

        if (plants.isEmpty()) {

            inventoryList.add(createEmptyCard(
                    "No harvested plants yet.",
                    "Harvest crops from your farm to collect them here."
            ));

        } else {

            for (int i = 0; i < plants.size(); i++) {

                Plant plant = plants.get(i);

                inventoryList.add(
                        createPlantCard(plant, i)
                );

                inventoryList.add(Box.createVerticalStrut(8));
            }
        }

        goldLabel.setText(
                "GOLD: " + player.getGold()
        );

        inventoryList.revalidate();
        inventoryList.repaint();
    }

    private void addSectionTitle(String text) {

        JLabel title = new JLabel(text);

        title.setFont(
                new Font("Arial", Font.BOLD, 19)
        );

        title.setForeground(Green);

        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        inventoryList.add(title);

        inventoryList.add(
                Box.createVerticalStrut(10)
        );
    }

    private JPanel createCountCard(
            String name,
            String description,
            int quantity
    ) {

        JPanel card = createCard(75);

        JPanel details = new JPanel();

        details.setOpaque(false);

        details.setLayout(
                new BoxLayout(details, BoxLayout.Y_AXIS)
        );

        JLabel nameLabel = new JLabel(name);

        nameLabel.setFont(
                new Font("Arial", Font.BOLD, 16)
        );

        nameLabel.setForeground(Green);

        JLabel descriptionLabel = new JLabel(description);

        descriptionLabel.setFont(
                new Font("Arial", Font.PLAIN, 12)
        );

        descriptionLabel.setForeground(
                new Color(90, 80, 60)
        );

        details.add(nameLabel);
        details.add(Box.createVerticalStrut(5));
        details.add(descriptionLabel);

        JLabel quantityLabel = new JLabel(
                "OWNED: " + quantity
        );

        quantityLabel.setFont(
                new Font("Arial", Font.BOLD, 14)
        );

        quantityLabel.setForeground(buttonGreen);

        card.add(details, BorderLayout.CENTER);
        card.add(quantityLabel, BorderLayout.EAST);

        return card;
    }

    private JPanel createPlantCard(
            Plant plant,
            int index
    ) {

        JPanel card = createCard(104);

        // CROP IMAGE
        JLabel imageLabel = new JLabel();

        imageLabel.setPreferredSize(
                new Dimension(82, 82)
        );

        imageLabel.setHorizontalAlignment(
                SwingConstants.CENTER
        );

        String imagePath = getPlantImagePath(plant);

        ImageIcon plantIcon = AssetLoader.loadTrimmedIcon(
        imagePath,
        82,
        82
        );
        
        if (plantIcon != null) {

            imageLabel.setIcon(plantIcon);

        } else {

            imageLabel.setText("No image");
        }

        imageLabel.setToolTipText(plant.getName());

        // PLANT INFORMATION
        JPanel details = new JPanel();

        details.setOpaque(false);

        details.setLayout(
                new BoxLayout(details, BoxLayout.Y_AXIS)
        );

        JLabel nameLabel = new JLabel(
                plant.getName()
        );

        nameLabel.setFont(
                new Font("Arial", Font.BOLD, 16)
        );

        nameLabel.setForeground(Green);

        JLabel typeLabel = new JLabel(
                plant.getType() + " | " + plant.getRarity()
        );

        typeLabel.setFont(
                new Font("Arial", Font.PLAIN, 12)
        );

        typeLabel.setForeground(
                new Color(90, 80, 60)
        );

        JLabel valueLabel = new JLabel(
                "Value: " + plant.getSellPrice() + " Gold"
        );

        valueLabel.setFont(
                new Font("Arial", Font.PLAIN, 12)
        );

        valueLabel.setForeground(
                new Color(90, 80, 60)
        );

        details.add(nameLabel);
        details.add(Box.createVerticalStrut(5));
        details.add(typeLabel);
        details.add(Box.createVerticalStrut(3));
        details.add(valueLabel);

        // SELL BUTTON
        JButton sellButton = new JButton(
                "SELL - " + plant.getSellPrice() + " GOLD"
        );

        sellButton.setFocusPainted(false);

        sellButton.setFont(
                new Font("Arial", Font.BOLD, 12)
        );

        sellButton.setBackground(buttonGreen);
        sellButton.setForeground(Color.WHITE);

        sellButton.addActionListener(e ->
                sellPlant(index)
        );

        card.add(imageLabel, BorderLayout.WEST);
        card.add(details, BorderLayout.CENTER);
        card.add(sellButton, BorderLayout.EAST);

        return card;
    }

    private String getPlantImagePath(Plant plant) {

        String name = plant.getName();

        if (name.equalsIgnoreCase("Daisy")) {
            return "assets/crops/daisy-grown.png";
        }

        if (name.equalsIgnoreCase("Orchid")) {
            return "assets/crops/orchid-grown.png";
        }

        if (name.equalsIgnoreCase("Moonbloom")) {
            return "assets/crops/moonbloom-grown.png";
        }

        if (name.equalsIgnoreCase("Banana")) {
            return "assets/crops/banana-grown.png";
        }

        if (name.equalsIgnoreCase("Mango")) {
            return "assets/crops/mango-grown.png";
        }

        if (name.equalsIgnoreCase("Dragonfruit")) {
            return "assets/crops/dragonfruit-grown.png";
        }

        if (name.equalsIgnoreCase("Carrot")) {
            return "assets/crops/carrot-grown.png";
        }

        if (name.equalsIgnoreCase("Purple Yam")) {
            return "assets/crops/purpleyam-grown.png";
        }

        if (name.equalsIgnoreCase("Golden Pumpkin")) {
            // The existing asset filename uses this spelling.
            return "assets/crops/goldenpumkin-grown.png";
        }

        // Fallback for an unrecognized plant.
        return "assets/sprout-tiny.png";
    }

    private JPanel createEmptyCard(
            String title,
            String description
    ) {

        JPanel card = createCard(75);

        JPanel details = new JPanel();

        details.setOpaque(false);

        details.setLayout(
                new BoxLayout(details, BoxLayout.Y_AXIS)
        );

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(
                new Font("Arial", Font.BOLD, 15)
        );

        titleLabel.setForeground(Green);

        JLabel descriptionLabel = new JLabel(description);

        descriptionLabel.setFont(
                new Font("Arial", Font.PLAIN, 12)
        );

        descriptionLabel.setForeground(
                new Color(90, 80, 60)
        );

        details.add(titleLabel);
        details.add(Box.createVerticalStrut(5));
        details.add(descriptionLabel);

        card.add(details, BorderLayout.CENTER);

        return card;
    }

    private JPanel createCard(int height) {

        JPanel card = new JPanel(
                new BorderLayout(15, 5)
        );

        card.setBackground(cardBackground);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(
                                new Color(180, 155, 115),
                                1
                        ),
                        new EmptyBorder(10, 12, 10, 12)
                )
        );

        card.setPreferredSize(
                new Dimension(600, height)
        );

        card.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, height)
        );

        card.setMinimumSize(
                new Dimension(0, height)
        );

        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        return card;
    }

    private void sellPlant(int index) {

        if (index < 0 || index >= inventoryData.getPlantCount()) {
            return;
        }

        Plant plant = inventoryData.getPlants().get(index);

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Sell " + plant.getName()
                        + " for " + plant.getSellPrice()
                        + " Gold?",
                "Confirm Sale",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        Plant soldPlant = inventoryData.removePlant(index);

        if (soldPlant != null) {

            int earnings = soldPlant.getSellPrice();

            player.addGold(earnings);

            onDataChanged.run();

            refreshInventory();
        }
    }

    //load image for eyecandy
    @Override
        protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        AssetLoader.drawCover(
                g,
                this,
                backgroundImage,
                0.5f
        );
        }
}