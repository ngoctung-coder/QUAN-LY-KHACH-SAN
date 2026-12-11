package hms.ui;

import javax.swing.*;
import java.awt.*;
import java.io.FileWriter;
import java.nio.charset.StandardCharsets;

public class PrintPreviewDialog extends JDialog {
    public PrintPreviewDialog(Window owner, String title, String htmlContent) {
        super(owner, title, ModalityType.APPLICATION_MODAL);
        setSize(620, 520);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(8, 8));

        JEditorPane pane = new JEditorPane("text/html; charset=UTF-8", htmlContent);
        pane.setEditable(false);
        add(new JScrollPane(pane), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnIn = new JButton("In (Print)");
        JButton btnXuat = new JButton("Xuất file .html");
        JButton btnDong = new JButton("Đóng");

        btnIn.addActionListener(e -> {
            try {
                pane.print();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Lỗi in: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnXuat.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            fc.setSelectedFile(new java.io.File("phieu_in.html"));
            if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                try (FileWriter fw = new FileWriter(fc.getSelectedFile(), StandardCharsets.UTF_8)) {
                    fw.write(htmlContent);
                    JOptionPane.showMessageDialog(this, "Đã xuất file thành công!");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Lỗi xuất file: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnDong.addActionListener(e -> dispose());
        btnPanel.add(btnIn);
        btnPanel.add(btnXuat);
        btnPanel.add(btnDong);
        add(btnPanel, BorderLayout.SOUTH);
    }
}
