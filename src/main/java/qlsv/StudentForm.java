package qlsv;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class StudentForm extends JFrame {
    private final JTextField ma = new JTextField(10);
    private final JTextField ten = new JTextField(16);
    private final JTextField ngaySinh = new JTextField(10);
    private final JComboBox<String> gioiTinh = new JComboBox<>(new String[]{"Nam", "Nữ", "Khác"});
    private final JTextField email = new JTextField(16);
    private final JTextField sdt = new JTextField(12);
    private final JTextField maLop = new JTextField(10);
    private final JTextField tuKhoa = new JTextField(12);
    private final DefaultTableModel model = new DefaultTableModel(
        new String[]{"Mã SV","Họ tên","Ngày sinh","Giới tính","Email","SĐT","Mã lớp"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);

    public StudentForm() {
        setTitle("QUAN LY SINH VIEN");
        setSize(1050, 620); setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel fields = new JPanel(new GridLayout(4, 4, 7, 7));
        fields.setBorder(BorderFactory.createTitledBorder("Thông tin sinh viên"));
        addField(fields, "Mã sinh viên", ma);
        addField(fields, "Họ và tên", ten);
        addField(fields, "Ngày sinh (yyyy-mm-dd)", ngaySinh);
        addField(fields, "Giới tính", gioiTinh);
        addField(fields, "Email", email);
        addField(fields, "Số điện thoại", sdt);
        addField(fields, "Mã lớp", maLop);

        JButton them = new JButton("Thêm");
        JButton sua = new JButton("Sửa");
        JButton xoa = new JButton("Xóa");
        JButton lamMoi = new JButton("Làm mới");
        fields.add(them); fields.add(sua); fields.add(xoa); fields.add(lamMoi);

        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT));
        search.add(new JLabel("Tìm mã hoặc tên:"));
        search.add(tuKhoa);
        JButton tim = new JButton("Tìm kiếm");
        JButton tatCa = new JButton("Hiển thị tất cả");
        search.add(tim); search.add(tatCa);

        JPanel north = new JPanel(new BorderLayout(5,5));
        north.add(fields, BorderLayout.CENTER);
        north.add(search, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        them.addActionListener(e -> insertStudent());
        sua.addActionListener(e -> updateStudent());
        xoa.addActionListener(e -> deleteStudent());
        lamMoi.addActionListener(e -> clearForm());
        tim.addActionListener(e -> loadStudents(tuKhoa.getText().trim()));
        tatCa.addActionListener(e -> { tuKhoa.setText(""); loadStudents(""); });

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int r = table.getSelectedRow();
                ma.setText(value(r,0)); ten.setText(value(r,1));
                ngaySinh.setText(value(r,2)); gioiTinh.setSelectedItem(value(r,3));
                email.setText(value(r,4)); sdt.setText(value(r,5)); maLop.setText(value(r,6));
            }
        });
        loadStudents("");
    }

    private void addField(JPanel p, String label, JComponent input) {
        p.add(new JLabel(label)); p.add(input);
    }
    private String value(int r, int c) {
        Object v = model.getValueAt(r,c); return v == null ? "" : v.toString();
    }
    private Date parseDate(String s) throws Exception {
        return s.isEmpty() ? null : Date.valueOf(s);
    }
    private boolean validateForm() {
        if (ma.getText().trim().isEmpty() || ten.getText().trim().isEmpty()
                || maLop.getText().trim().isEmpty()) {
            message("Mã sinh viên, họ tên và mã lớp không được để trống."); return false;
        }
        return true;
    }
    private void insertStudent() {
        if (!validateForm()) return;
        String sql = "INSERT INTO SinhVien(MaSV,HoTen,NgaySinh,GioiTinh,Email,SoDienThoai,MaLop) VALUES(?,?,?,?,?,?,?)";
        try (Connection c=DB.getConnection(); PreparedStatement ps=c.prepareStatement(sql)) {
            ps.setString(1,ma.getText().trim()); ps.setString(2,ten.getText().trim());
            ps.setDate(3,parseDate(ngaySinh.getText().trim()));
            ps.setString(4,(String)gioiTinh.getSelectedItem());
            ps.setString(5,email.getText().trim()); ps.setString(6,sdt.getText().trim());
            ps.setString(7,maLop.getText().trim());
            ps.executeUpdate(); loadStudents(""); clearForm(); message("Thêm sinh viên thành công.");
        } catch(Exception ex) { message("Không thêm được sinh viên: "+ex.getMessage()); }
    }
    private void updateStudent() {
        if (ma.getText().trim().isEmpty()) { message("Hãy chọn hoặc nhập mã sinh viên cần sửa."); return; }
        String sql = "UPDATE SinhVien SET HoTen=?,NgaySinh=?,GioiTinh=?,Email=?,SoDienThoai=?,MaLop=? WHERE MaSV=?";
        try (Connection c=DB.getConnection(); PreparedStatement ps=c.prepareStatement(sql)) {
            ps.setString(1,ten.getText().trim()); ps.setDate(2,parseDate(ngaySinh.getText().trim()));
            ps.setString(3,(String)gioiTinh.getSelectedItem()); ps.setString(4,email.getText().trim());
            ps.setString(5,sdt.getText().trim()); ps.setString(6,maLop.getText().trim());
            ps.setString(7,ma.getText().trim());
            int n=ps.executeUpdate(); loadStudents("");
            message(n>0 ? "Cập nhật thành công." : "Không tìm thấy mã sinh viên.");
        } catch(Exception ex) { message("Không sửa được: "+ex.getMessage()); }
    }
    private void deleteStudent() {
        if (ma.getText().trim().isEmpty()) { message("Hãy chọn sinh viên cần xóa."); return; }
        if (JOptionPane.showConfirmDialog(this,"Bạn chắc chắn muốn xóa sinh viên này?",
                "Xác nhận",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION) return;
        try (Connection c=DB.getConnection(); PreparedStatement ps=c.prepareStatement("DELETE FROM SinhVien WHERE MaSV=?")) {
            ps.setString(1,ma.getText().trim()); int n=ps.executeUpdate();
            loadStudents(""); clearForm();
            message(n>0 ? "Đã xóa sinh viên." : "Không tìm thấy mã sinh viên.");
        } catch(Exception ex) { message("Không xóa được. Hãy xóa điểm của sinh viên trước nếu đã có điểm. Chi tiết: "+ex.getMessage()); }
    }
    private void loadStudents(String key) {
        model.setRowCount(0);
        String sql="SELECT MaSV,HoTen,NgaySinh,GioiTinh,Email,SoDienThoai,MaLop FROM SinhVien " +
                   "WHERE MaSV LIKE ? OR HoTen LIKE ? ORDER BY MaSV";
        try(Connection c=DB.getConnection(); PreparedStatement ps=c.prepareStatement(sql)) {
            ps.setString(1,"%"+key+"%"); ps.setString(2,"%"+key+"%");
            try(ResultSet rs=ps.executeQuery()) {
                while(rs.next()) model.addRow(new Object[]{rs.getString("MaSV"),rs.getString("HoTen"),
                    rs.getDate("NgaySinh"),rs.getString("GioiTinh"),rs.getString("Email"),
                    rs.getString("SoDienThoai"),rs.getString("MaLop")});
            }
        } catch(Exception ex) { message("Lỗi tải dữ liệu: "+ex.getMessage()); }
    }
    private void clearForm() {
        ma.setText(""); ten.setText(""); ngaySinh.setText(""); gioiTinh.setSelectedIndex(0);
        email.setText(""); sdt.setText(""); maLop.setText(""); table.clearSelection();
    }
    private void message(String s) { JOptionPane.showMessageDialog(this,s); }
}
