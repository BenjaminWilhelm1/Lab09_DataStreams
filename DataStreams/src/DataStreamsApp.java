import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class DataStreamsApp extends JFrame {
    private JTextArea originalTextArea;
    private JTextArea filteredTextArea;
    private JTextField searchField;
    private JButton searchButton;
    private File loadedFile;

    public DataStreamsApp() {
        setTitle("Data Stream Search");
        setSize(800, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Text areas with titled borders
        originalTextArea = new JTextArea();
        filteredTextArea = new JTextArea();
        originalTextArea.setEditable(false);
        filteredTextArea.setEditable(false);

        JScrollPane originalScroll = new JScrollPane(originalTextArea);
        JScrollPane filteredScroll = new JScrollPane(filteredTextArea);

        // Add titled borders for clarity
        originalScroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "Original File",
                TitledBorder.CENTER, TitledBorder.TOP));
        filteredScroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "Filtered Results",
                TitledBorder.CENTER, TitledBorder.TOP));

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                originalScroll, filteredScroll);
        splitPane.setDividerLocation(400);

        // Search field panel
        JPanel topPanel = new JPanel(new BorderLayout());
        searchField = new JTextField();
        topPanel.add(new JLabel("Search: "), BorderLayout.WEST);
        topPanel.add(searchField, BorderLayout.CENTER);

        // Buttons
        JPanel buttonPanel = new JPanel();
        JButton loadButton = new JButton("Load File");
        searchButton = new JButton("Search");
        JButton quitButton = new JButton("Quit");

        // Disable search button until file is loaded
        searchButton.setEnabled(false);

        buttonPanel.add(loadButton);
        buttonPanel.add(searchButton);
        buttonPanel.add(quitButton);

        add(topPanel, BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // Load file button action
        loadButton.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Select a text file to search");
            int result = chooser.showOpenDialog(this);
            if (result == JFileChooser.APPROVE_OPTION) {
                loadedFile = chooser.getSelectedFile();
                try (Stream<String> lines = Files.lines(loadedFile.toPath())) {
                    List<String> allLines = lines.collect(Collectors.toList());
                    originalTextArea.setText(String.join("\n", allLines));
                    filteredTextArea.setText("");
                    searchButton.setEnabled(true); // Enable search after file loads
                    JOptionPane.showMessageDialog(this,
                            "File loaded successfully: " + loadedFile.getName());
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(this,
                            "Error reading file: " + ex.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // Search button action
        searchButton.addActionListener(e -> {
            if (loadedFile == null) {
                JOptionPane.showMessageDialog(this,
                        "Please load a file first.",
                        "No File Loaded", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String query = searchField.getText();
            if (query.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Please enter a search string.",
                        "Empty Search", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try (Stream<String> lines = Files.lines(loadedFile.toPath())) {
                List<String> matches = lines
                        .filter(line -> line.toLowerCase().contains(query.toLowerCase()))
                        .collect(Collectors.toList());
                filteredTextArea.setText(String.join("\n", matches));

                // Show count of matches
                JOptionPane.showMessageDialog(this,
                        "Found " + matches.size() + " matching line(s).");
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this,
                        "Error filtering file: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Quit button action
        quitButton.addActionListener(e -> System.exit(0));

        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(DataStreamsApp::new);
    }
}