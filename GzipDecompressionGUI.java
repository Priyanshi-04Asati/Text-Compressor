import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.zip.GZIPInputStream;

public class GzipDecompressionGUI extends JFrame {
    private JTextArea inputTextArea;
    private JButton decompressButton, uploadButton, downloadButton;
    private JLabel decompressedSizeLabel;
    private JFileChooser fileChooser;
    private String fileText = "";

    public GzipDecompressionGUI() {
        // Set up the frame
        setTitle("GZIP Decompression");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new FlowLayout());

        // Text area for displaying decompressed content
        inputTextArea = new JTextArea(8, 30);
        JScrollPane scrollPane = new JScrollPane(inputTextArea);
        add(scrollPane);

        // Button to trigger decompression
        decompressButton = new JButton("Decompress GZIP File");
        add(decompressButton);

        // Button to upload .gz file
        uploadButton = new JButton("Upload .gz File");
        add(uploadButton);

        // Button to save decompressed text as a .txt file
        downloadButton = new JButton("Download Decompressed Text");
        add(downloadButton);

        // Label to show decompressed file size
        decompressedSizeLabel = new JLabel("Decompressed Size: 0 bytes");
        add(decompressedSizeLabel);

        // File chooser for selecting .gz file
        fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("GZIP Files", "gz"));

        // Button action listeners
        decompressButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                decompressGzipFile();
            }
        });

        uploadButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                uploadFile();
            }
        });

        downloadButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                downloadDecompressedText();
            }
        });
    }

    // Method to handle GZIP file decompression
    private void decompressGzipFile() {
        if (fileText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please upload a .gz file to decompress.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            // Display the decompressed text in the text area
            inputTextArea.setText(fileText);

            // Calculate the decompressed size
            long decompressedSize = fileText.getBytes().length;
            decompressedSizeLabel.setText("Decompressed Size: " + decompressedSize + " bytes");

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error during decompression.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Method to handle file upload and decompression
    private void uploadFile() {
        int returnValue = fileChooser.showOpenDialog(this);
        if (returnValue == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();

            // Read and decompress the .gz file
            if (selectedFile.getName().endsWith(".gz")) {
                try (FileInputStream fileInputStream = new FileInputStream(selectedFile);
                     GZIPInputStream gzipInputStream = new GZIPInputStream(fileInputStream);
                     BufferedReader reader = new BufferedReader(new InputStreamReader(gzipInputStream))) {

                    StringBuilder fileContent = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        fileContent.append(line).append("\n");
                    }
                    fileText = fileContent.toString();
                    inputTextArea.setText(fileText);  // Display the decompressed content in the text area

                } catch (IOException ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(this, "Error reading the .gz file.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please upload a valid .gz file.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // Method to save the decompressed text as a .txt file
    private void downloadDecompressedText() {
        if (fileText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No decompressed content to save.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Show a save file dialog
        JFileChooser saveChooser = new JFileChooser();
        saveChooser.setSelectedFile(new File("decompressed_text.txt"));
        int returnValue = saveChooser.showSaveDialog(this);
        if (returnValue == JFileChooser.APPROVE_OPTION) {
            File saveFile = saveChooser.getSelectedFile();

            // Write the decompressed content to the selected file
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(saveFile))) {
                writer.write(fileText);
                JOptionPane.showMessageDialog(this, "File saved successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error saving the file.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static void main(String[] args) {
        // Create the frame and set it visible
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                GzipDecompressionGUI gui = new GzipDecompressionGUI();
                gui.setVisible(true);
            }
        });
    }
}
