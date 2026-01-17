import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

public class WeatherApp extends JFrame {
    private JTextField cityField;
    private JLabel tempLabel, descLabel, humidityLabel, windLabel, errorLabel;
    private JButton searchButton;
    private JPanel hourlyForecastPanel;
    private final String API_KEY = "da24e845c60da382bae420274e17f4c2"; // Replace with your OpenWeatherMap API key

    public WeatherApp() {
        setTitle("Global Weather App");
        setSize(500, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        
        // Create gradient background panel
        GradientPanel backgroundPanel = new GradientPanel();
        backgroundPanel.setLayout(new BorderLayout(10, 10));
        setContentPane(backgroundPanel);
        
        // Create title panel with glass effect
        JPanel titlePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                int w = getWidth();
                int h = getHeight();
                Color color1 = new Color(70, 130, 180, 200);
                Color color2 = new Color(100, 149, 237, 200);
                GradientPaint gp = new GradientPaint(0, 0, color1, w, h, color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
            }
        };
        titlePanel.setPreferredSize(new Dimension(500, 60));
        titlePanel.setOpaque(false);
        
        JLabel titleLabel = new JLabel("Global Weather App");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titlePanel.add(titleLabel);
        
        // Search Panel with glass effect
        JPanel searchPanel = new JPanel(new BorderLayout(10, 10)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                int w = getWidth();
                int h = getHeight();
                Color color1 = new Color(255, 255, 255, 180);
                Color color2 = new Color(240, 248, 255, 180);
                GradientPaint gp = new GradientPaint(0, 0, color1, w, h, color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
                g2d.setColor(new Color(70, 130, 180, 100));
                g2d.drawRoundRect(0, 0, w-1, h-1, 15, 15);
            }
        };
        searchPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        searchPanel.setOpaque(false);
        
        // Search instruction label
        JLabel searchLabel = new JLabel("Enter a city name to get weather information:");
        searchLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        searchLabel.setForeground(new Color(25, 25, 112));
        searchLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        // City input field with placeholder
        cityField = new JTextField("Enter city name...") {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() || getText().equals("Enter city name...")) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setColor(Color.GRAY);
                    g2.setFont(getFont().deriveFont(Font.ITALIC));
                    g2.drawString("Enter city name...", getInsets().left + 5, getHeight() / 2 + 5);
                    g2.dispose();
                }
            }
        };
        
        cityField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        cityField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(70, 130, 180), 2),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        cityField.setBackground(new Color(255, 255, 255, 200));
        
        // Add focus listener to handle placeholder text
        cityField.addFocusListener(new FocusListener() {
            @Override
            public void focusGained(FocusEvent e) {
                if (cityField.getText().equals("Enter city name...")) {
                    cityField.setText("");
                }
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                if (cityField.getText().isEmpty()) {
                    cityField.setText("Enter city name...");
                }
            }
        });
        
        // Search button with icon-like styling
        searchButton = new JButton("Search");
        styleButton(searchButton);
        
        // Create a panel for the search field and button
        JPanel searchFieldPanel = new JPanel(new BorderLayout(5, 0));
        searchFieldPanel.setOpaque(false);
        searchFieldPanel.add(cityField, BorderLayout.CENTER);
        searchFieldPanel.add(searchButton, BorderLayout.EAST);
        
        // Add components to search panel
        searchPanel.add(searchLabel, BorderLayout.NORTH);
        searchPanel.add(searchFieldPanel, BorderLayout.CENTER);
        
        // Weather Display Panel with glass effect
        JPanel weatherPanel = new JPanel(new GridLayout(4, 1, 10, 10)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                int w = getWidth();
                int h = getHeight();
                Color color1 = new Color(255, 255, 255, 180);
                Color color2 = new Color(240, 248, 255, 180);
                GradientPaint gp = new GradientPaint(0, 0, color1, w, h, color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
                g2d.setColor(new Color(70, 130, 180, 100));
                g2d.drawRoundRect(0, 0, w-1, h-1, 15, 15);
            }
        };
        weatherPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        weatherPanel.setOpaque(false);
        
        tempLabel = createStyledLabel("Temperature: --°C");
        descLabel = createStyledLabel("Conditions: --");
        humidityLabel = createStyledLabel("Humidity: --%");
        windLabel = createStyledLabel("Wind Speed: -- m/s");
        
        weatherPanel.add(tempLabel);
        weatherPanel.add(descLabel);
        weatherPanel.add(humidityLabel);
        weatherPanel.add(windLabel);
        
        // Hourly Forecast Panel
        JPanel forecastContainer = new JPanel(new BorderLayout());
        forecastContainer.setOpaque(false);
        
        JLabel forecastTitle = new JLabel("Hourly Forecast:");
        forecastTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        forecastTitle.setForeground(new Color(25, 25, 112));
        forecastTitle.setHorizontalAlignment(SwingConstants.CENTER);
        forecastTitle.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        hourlyForecastPanel = new JPanel(new GridLayout(1, 4, 10, 10));
        hourlyForecastPanel.setOpaque(false);
        hourlyForecastPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        
        // Add placeholder hourly forecast panels
        for (int i = 0; i < 4; i++) {
            JPanel hourPanel = createHourlyPanel("--:--", "--°C", "--");
            hourlyForecastPanel.add(hourPanel);
        }
        
        forecastContainer.add(forecastTitle, BorderLayout.NORTH);
        forecastContainer.add(hourlyForecastPanel, BorderLayout.CENTER);
        
        // Error Label with styling
        errorLabel = new JLabel(" ");
        errorLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        errorLabel.setForeground(new Color(220, 20, 60));
        errorLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        // Create a main content panel to hold weather and forecast panels
        JPanel mainContent = new JPanel();
        mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
        mainContent.setOpaque(false);
        mainContent.add(weatherPanel);
        mainContent.add(forecastContainer);
        
        // Add components to frame
        backgroundPanel.add(titlePanel, BorderLayout.NORTH);
        backgroundPanel.add(searchPanel, BorderLayout.NORTH);
        backgroundPanel.add(mainContent, BorderLayout.CENTER);
        backgroundPanel.add(errorLabel, BorderLayout.SOUTH);
        
        // Button action
        searchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                fetchWeatherData();
            }
        });
        
        // Enter key support
        cityField.addActionListener(e -> fetchWeatherData());
    }
    
    // Custom gradient panel for background
    private class GradientPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            int w = getWidth();
            int h = getHeight();
            Color color1 = new Color(135, 206, 250); // Light Sky Blue
            Color color2 = new Color(176, 224, 230); // Powder Blue
            Color color3 = new Color(240, 248, 255); // Alice Blue
            GradientPaint gp = new GradientPaint(0, 0, color1, w/2, h/2, color2);
            g2d.setPaint(gp);
            g2d.fillRect(0, 0, w, h);
            gp = new GradientPaint(w/2, h/2, color2, w, h, color3);
            g2d.setPaint(gp);
            g2d.fillRect(0, 0, w, h);
        }
    }
    
    private JPanel createHourlyPanel(String time, String temp, String condition) {
        JPanel panel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                int w = getWidth();
                int h = getHeight();
                Color color1 = new Color(255, 255, 255, 200);
                Color color2 = new Color(240, 248, 255, 200);
                GradientPaint gp = new GradientPaint(0, 0, color1, w, h, color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
                g2d.setColor(new Color(70, 130, 180, 100));
                g2d.drawRoundRect(0, 0, w-1, h-1, 15, 15);
            }
        };
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setOpaque(false);
        
        JLabel timeLabel = new JLabel(time);
        timeLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        timeLabel.setForeground(new Color(25, 25, 112));
        timeLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        JLabel tempLabel = new JLabel(temp);
        tempLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        tempLabel.setForeground(new Color(70, 130, 180));
        tempLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        JLabel conditionLabel = new JLabel(condition);
        conditionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        conditionLabel.setForeground(new Color(70, 130, 180));
        conditionLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        panel.add(timeLabel, BorderLayout.NORTH);
        panel.add(tempLabel, BorderLayout.CENTER);
        panel.add(conditionLabel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        label.setForeground(new Color(25, 25, 112));
        label.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        label.setOpaque(true);
        label.setBackground(new Color(255, 255, 255, 180));
        label.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(70, 130, 180, 100), 1),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        return label;
    }
    
    private void styleButton(JButton button) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(new Color(70, 130, 180));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Add hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(100, 149, 237));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(70, 130, 180));
            }
        });
    }

    private void fetchWeatherData() {
        String city = cityField.getText().trim();
        if (city.isEmpty() || city.equals("Enter city name...")) {
            errorLabel.setText("Please enter a city name");
            return;
        }
        
        errorLabel.setText("Fetching weather data...");
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        
        // Run network operation in background thread
        new Thread(() -> {
            try {
                String encodedCity = URLEncoder.encode(city, "UTF-8");
                
                // Fetch current weather
                String currentWeatherUrl = String.format(
                    "https://api.openweathermap.org/data/2.5/weather?q=%s&appid=%s&units=metric&mode=xml",
                    encodedCity, API_KEY
                );
                
                URL url = new URL(currentWeatherUrl);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                
                if (conn.getResponseCode() == 200) {
                    DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
                    DocumentBuilder builder = factory.newDocumentBuilder();
                    Document document = builder.parse(conn.getInputStream());
                    document.getDocumentElement().normalize();
                    
                    // Parse XML data
                    NodeList tempNodes = document.getElementsByTagName("temperature");
                    NodeList weatherNodes = document.getElementsByTagName("weather");
                    NodeList humidityNodes = document.getElementsByTagName("humidity");
                    NodeList windNodes = document.getElementsByTagName("speed");
                    
                    String temp = tempNodes.item(0).getAttributes().getNamedItem("value").getNodeValue();
                    String description = weatherNodes.item(0).getAttributes().getNamedItem("value").getNodeValue();
                    String humidity = humidityNodes.item(0).getAttributes().getNamedItem("value").getNodeValue();
                    String windSpeed = windNodes.item(0).getAttributes().getNamedItem("value").getNodeValue();
                    
                    SwingUtilities.invokeLater(() -> {
                        tempLabel.setText("Temperature: " + temp + "°C");
                        descLabel.setText("Conditions: " + description);
                        humidityLabel.setText("Humidity: " + humidity + "%");
                        windLabel.setText("Wind Speed: " + windSpeed + " m/s");
                        errorLabel.setText(" ");
                    });
                    
                    // Now fetch forecast data
                    fetchForecastData(encodedCity);
                } else {
                    SwingUtilities.invokeLater(() -> {
                        errorLabel.setText("City not found. Please check spelling.");
                        resetWeatherDisplay();
                    });
                }
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    errorLabel.setText("Error: " + ex.getMessage());
                    resetWeatherDisplay();
                });
            } finally {
                SwingUtilities.invokeLater(() -> 
                    setCursor(Cursor.getDefaultCursor())
                );
            }
        }).start();
    }
    
    private void fetchForecastData(String encodedCity) {
        try {
            String forecastUrl = String.format(
                "https://api.openweathermap.org/data/2.5/forecast?q=%s&appid=%s&units=metric&mode=xml",
                encodedCity, API_KEY
            );
            
            URL url = new URL(forecastUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            
            if (conn.getResponseCode() == 200) {
                DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
                DocumentBuilder builder = factory.newDocumentBuilder();
                Document document = builder.parse(conn.getInputStream());
                document.getDocumentElement().normalize();
                
                // Parse forecast data
                NodeList timeNodes = document.getElementsByTagName("time");
                
                // Get next 4 forecast periods (3-hour intervals)
                String[] times = new String[4];
                String[] temps = new String[4];
                String[] conditions = new String[4];
                
                for (int i = 0; i < 4 && i < timeNodes.getLength(); i++) {
                    Element timeElement = (Element) timeNodes.item(i);
                    
                    // Extract time (from attribute)
                    String fromTime = timeElement.getAttribute("from");
                    // Format time to show only hour
                    String hour = fromTime.split("T")[1].substring(0, 5);
                    times[i] = hour;
                    
                    // Extract temperature
                    NodeList tempNodes = timeElement.getElementsByTagName("temperature");
                    if (tempNodes.getLength() > 0) {
                        String temp = tempNodes.item(0).getAttributes().getNamedItem("value").getNodeValue();
                        temps[i] = temp + "°C";
                    }
                    
                    // Extract condition
                    NodeList symbolNodes = timeElement.getElementsByTagName("symbol");
                    if (symbolNodes.getLength() > 0) {
                        String condition = symbolNodes.item(0).getAttributes().getNamedItem("name").getNodeValue();
                        conditions[i] = condition;
                    }
                }
                
                // Update UI with forecast data
                SwingUtilities.invokeLater(() -> {
                    hourlyForecastPanel.removeAll();
                    for (int i = 0; i < 4; i++) {
                        JPanel hourPanel = createHourlyPanel(times[i], temps[i], conditions[i]);
                        hourlyForecastPanel.add(hourPanel);
                    }
                    hourlyForecastPanel.revalidate();
                    hourlyForecastPanel.repaint();
                });
            }
        } catch (Exception ex) {
            SwingUtilities.invokeLater(() -> {
                errorLabel.setText("Error fetching forecast: " + ex.getMessage());
            });
        }
    }

    private void resetWeatherDisplay() {
        tempLabel.setText("Temperature: --°C");
        descLabel.setText("Conditions: --");
        humidityLabel.setText("Humidity: --%");
        windLabel.setText("Wind Speed: -- m/s");
        
        // Reset hourly forecast
        hourlyForecastPanel.removeAll();
        for (int i = 0; i < 4; i++) {
            JPanel hourPanel = createHourlyPanel("--:--", "--°C", "--");
            hourlyForecastPanel.add(hourPanel);
        }
        hourlyForecastPanel.revalidate();
        hourlyForecastPanel.repaint();
    }

    public static void main(String[] args) {
        // Set look and feel to system default
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> {
            WeatherApp app = new WeatherApp();
            app.setVisible(true);
            app.setLocationRelativeTo(null); // Center on screen
        });
    }
}