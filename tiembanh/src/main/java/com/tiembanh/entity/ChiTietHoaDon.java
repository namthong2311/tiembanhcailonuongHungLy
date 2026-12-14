package com.tiembanh.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Entity @Table(name = "ChiTietHoaDon") @Getter @Setter
public class ChiTietHoaDon {
  @EmbeddedId private ChiTietHoaDonId id;
  @ManyToOne @JoinColumn(name = "MaHD", insertable = false, updatable = false) private HoaDon hoaDon;
  @ManyToOne @JoinColumn(name = "MaSP", insertable = false, updatable = false) private SanPham sanPham;
  @Column(name = "SoLuong") private int soLuong;
  @Column(name = "DonGia", precision = 18, scale = 2) private BigDecimal donGia;
  @Column(name = "ThanhTien", precision = 18, scale = 2) private BigDecimal thanhTien;
}
