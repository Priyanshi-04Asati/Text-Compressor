import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.zip.GZIPOutputStream;

public class FileCompressionGUI extends JFrame {
    private JTextArea inputTextArea;
    private JButton compressButton, uploadButton;
    private JLabel initialSizeLabel, compressedSizeLabel;
    private JFileChooser fileChooser;
    private String fileText = "";

    public FileCompressionGUI() {
        // Set up the frame
        setTitle("Text Compression Size Calculator");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new FlowLayout());

        // Text area for user input
        inputTextArea = new JTextArea(8, 30);
        JScrollPane scrollPane = new JScrollPane(inputTextArea);
        add(scrollPane);

        // Button to trigger compression
        compressButton = new JButton("Compress Text");
        add(compressButton);

        // Button to upload file
        uploadButton = new JButton("Upload .txt File");
        add(uploadButton);

        // Labels to show file sizes
        initialSizeLabel = new JLabel("Initial Size: 0 bytes");
        add(initialSizeLabel);

        compressedSizeLabel = new JLabel("Compressed Size: 0 bytes");
        add(compressedSizeLabel);

        // File chooser for selecting .txt file
        fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Text Files", "txt"));

        // Button action listeners
        compressButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                compressText();
            }
        });

        uploadButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                uploadFile();
            }
        });
    }

    // Method to compress text from the JTextArea or the uploaded file
    private void compressText() {
        // If text was uploaded, use it, otherwise, get from text area
        String textToCompress = fileText.isEmpty() ? inputTextArea.getText() : fileText;

        if (textToCompress.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter or upload some text to compress.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            // Calculate the initial size of the text
            long initialSize = textToCompress.getBytes().length;
            initialSizeLabel.setText("Initial Size: " + initialSize + " bytes");

            // Create a temporary file to store the compressed text
            File compressedFile = new File("compressed_text.gz");

            try (FileOutputStream fileOutputStream = new FileOutputStream(compressedFile);
                 GZIPOutputStream gzipOutputStream = new GZIPOutputStream(fileOutputStream)) {

                // Write the text to the GZIP output stream
                gzipOutputStream.write(textToCompress.getBytes());
            }

            // Get the compressed file size
            long compressedSize = compressedFile.length();
            compressedSizeLabel.setText("Compressed Size: " + compressedSize + " bytes");

        } catch (IOException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error during compression.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Method to handle file upload
    private void uploadFile() {
        int returnValue = fileChooser.showOpenDialog(this);
        if (returnValue == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();

            // Read the .txt file content
            if (selectedFile.getName().endsWith(".txt")) {
                try (BufferedReader reader = new BufferedReader(new FileReader(selectedFile))) {
                    StringBuilder fileContent = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        fileContent.append(line).append("\n");
                    }
                    fileText = fileContent.toString();
                    inputTextArea.setText(fileText);  // Optional: display the file content in the text area
                } catch (IOException ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(this, "Error reading the file.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please upload a .txt file.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static void main(String[] args) {
        // Create the frame and set it visible
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                FileCompressionGUI gui = new FileCompressionGUI();
                gui.setVisible(true);
            }
        });
    }
}
