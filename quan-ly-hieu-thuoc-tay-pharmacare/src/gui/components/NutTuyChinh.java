package gui.components;

import utils.MauGiaoDien;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class NutTuyChinh extends JButton {
    
    public enum LoaiNut {
        CHINH,      // Nút chính (xanh)
        PHU,        // Nút phụ (viền xanh)
        NGUY_HIEM   // Nút nguy hiểm (đỏ)
    }
    
    private LoaiNut loai;
    private Color mauGoc;
    
    public NutTuyChinh(String text, LoaiNut loai) {
        super(text);
        this.loai = loai;
        caiDatGiaoDien();
        themHieuUngHover();
    }
    
    public NutTuyChinh(String text, Icon icon, LoaiNut loai) {
        super(text, icon);
        this.loai = loai;
        caiDatGiaoDien();
        themHieuUngHover();
    }
    
    private void caiDatGiaoDien() {
        setFont(new Font("Arial", Font.BOLD, 13));
        setBorderPainted(false);
        setFocusPainted(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(120, 38));
        
        switch (loai) {
            case CHINH:
                mauGoc = MauGiaoDien.MAU_CHINH;
                setBackground(mauGoc);
                setForeground(MauGiaoDien.MAU_CHU_TRANG);
                break;
                
            case PHU:
                mauGoc = MauGiaoDien.MAU_NEN_TRANG;
                setBackground(mauGoc);
                setForeground(MauGiaoDien.MAU_CHINH);
                setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_CHINH, 1));
                setBorderPainted(true);
                break;
                
            case NGUY_HIEM:
                mauGoc = MauGiaoDien.MAU_NEN_TRANG;
                setBackground(mauGoc);
                setForeground(MauGiaoDien.MAU_DO);
                setBorder(BorderFactory.createLineBorder(MauGiaoDien.MAU_DO, 1));
                setBorderPainted(true);
                break;
        }
    }
    
    private void themHieuUngHover() {
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (loai == LoaiNut.CHINH) {
                    setBackground(MauGiaoDien.MAU_CHINH_DAM);
                } else {
                    setBackground(MauGiaoDien.MAU_NEN_XAM_NHAT);
                }
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                setBackground(mauGoc);
            }
        });
    }
}
