import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class StockTradingApp extends JFrame {
    private Map<String, Double> stockPrices = new HashMap<>();
    private Map<String, Integer> portfolio = new HashMap<>();
    private JTextArea outputArea;

    public StockTradingApp() {
        setTitle("Stock Trading Platform");
        setSize(600, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Initialize stocks
        stockPrices.put("AAPL", 150.0);
        stockPrices.put("GOOGL", 2800.0);
        stockPrices.put("AMZN", 3400.0);

        // Output Area
        outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 16));
        outputArea.setMargin(new Insets(10, 10, 10, 10));
        JScrollPane scrollPane = new JScrollPane(outputArea);
        add(scrollPane, BorderLayout.CENTER);

        // Buttons Panel
        JPanel buttonPanel = new JPanel(new GridLayout(2, 3, 10, 10));
        JButton viewMarketBtn = new JButton("View Market Data");
        JButton buyStockBtn = new JButton("Buy Stock");
        JButton sellStockBtn = new JButton("Sell Stock");
        JButton viewPortfolioBtn = new JButton("View Portfolio");
        JButton refreshPricesBtn = new JButton("Refresh Prices");
        JButton clearBtn = new JButton("Clear");

        buttonPanel.add(viewMarketBtn);
        buttonPanel.add(buyStockBtn);
        buttonPanel.add(sellStockBtn);
        buttonPanel.add(viewPortfolioBtn);
        buttonPanel.add(refreshPricesBtn);
        buttonPanel.add(clearBtn);

        add(buttonPanel, BorderLayout.NORTH);

        // Button Actions
        viewMarketBtn.addActionListener(e -> displayMarketData());
        buyStockBtn.addActionListener(e -> buyStockDialog());
        sellStockBtn.addActionListener(e -> sellStockDialog());
        viewPortfolioBtn.addActionListener(e -> displayPortfolio());
        refreshPricesBtn.addActionListener(e -> refreshPrices());
        clearBtn.addActionListener(e -> outputArea.setText(""));

        setVisible(true);
    }

    // Display current stock prices
    private void displayMarketData() {
        StringBuilder sb = new StringBuilder("Market Data:\n");
        for (String stock : stockPrices.keySet()) {
            sb.append(stock).append(": $").append(String.format("%.2f", stockPrices.get(stock))).append("\n");
        }
        outputArea.setText(sb.toString());
    }

    // Buy stock
    private void buyStockDialog() {
        String[] stocks = stockPrices.keySet().toArray(new String[0]);
        JComboBox<String> stockBox = new JComboBox<>(stocks);
        JTextField qtyField = new JTextField();

        JPanel panel = new JPanel(new GridLayout(2, 2));
        panel.add(new JLabel("Select Stock:"));
        panel.add(stockBox);
        panel.add(new JLabel("Quantity:"));
        panel.add(qtyField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Buy Stock", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            try {
                String stock = (String) stockBox.getSelectedItem();
                int qty = Integer.parseInt(qtyField.getText());
                if (qty <= 0) throw new NumberFormatException();

                portfolio.put(stock, portfolio.getOrDefault(stock, 0) + qty);
                double cost = qty * stockPrices.get(stock);
                outputArea.setText("Bought " + qty + " shares of " + stock + " for $" + String.format("%.2f", cost));
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Enter a valid quantity.");
            }
        }
    }

    // Sell stock
    private void sellStockDialog() {
        if (portfolio.isEmpty()) {
            outputArea.setText("You have no stocks to sell.");
            return;
        }

        String[] ownedStocks = portfolio.keySet().toArray(new String[0]);
        JComboBox<String> stockBox = new JComboBox<>(ownedStocks);
        JTextField qtyField = new JTextField();

        JPanel panel = new JPanel(new GridLayout(2, 2));
        panel.add(new JLabel("Select Stock:"));
        panel.add(stockBox);
        panel.add(new JLabel("Quantity:"));
        panel.add(qtyField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Sell Stock", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            try {
                String stock = (String) stockBox.getSelectedItem();
                int qty = Integer.parseInt(qtyField.getText());
                int ownedQty = portfolio.getOrDefault(stock, 0);

                if (qty <= 0 || qty > ownedQty) {
                    JOptionPane.showMessageDialog(this, "Invalid quantity.");
                    return;
                }

                portfolio.put(stock, ownedQty - qty);
                if (portfolio.get(stock) == 0) portfolio.remove(stock);

                double revenue = qty * stockPrices.get(stock);
                outputArea.setText("Sold " + qty + " shares of " + stock + " for $" + String.format("%.2f", revenue));
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Enter a valid quantity.");
            }
        }
    }

    // Show portfolio summary
    private void displayPortfolio() {
        if (portfolio.isEmpty()) {
            outputArea.setText("Your portfolio is empty.");
            return;
        }

        StringBuilder sb = new StringBuilder("Portfolio:\n");
        double totalValue = 0;
        for (String stock : portfolio.keySet()) {
            int qty = portfolio.get(stock);
            double value = qty * stockPrices.get(stock);
            totalValue += value;
            sb.append(stock).append(": ").append(qty).append(" shares ($").append(String.format("%.2f", value)).append(")\n");
        }
        sb.append("Total Portfolio Value: $").append(String.format("%.2f", totalValue));
        outputArea.setText(sb.toString());
    }

    // Simulate price change
    private void refreshPrices() {
        Random rand = new Random();
        for (String stock : stockPrices.keySet()) {
            double oldPrice = stockPrices.get(stock);
            double change = (rand.nextDouble() * 10) - 5; // -5% to +5%
            double newPrice = oldPrice + (oldPrice * change / 100);
            stockPrices.put(stock, newPrice);
        }
        outputArea.setText("Stock prices updated!");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StockTradingApp());
    }
}
