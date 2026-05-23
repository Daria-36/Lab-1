package gui;

import model.Mission;
import parser.*;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.*;
import java.nio.file.Files;

public class MissionAnalyzerGUI extends JFrame {
    private JTextArea reportArea;
    private JLabel statusLabel;
    private JComboBox<String> formatComboBox;
    
    public MissionAnalyzerGUI() {
        setTitle("Анализатор миссий - Токийский магический колледж");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        
        initComponents();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        JPanel topPanel = new JPanel();
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JButton openButton = new JButton("Открыть файл миссии");
        openButton.setFont(new Font("Arial", Font.BOLD, 14));
        openButton.addActionListener(e -> openMissionFile());
        
        JButton saveButton = new JButton("Сохранить отчёт");
        saveButton.setFont(new Font("Arial", Font.PLAIN, 12));
        saveButton.addActionListener(e -> saveReport());
        
        JButton clearButton = new JButton("Очистить");
        clearButton.setFont(new Font("Arial", Font.PLAIN, 12));
        clearButton.addActionListener(e -> {
            reportArea.setText("");
            statusLabel.setText("Готов к работе");
        });
        
        formatComboBox = new JComboBox<>(new String[]{"Автоопределение", "TXT", "JSON", "XML"});
        formatComboBox.setFont(new Font("Arial", Font.PLAIN, 12));
        
        topPanel.add(openButton);
        topPanel.add(Box.createHorizontalStrut(10));
        topPanel.add(new JLabel("Формат:"));
        topPanel.add(formatComboBox);
        topPanel.add(Box.createHorizontalStrut(10));
        topPanel.add(saveButton);
        topPanel.add(Box.createHorizontalStrut(10));
        topPanel.add(clearButton);
        
        add(topPanel, BorderLayout.NORTH);
        
        reportArea = new JTextArea();
        reportArea.setEditable(false);
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        reportArea.setBackground(new Color(245, 245, 245));
        
        JScrollPane scrollPane = new JScrollPane(reportArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Отчёт о миссии"));
        add(scrollPane, BorderLayout.CENTER);
        
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        
        statusLabel = new JLabel("Готов к работе. Выберите файл миссии.");
        statusLabel.setFont(new Font("Arial", Font.ITALIC, 11));
        bottomPanel.add(statusLabel, BorderLayout.WEST);
        
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private void openMissionFile() {
        JFileChooser fileChooser = new JFileChooser(".");
        fileChooser.setDialogTitle("Выберите файл с данными о миссии");
        fileChooser.setFileFilter(new FileNameExtensionFilter(
            "Файлы миссий (TXT, JSON, XML)", "txt", "json", "xml"));
        
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            processFile(file);
        }
    }
    
    private void processFile(File file) {
        try {
            statusLabel.setText("Чтение файла: " + file.getName());
            
            String content = Files.readString(file.toPath());
            MissionParser parser = getParser(file.getName(), content);
            
            if (parser == null) {
                throw new Exception("Не удалось определить формат файла");
            }
            
            statusLabel.setText("Анализ данных миссии...");
            Mission mission = parser.parse(content);
            
            String report = mission.generateReport();
            reportArea.setText(report);
            
            statusLabel.setText(String.format(
                "Миссия %s (%s) | Участников: %d | Техник: %d",
                mission.getMissionId(),
                mission.getOutcome().getDisplayName(),
                mission.getSorcerers().size(),
                mission.getTechniques().size()
            ));
            
        } catch (Exception e) {
            statusLabel.setText("Ошибка: " + e.getMessage());
            reportArea.setText("Ошибка при обработке файла:\n" + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private MissionParser getParser(String fileName, String content) {
        String selectedFormat = (String) formatComboBox.getSelectedItem();
        
        if (!"Автоопределение".equals(selectedFormat)) {
            switch (selectedFormat) {
                case "TXT": return new TxtMissionParser();
                case "JSON": return new JsonMissionParser();
                case "XML": return new XmlMissionParser();
            }
        }
        
        String trimmed = content.trim();
        if (trimmed.startsWith("{") && trimmed.endsWith("}")) {
            return new JsonMissionParser();
        }
        if (trimmed.startsWith("<")) {
            return new XmlMissionParser();
        }
        if (fileName.toLowerCase().endsWith(".txt")) {
            return new TxtMissionParser();
        }
        
        return null;
    }
    
    private void saveReport() {
        if (reportArea.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Нет данных для сохранения. Сначала загрузите миссию.",
                "Предупреждение", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        JFileChooser fileChooser = new JFileChooser(".");
        fileChooser.setDialogTitle("Сохранить отчёт");
        fileChooser.setSelectedFile(new File("mission_report.txt"));
        
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                File file = fileChooser.getSelectedFile();
                Files.writeString(file.toPath(), reportArea.getText());
                statusLabel.setText("Отчёт сохранён в: " + file.getName());
                JOptionPane.showMessageDialog(this, 
                    "Отчёт успешно сохранён!", 
                    "Успех", 
                    JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException e) {
                statusLabel.setText("Ошибка сохранения: " + e.getMessage());
                JOptionPane.showMessageDialog(this, 
                    "Ошибка при сохранении: " + e.getMessage(),
                    "Ошибка", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}