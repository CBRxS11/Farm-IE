import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.util.function.Supplier;

public class ShopPanel extends JPanel {

    private final Player player;
    private final InventoryData inventoryData;
    private final Runnable onDataChanged;
    private final Runnable onClose;

    private JLabel goldLabel;
    private JPanel productList;

    private final Image backgroundImage;
    private final Color Green = new Color(26, 101, 24);
    private final Color lightBackground = new Color(232, 218, 184);
    private final Color cardBackground = new Color(203, 203, 203);
    private final Color buttonGreen = new Color(76, 100, 48);

    /* 
    Init shop
    just in case i go insane
    */
    public ShopPanel(
            Player player,
            InventoryData inventoryData,
            Runnable onDataChanged,
            Runnable onClose
    ) {
        this.player = player;
        this.inventoryData = inventoryData;
        this.onDataChanged = onDataChanged;
        this.onClose = onClose;

        backgroundImage = AssetLoader.loadImage(
                "assets/fence-wall.png"
        );

        setLayout(new BorderLayout(0, 12));
        setBackground(lightBackground);

        setBorder(new EmptyBorder(18, 20, 18, 20));

        add(createHeader(), BorderLayout.NORTH);

        productList = new JPanel();
        productList.setLayout(
                new BoxLayout(productList, BoxLayout.Y_AXIS)
        );
        productList.setOpaque(false);

        JScrollPane scrollPane = new JScrollPane(productList);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(20);

        add(scrollPane, BorderLayout.CENTER);

        refreshShop();
    }

    // green mmmmmmmmmmm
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

        JLabel title = new JLabel("FARM SHOP");
        title.setFont(
                new Font("Arial", Font.BOLD, 25)
        );
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
                "Supplies for your growing farm"
        );
        subtitle.setFont(
                new Font("Arial", Font.PLAIN, 13)
        );
        subtitle.setForeground(new Color(210, 220, 190));

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(4));
        titlePanel.add(subtitle);

        JPanel controls = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 12, 5)
        );
        controls.setOpaque(false);

        goldLabel = new JLabel(
                "GOLD: " + player.getGold()
        );
        goldLabel.setFont(
                new Font("Arial", Font.BOLD, 17)
        );
        goldLabel.setForeground(Color.YELLOW);

        controls.add(goldLabel);

        header.add(titlePanel, BorderLayout.WEST);
        header.add(controls, BorderLayout.EAST);

        return header;
    }

    public void refreshShop() {

        productList.removeAll();

        // SEEDS
        addSectionTitle("SEEDS");

        productList.add(createSeedCard(
                () -> new BasicSeed()
        ));

        productList.add(Box.createVerticalStrut(10));

        productList.add(createSeedCard(
                () -> new SilverSeed()
        ));

        productList.add(Box.createVerticalStrut(10));

        productList.add(createSeedCard(
                () -> new GoldenSeed()
        ));

        productList.add(Box.createVerticalStrut(22));

        // FERTILIZERS
        addSectionTitle("FERTILIZERS");

        productList.add(createItemCard(
                FarmItem.BASIC_SPEED_FERTILIZER
        ));

        productList.add(Box.createVerticalStrut(10));

        productList.add(createItemCard(
                FarmItem.BASIC_QUALITY_FERTILIZER
        ));

        goldLabel.setText(
                "GOLD: " + player.getGold()
        );

        productList.revalidate();
        productList.repaint();
    }

    private void addSectionTitle(String text) {

        JLabel title = new JLabel(text);

        title.setFont(
                new Font("Arial", Font.BOLD, 19)
        );

        title.setForeground(Green);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        productList.add(title);
        productList.add(Box.createVerticalStrut(10));
    }

    // Seed section
    private JPanel createSeedCard(
            Supplier<Seed> seedFactory
    ) {

        Seed sample = seedFactory.get();

        String name = sample.getName();

        String description =
                "Growth time: " + sample.getGrowthDays()
                        + " days | Resale: "
                        + sample.getSellPrice() + " Gold";

        return createProductCard(
                name,
                description,
                "Owned: " + inventoryData.getSeedCount(name),
                sample.getCost(),
                () -> purchaseSeed(seedFactory.get())
        );
    }

    private JPanel createItemCard(FarmItem item) {

        return createProductCard(
                item.getName(),
                item.getDescription(),
                "Owned: " + inventoryData.getItemCount(item),
                item.getCost(),
                () -> purchaseItem(item)
        );
    }

    private JPanel createProductCard(
            String name,
            String description,
            String ownedText,
            int cost,
            Runnable purchaseAction
    ) {

        JPanel card = new JPanel(new BorderLayout(15, 5));

        card.setBackground(cardBackground);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(
                                new Color(180, 155, 115), 1
                        ),
                        new EmptyBorder(12, 15, 12, 15)
                )
        );

        card.setPreferredSize(
                new Dimension(600, 88)
        );

        card.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 88)
        );

        card.setMinimumSize(
                new Dimension(0, 88)
        );

        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Product information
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

        // Purchase controls
        JPanel controls = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 8, 5)
        );

        controls.setOpaque(false);

        JLabel ownedLabel = new JLabel(ownedText);
        ownedLabel.setFont(
                new Font("Arial", Font.PLAIN, 12)
        );

        JButton buyButton = new JButton(
                "BUY - " + cost + " GOLD"
        );

        buyButton.setFocusPainted(false);
        buyButton.setFont(
                new Font("Arial", Font.BOLD, 12)
        );
        buyButton.setBackground(buttonGreen);
        buyButton.setForeground(Color.WHITE);

        buyButton.addActionListener(e ->
                purchaseAction.run()
        );

        controls.add(ownedLabel);
        controls.add(buyButton);

        card.add(details, BorderLayout.CENTER);
        card.add(controls, BorderLayout.EAST);

        return card;
    }

    private void purchaseSeed(Seed seed) {

        try {

            player.spendGold(seed.getCost());
            inventoryData.addSeed(seed);

            onDataChanged.run();
            refreshShop();

        } catch (InsufficientFundsException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Purchase Failed",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private void purchaseItem(FarmItem item) {

        try {

            player.spendGold(item.getCost());
            inventoryData.addItem(item);

            onDataChanged.run();
            refreshShop();

        } catch (InsufficientFundsException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Purchase Failed",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    //o yeah, load image for eyecandy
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