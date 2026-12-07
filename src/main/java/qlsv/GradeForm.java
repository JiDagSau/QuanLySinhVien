package qlsv;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class GradeForm extends JFrame {
    private final JTextField maSV=new JTextField(8), maMH=new JTextField(8),
        quaTrinh=new JTextField(5), diemThi=new JTextField(5), tuKhoa=new JTextField(9);
    private final DefaultTableModel model=new DefaultTableModel(
        new String[]{"Mã SV","Mã môn","Điểm quá trình","Điểm thi","Điểm tổng kết"},0){
        public boolean isCellEditable(int r,int c){return false;}
    };
    private final JTable table=new JTable(model);

    public GradeForm(){
        setTitle("QUAN LY DIEM");setSize(850,500);setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        JPanel p=new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.setBorder(BorderFactory.createTitledBorder("Nhập điểm"));
        p.add(new JLabel("Mã SV"));p.add(maSV);p.add(new JLabel("Mã môn"));p.add(maMH);
        p.add(new JLabel("Điểm quá trình"));p.add(quaTrinh);p.add(new JLabel("Điểm thi"));p.add(diemThi);
        JButton luu=new JButton("Thêm / Cập nhật"),xoa=new JButton("Xóa");
        p.add(luu);p.add(xoa);
        JPanel search=new JPanel(new FlowLayout(FlowLayout.LEFT));
        search.add(new JLabel("Lọc theo mã SV"));search.add(tuKhoa);
        JButton tim=new JButton("Tìm"),tatCa=new JButton("Tất cả");
        search.add(tim);search.add(tatCa);
        JPanel north=new JPanel(new BorderLayout());north.add(p,BorderLayout.CENTER);north.add(search,BorderLayout.SOUTH);
        add(north,BorderLayout.NORTH);add(new JScrollPane(table),BorderLayout.CENTER);
        luu.addActionListener(e->save());xoa.addActionListener(e->delete());
        tim.addActionListener(e->load(tuKhoa.getText().trim()));tatCa.addActionListener(e->{tuKhoa.setText("");load("");});
        table.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting()&&table.getSelectedRow()>=0){
            int r=table.getSelectedRow();maSV.setText(model.getValueAt(r,0).toString());
            maMH.setText(model.getValueAt(r,1).toString());quaTrinh.setText(model.getValueAt(r,2).toString());
            diemThi.setText(model.getValueAt(r,3).toString());}});
        load("");
    }
    private void save(){
        String sv=maSV.getText().trim(),mh=maMH.getText().trim();
        if(sv.isEmpty()||mh.isEmpty()){msg("Nhập mã sinh viên và mã môn.");return;}
        String sql="IF EXISTS (SELECT 1 FROM Diem WHERE MaSV=? AND MaMH=?) " +
            "UPDATE Diem SET DiemQuaTrinh=?,DiemThi=? WHERE MaSV=? AND MaMH=? " +
            "ELSE INSERT INTO Diem(MaSV,MaMH,DiemQuaTrinh,DiemThi) VALUES(?,?,?,?)";
        try(Connection c=DB.getConnection();PreparedStatement ps=c.prepareStatement(sql)){
            double q=Double.parseDouble(quaTrinh.getText().trim());
            double t=Double.parseDouble(diemThi.getText().trim());
            if(q<0||q>10||t<0||t>10)throw new IllegalArgumentException("Điểm phải từ 0 đến 10.");
            ps.setString(1,sv);ps.setString(2,mh);
            ps.setDouble(3,q);ps.setDouble(4,t);ps.setString(5,sv);ps.setString(6,mh);
            ps.setString(7,sv);ps.setString(8,mh);ps.setDouble(9,q);ps.setDouble(10,t);
            ps.executeUpdate();load("");msg("Đã lưu điểm.");
        }catch(Exception ex){msg("Không lưu được điểm: "+ex.getMessage());}
    }
    private void delete(){
        String sql="DELETE FROM Diem WHERE MaSV=? AND MaMH=?";
        try(Connection c=DB.getConnection();PreparedStatement ps=c.prepareStatement(sql)){
            ps.setString(1,maSV.getText().trim());ps.setString(2,maMH.getText().trim());
            int n=ps.executeUpdate();load("");msg(n>0?"Đã xóa điểm.":"Không tìm thấy dòng điểm.");
        }catch(Exception ex){msg("Lỗi xóa điểm: "+ex.getMessage());}
    }
    private void load(String key){
        model.setRowCount(0);
        String sql="SELECT MaSV,MaMH,DiemQuaTrinh,DiemThi,DiemTongKet FROM Diem WHERE MaSV LIKE ? ORDER BY MaSV,MaMH";
        try(Connection c=DB.getConnection();PreparedStatement ps=c.prepareStatement(sql)){
            ps.setString(1,"%"+key+"%");
            try(ResultSet rs=ps.executeQuery()){while(rs.next())model.addRow(new Object[]{
                rs.getString(1),rs.getString(2),rs.getBigDecimal(3),rs.getBigDecimal(4),rs.getBigDecimal(5)});}
        }catch(Exception ex){msg("Lỗi tải điểm: "+ex.getMessage());}
    }
    private void msg(String s){JOptionPane.showMessageDialog(this,s);}
}
