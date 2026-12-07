package qlsv;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class SubjectForm extends JFrame {
    private final JTextField ma=new JTextField(9), ten=new JTextField(18), tinChi=new JTextField(5);
    private final DefaultTableModel model=new DefaultTableModel(new String[]{"Mã môn","Tên môn","Số tín chỉ"},0) {
        public boolean isCellEditable(int r,int c){return false;}
    };
    private final JTable table=new JTable(model);

    public SubjectForm() {
        setTitle("QUAN LY MON HOC"); setSize(800,480); setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        JPanel form=new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.setBorder(BorderFactory.createTitledBorder("Thông tin môn học"));
        form.add(new JLabel("Mã môn")); form.add(ma);
        form.add(new JLabel("Tên môn")); form.add(ten);
        form.add(new JLabel("Số tín chỉ")); form.add(tinChi);
        JButton them=new JButton("Thêm"), sua=new JButton("Sửa"), xoa=new JButton("Xóa"), moi=new JButton("Làm mới");
        form.add(them);form.add(sua);form.add(xoa);form.add(moi);
        add(form,BorderLayout.NORTH); add(new JScrollPane(table),BorderLayout.CENTER);
        them.addActionListener(e->save(true)); sua.addActionListener(e->save(false));
        xoa.addActionListener(e->delete()); moi.addActionListener(e->clear());
        table.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting()&&table.getSelectedRow()>=0){
            int r=table.getSelectedRow(); ma.setText(model.getValueAt(r,0).toString());
            ten.setText(model.getValueAt(r,1).toString());tinChi.setText(model.getValueAt(r,2).toString());}});
        load();
    }
    private void save(boolean insert) {
        if(ma.getText().trim().isEmpty()||ten.getText().trim().isEmpty()){msg("Nhập mã môn và tên môn.");return;}
        String sql=insert?"INSERT INTO MonHoc(MaMH,TenMH,SoTinChi) VALUES(?,?,?)":
            "UPDATE MonHoc SET TenMH=?,SoTinChi=? WHERE MaMH=?";
        try(Connection c=DB.getConnection();PreparedStatement ps=c.prepareStatement(sql)){
            int tc=Integer.parseInt(tinChi.getText().trim());
            if(tc<=0)throw new IllegalArgumentException("Số tín chỉ phải lớn hơn 0.");
            if(insert){ps.setString(1,ma.getText().trim());ps.setString(2,ten.getText().trim());ps.setInt(3,tc);}
            else{ps.setString(1,ten.getText().trim());ps.setInt(2,tc);ps.setString(3,ma.getText().trim());}
            int n=ps.executeUpdate();load();msg(n>0?"Đã lưu môn học.":"Không tìm thấy môn học.");
        }catch(Exception ex){msg("Lỗi: "+ex.getMessage());}
    }
    private void delete(){
        if(ma.getText().trim().isEmpty()){msg("Chọn môn học cần xóa.");return;}
        try(Connection c=DB.getConnection();PreparedStatement ps=c.prepareStatement("DELETE FROM MonHoc WHERE MaMH=?")){
            ps.setString(1,ma.getText().trim());ps.executeUpdate();load();clear();
        }catch(Exception ex){msg("Không xóa được. Môn học có thể đã phát sinh điểm.");}
    }
    private void load(){
        model.setRowCount(0);
        try(Connection c=DB.getConnection();Statement st=c.createStatement();
            ResultSet rs=st.executeQuery("SELECT MaMH,TenMH,SoTinChi FROM MonHoc ORDER BY MaMH")){
            while(rs.next())model.addRow(new Object[]{rs.getString(1),rs.getString(2),rs.getInt(3)});
        }catch(Exception ex){msg("Lỗi tải dữ liệu: "+ex.getMessage());}
    }
    private void clear(){ma.setText("");ten.setText("");tinChi.setText("");table.clearSelection();}
    private void msg(String s){JOptionPane.showMessageDialog(this,s);}
}
