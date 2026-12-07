package qlsv;

import javax.swing.*;
import java.awt.*;

public class Main extends JFrame {
    public Main() {
        setTitle("PHAN MEM QUAN LY SINH VIEN");
        setSize(560, 380);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(12, 12));

        JLabel title = new JLabel("QUAN LY SINH VIEN", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 25));
        title.setBorder(BorderFactory.createEmptyBorder(22, 10, 12, 10));
        add(title, BorderLayout.NORTH);

        JPanel buttons = new JPanel(new GridLayout(3, 1, 12, 12));
        buttons.setBorder(BorderFactory.createEmptyBorder(10, 55, 20, 55));
        JButton student = new JButton("QUAN LY SINH VIEN");
        JButton subject = new JButton("QUAN LY MON HOC");
        JButton grade = new JButton("QUAN LY DIEM");
        student.addActionListener(e -> new StudentForm().setVisible(true));
        subject.addActionListener(e -> new SubjectForm().setVisible(true));
        grade.addActionListener(e -> new GradeForm().setVisible(true));
        buttons.add(student); buttons.add(subject); buttons.add(grade);
        add(buttons, BorderLayout.CENTER);
        JLabel footer = new JLabel("Java Swing - SQL Server", SwingConstants.CENTER);
        footer.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        add(footer, BorderLayout.SOUTH);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}
