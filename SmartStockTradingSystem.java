
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class SmartStockTradingSystem {

    static JFrame frame;
    static JPanel contentPanel;

    // Theme Colors
    static Color dark = new Color(23, 21, 47);
    static Color sidebarColor = new Color(48, 43, 99);
    static Color green = new Color(91, 95, 239);
    static Color panelColor = new Color(55, 51, 95);
    static Color textColor = new Color(244, 243, 255);

    static String[] companies = {
        "Tata Motors", "Reliance", "Infosys",
        "TCS", "HDFC Bank", "Wipro"
    };

    static double[] prices = {
        750, 1250, 1800, 3500, 1650, 550
    };

    static double balance = 50000;
    static double realizedProfitLoss = 0;

    // Holding Class - Encapsulation
    static class Holding {
        private int quantity;
        private double averagePrice;

        Holding(int quantity, double averagePrice) {
            this.quantity = quantity;
            this.averagePrice = averagePrice;
        }

        public int getQuantity() {
            return quantity;
        }

        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }

        public double getAveragePrice() {
            return averagePrice;
        }

        public void setAveragePrice(double averagePrice) {
            this.averagePrice = averagePrice;
        }
    }

    static Map<String, Holding> portfolio = new LinkedHashMap<>();

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> createGUI());
    }

    // Main GUI
    static void createGUI() {
        frame = new JFrame("SmartStock Trading System");
        frame.setSize(1200, 750);
        frame.setMinimumSize(new Dimension(950, 600));
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout());
        frame.getContentPane().setBackground(dark);

        JPanel sidebar = new JPanel();
        sidebar.setBackground(sidebarColor);
        sidebar.setPreferredSize(new Dimension(230, 750));
        sidebar.setLayout(new GridLayout(9, 1, 10, 10));
        sidebar.setBorder(
            BorderFactory.createEmptyBorder(15, 10, 15, 10)
        );

        JLabel logo = new JLabel("SmartStock", SwingConstants.CENTER);
        logo.setForeground(green);
        logo.setFont(new Font("Arial", Font.BOLD, 25));
        sidebar.add(logo);

        addMenuButton(sidebar, "Dashboard", () -> showDashboard());
        addMenuButton(sidebar, "Stock Market", () -> showStockMarket());
        addMenuButton(sidebar, "Buy Shares", () -> showBuyShares());
        addMenuButton(sidebar, "Sell Shares", () -> showSellShares());
        addMenuButton(sidebar, "My Portfolio", () -> showPortfolio());
        addMenuButton(sidebar, "Profit & Loss", () -> showProfitLoss());

        addMenuButton(sidebar, "Update Share Price",
            () -> showUpdateSharePrice());

        JButton exitButton = createButton("Exit");
        exitButton.addActionListener(e -> {
            int choice = JOptionPane.showConfirmDialog(
                frame,
                "Are you sure you want to exit?",
                "Exit",
                JOptionPane.YES_NO_OPTION
            );

            if (choice == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });
        sidebar.add(exitButton);

        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(dark);

        frame.add(sidebar, BorderLayout.WEST);
        frame.add(contentPanel, BorderLayout.CENTER);

        showDashboard();
        frame.setVisible(true);
    }

    static void addMenuButton(
        JPanel panel, String name, Runnable action
    ) {
        JButton button = createButton(name);
        button.addActionListener(e -> action.run());
        panel.add(button);
    }

    static JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(panelColor);
        button.setForeground(textColor);
        button.setFocusPainted(false);
        button.setFont(new Font("Arial", Font.BOLD, 15));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    static JLabel createLabel(String text, int size) {
        JLabel label = new JLabel(text);
        label.setForeground(textColor);
        label.setFont(new Font("Arial", Font.BOLD, size));
        return label;
    }

    static JPanel createCard(String title, String value) {
        JPanel card = new JPanel(new GridLayout(2, 1, 5, 5));
        card.setBackground(panelColor);
        card.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(green, 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
            )
        );

        JLabel heading = createLabel(title, 16);

        JLabel amount = new JLabel(value);
        amount.setForeground(green);
        amount.setFont(new Font("Arial", Font.BOLD, 24));

        card.add(heading);
        card.add(amount);

        return card;
    }

    static void setPage(JPanel panel) {
        contentPanel.removeAll();
        contentPanel.add(panel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    // Dashboard
    static void showDashboard() {
        JPanel page = new JPanel(new BorderLayout(20, 20));
        page.setBackground(dark);
        page.setBorder(
            BorderFactory.createEmptyBorder(30, 30, 30, 30)
        );

        page.add(
            createLabel("SmartStock Trading Dashboard", 28),
            BorderLayout.NORTH
        );

        JPanel cards = new JPanel(new GridLayout(1, 3, 20, 20));
        cards.setBackground(dark);

        cards.add(createCard("Available Balance", money(balance)));
        cards.add(createCard("Total Investment",
            money(getTotalInvestment())));
        cards.add(createCard("Total Profit / Loss",
            money(getTotalProfitLoss())));

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(dark);
        center.add(cards, BorderLayout.NORTH);

        JLabel welcome = createLabel(
            "<html>Welcome to SmartStock!<br><br>"
            + "Buy shares, sell shares and manage your portfolio.<br>"
            + "Update share prices and track your profit or loss.</html>",
            20
        );

        welcome.setBorder(
            BorderFactory.createEmptyBorder(50, 10, 10, 10)
        );

        center.add(welcome, BorderLayout.CENTER);
        page.add(center, BorderLayout.CENTER);

        setPage(page);
    }

    // Stock Market
    static void showStockMarket() {
        JPanel page = new JPanel(new BorderLayout(15, 15));
        page.setBackground(dark);
        page.setBorder(
            BorderFactory.createEmptyBorder(30, 30, 30, 30)
        );

        page.add(createLabel("Stock Market", 28), BorderLayout.NORTH);

        String[] columns = {"Company Name", "Current Price"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (int i = 0; i < companies.length; i++) {
            model.addRow(new Object[] {
                companies[i], money(prices[i])
            });
        }

        JTable table = new JTable(model);
        styleTable(table);

        page.add(new JScrollPane(table), BorderLayout.CENTER);
        setPage(page);
    }

    // Update Share Price
    static void showUpdateSharePrice() {
        JPanel page = new JPanel(new GridLayout(5, 2, 15, 20));
        page.setBackground(dark);
        page.setBorder(
            BorderFactory.createEmptyBorder(100, 100, 100, 100)
        );

        JLabel title = createLabel("Update Share Price", 28);

        JComboBox<String> companyBox = new JComboBox<>(companies);
        styleInput(companyBox);

        JLabel currentPriceLabel =
            createLabel("Current Price: " + money(prices[0]), 17);

        JTextField newPriceField = new JTextField();
        styleInput(newPriceField);

        JButton updateButton = createButton("Update Price");

        companyBox.addActionListener(e -> {
            int index = companyBox.getSelectedIndex();

            if (index >= 0) {
                currentPriceLabel.setText(
                    "Current Price: " + money(prices[index])
                );
            }
        });

        updateButton.addActionListener(e -> {
            try {
                int index = companyBox.getSelectedIndex();

                if (index < 0) {
                    return;
                }

                double newPrice = Double.parseDouble(
                    newPriceField.getText().trim()
                );

                if (!Double.isFinite(newPrice) || newPrice <= 0) {
                    JOptionPane.showMessageDialog(
                        frame,
                        "Enter a price greater than zero!"
                    );
                    return;
                }

                double oldPrice = prices[index];

                int confirm = JOptionPane.showConfirmDialog(
                    frame,
                    "Company: " + companies[index]
                    + "\nOld Price: " + money(oldPrice)
                    + "\nNew Price: " + money(newPrice)
                    + "\n\nConfirm price update?",
                    "Confirm Price Update",
                    JOptionPane.YES_NO_OPTION
                );

                if (confirm == JOptionPane.YES_OPTION) {
                    prices[index] = newPrice;

                    JOptionPane.showMessageDialog(
                        frame,
                        "Share Price Updated Successfully!"
                    );

                    showUpdateSharePrice();
                }

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(
                    frame,
                    "Please enter a valid numeric price!"
                );
            }
        });

        page.add(title);
        page.add(new JLabel(""));

        page.add(createLabel("Select Company:", 16));
        page.add(companyBox);

        page.add(currentPriceLabel);
        page.add(new JLabel(""));

        page.add(createLabel("Enter New Price:", 16));
        page.add(newPriceField);

        page.add(new JLabel(""));
        page.add(updateButton);

        setPage(page);
    }

    // Buy Shares
    static void showBuyShares() {
        JPanel page = new JPanel(new GridLayout(5, 2, 15, 20));
        page.setBackground(dark);
        page.setBorder(
            BorderFactory.createEmptyBorder(80, 100, 80, 100)
        );

        JLabel title = createLabel("Buy Shares", 28);

        JComboBox<String> companyBox = new JComboBox<>(companies);
        JTextField quantityField = new JTextField();

        styleInput(companyBox);
        styleInput(quantityField);

        JButton calculateButton = createButton("Calculate Amount");
        JButton buyButton = createButton("Confirm Purchase");

        JLabel amountLabel = createLabel("Total Amount: ₹0.00", 18);

        calculateButton.addActionListener(e -> {
            try {
                int quantity = Integer.parseInt(
                    quantityField.getText().trim()
                );

                if (quantity <= 0) {
                    throw new NumberFormatException();
                }

                int index = companyBox.getSelectedIndex();
                double amount = prices[index] * quantity;

                amountLabel.setText(
                    "Total Amount: " + money(amount)
                );

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(
                    frame,
                    "Please enter a valid positive quantity."
                );
            }
        });

        buyButton.addActionListener(e -> {
            try {
                int quantity = Integer.parseInt(
                    quantityField.getText().trim()
                );

                if (quantity <= 0) {
                    throw new NumberFormatException();
                }

                String company =
                    (String) companyBox.getSelectedItem();

                double price = getPrice(company);
                double total = price * quantity;

                if (total > balance) {
                    JOptionPane.showMessageDialog(
                        frame,
                        "Insufficient balance!"
                    );
                    return;
                }

                int confirm = JOptionPane.showConfirmDialog(
                    frame,
                    "Buy " + quantity + " shares of " + company
                    + " for " + money(total) + "?",
                    "Confirm Purchase",
                    JOptionPane.YES_NO_OPTION
                );

                if (confirm == JOptionPane.YES_OPTION) {
                    balance -= total;

                    Holding holding = portfolio.get(company);

                    if (holding == null) {
                        portfolio.put(
                            company,
                            new Holding(quantity, price)
                        );
                    } else {
                        double newTotal =
                            holding.getAveragePrice()
                            * holding.getQuantity() + total;

                        int newQuantity =
                            holding.getQuantity() + quantity;

                        holding.setQuantity(newQuantity);
                        holding.setAveragePrice(
                            newTotal / newQuantity
                        );
                    }

                    JOptionPane.showMessageDialog(
                        frame,
                        "Shares purchased successfully!"
                    );

                    showDashboard();
                }

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(
                    frame,
                    "Please enter a valid positive quantity."
                );
            }
        });

        page.add(title);
        page.add(new JLabel(""));
        page.add(createLabel("Select Company:", 16));
        page.add(companyBox);
        page.add(createLabel("Enter Quantity:", 16));
        page.add(quantityField);
        page.add(calculateButton);
        page.add(amountLabel);
        page.add(new JLabel(""));
        page.add(buyButton);

        setPage(page);
    }

    // Sell Shares
    static void showSellShares() {
        JPanel page = new JPanel(new GridLayout(6, 2, 15, 20));
        page.setBackground(dark);
        page.setBorder(
            BorderFactory.createEmptyBorder(70, 100, 70, 100)
        );

        JLabel title = createLabel("Sell Shares", 28);

        JComboBox<String> companyBox = new JComboBox<>();

        for (String company : portfolio.keySet()) {
            companyBox.addItem(company);
        }

        JTextField quantityField = new JTextField();
        styleInput(companyBox);
        styleInput(quantityField);

        JLabel amountLabel = createLabel("Sale Amount: ₹0.00", 18);

        JButton calculateButton = createButton("Calculate Amount");
        JButton sellButton = createButton("Confirm Sale");

        if (portfolio.isEmpty()) {
            companyBox.addItem("No shares available");
            companyBox.setEnabled(false);
            quantityField.setEnabled(false);
            calculateButton.setEnabled(false);
            sellButton.setEnabled(false);
        }

        calculateButton.addActionListener(e -> {
            try {
                int quantity = Integer.parseInt(
                    quantityField.getText().trim()
                );

                if (quantity <= 0) {
                    throw new NumberFormatException();
                }

                String company =
                    (String) companyBox.getSelectedItem();

                Holding holding = portfolio.get(company);

                if (holding == null ||
                    quantity > holding.getQuantity()) {

                    JOptionPane.showMessageDialog(
                        frame,
                        "You do not have enough shares!"
                    );
                    return;
                }

                double amount = getPrice(company) * quantity;

                amountLabel.setText(
                    "Sale Amount: " + money(amount)
                );

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(
                    frame,
                    "Please enter a valid positive quantity."
                );
            }
        });

        sellButton.addActionListener(e -> {
            try {
                int quantity = Integer.parseInt(
                    quantityField.getText().trim()
                );

                if (quantity <= 0) {
                    throw new NumberFormatException();
                }

                String company =
                    (String) companyBox.getSelectedItem();

                Holding holding = portfolio.get(company);

                if (holding == null ||
                    quantity > holding.getQuantity()) {

                    JOptionPane.showMessageDialog(
                        frame,
                        "You do not have enough shares!"
                    );
                    return;
                }

                double price = getPrice(company);
                double saleAmount = price * quantity;
                double costPrice =
                    holding.getAveragePrice() * quantity;

                int confirm = JOptionPane.showConfirmDialog(
                    frame,
                    "Sell " + quantity + " shares of " + company
                    + " for " + money(saleAmount) + "?",
                    "Confirm Sale",
                    JOptionPane.YES_NO_OPTION
                );

                if (confirm == JOptionPane.YES_OPTION) {
                    balance += saleAmount;

                    realizedProfitLoss +=
                        saleAmount - costPrice;

                    holding.setQuantity(
                        holding.getQuantity() - quantity
                    );

                    if (holding.getQuantity() == 0) {
                        portfolio.remove(company);
                    }

                    JOptionPane.showMessageDialog(
                        frame,
                        "Shares sold successfully!"
                    );

                    showDashboard();
                }

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(
                    frame,
                    "Please enter a valid positive quantity."
                );
            }
        });

        page.add(title);
        page.add(new JLabel(""));
        page.add(createLabel("Select Company:", 16));
        page.add(companyBox);
        page.add(createLabel("Enter Quantity:", 16));
        page.add(quantityField);
        page.add(calculateButton);
        page.add(amountLabel);
        page.add(new JLabel(""));
        page.add(sellButton);

        setPage(page);
    }

    // My Portfolio
    static void showPortfolio() {
        JPanel page = new JPanel(new BorderLayout(15, 15));
        page.setBackground(dark);
        page.setBorder(
            BorderFactory.createEmptyBorder(30, 30, 30, 30)
        );

        page.add(createLabel("My Portfolio", 28), BorderLayout.NORTH);

        String[] columns = {
            "Company", "Quantity", "Average Buy Price",
            "Investment", "Current Value"
        };

        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (String company : portfolio.keySet()) {
            Holding h = portfolio.get(company);

            model.addRow(new Object[] {
                company,
                h.getQuantity(),
                money(h.getAveragePrice()),
                money(h.getQuantity() * h.getAveragePrice()),
                money(h.getQuantity() * getPrice(company))
            });
        }

        JTable table = new JTable(model);
        styleTable(table);

        page.add(new JScrollPane(table), BorderLayout.CENTER);
        setPage(page);
    }

    // Profit & Loss
    static void showProfitLoss() {
        JPanel page = new JPanel(new BorderLayout(15, 15));
        page.setBackground(dark);
        page.setBorder(
            BorderFactory.createEmptyBorder(30, 30, 30, 30)
        );

        page.add(
            createLabel("Profit & Loss Report", 28),
            BorderLayout.NORTH
        );

        String[] columns = {
            "Company", "Investment", "Current Value",
            "Unrealized P/L"
        };

        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (String company : portfolio.keySet()) {
            Holding h = portfolio.get(company);

            double investment =
                h.getQuantity() * h.getAveragePrice();

            double currentValue =
                h.getQuantity() * getPrice(company);

            double profitLoss = currentValue - investment;

            model.addRow(new Object[] {
                company,
                money(investment),
                money(currentValue),
                money(profitLoss)
            });
        }

        JTable table = new JTable(model);
        styleTable(table);

        JPanel summary = new JPanel(new GridLayout(3, 1, 10, 10));
        summary.setBackground(dark);
        summary.setBorder(
            BorderFactory.createEmptyBorder(15, 5, 5, 5)
        );

        summary.add(createLabel(
            "Realized P/L: " + money(realizedProfitLoss), 18
        ));

        summary.add(createLabel(
            "Unrealized P/L: " + money(getUnrealizedProfitLoss()), 18
        ));

        summary.add(createLabel(
            "Total P/L: " + money(getTotalProfitLoss()), 20
        ));

        page.add(new JScrollPane(table), BorderLayout.CENTER);
        page.add(summary, BorderLayout.SOUTH);

        setPage(page);
    }

    // Styling
    static void styleInput(JComponent component) {
        component.setFont(new Font("Arial", Font.PLAIN, 16));
        component.setBackground(panelColor);
        component.setForeground(textColor);
    }

    static void styleTable(JTable table) {
        table.setRowHeight(35);
        table.setFont(new Font("Arial", Font.PLAIN, 14));
        table.setBackground(panelColor);
        table.setForeground(textColor);
        table.setGridColor(dark);
        table.setSelectionBackground(green);
        table.setSelectionForeground(Color.WHITE);

        table.getTableHeader().setBackground(sidebarColor);
        table.getTableHeader().setForeground(green);
        table.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 14)
        );

        table.setFillsViewportHeight(true);
    }

    // Calculation Methods
    static String money(double amount) {
        return String.format("₹%.2f", amount);
    }

    static double getPrice(String company) {
        for (int i = 0; i < companies.length; i++) {
            if (companies[i].equals(company)) {
                return prices[i];
            }
        }
        return 0;
    }

    static double getTotalInvestment() {
        double total = 0;

        for (Holding h : portfolio.values()) {
            total += h.getQuantity() * h.getAveragePrice();
        }

        return total;
    }

    static double getCurrentValue() {
        double total = 0;

        for (String company : portfolio.keySet()) {
            Holding h = portfolio.get(company);

            total += h.getQuantity() * getPrice(company);
        }

        return total;
    }

    static double getUnrealizedProfitLoss() {
        return getCurrentValue() - getTotalInvestment();
    }

    static double getTotalProfitLoss() {
        return realizedProfitLoss + getUnrealizedProfitLoss();
    }
}
