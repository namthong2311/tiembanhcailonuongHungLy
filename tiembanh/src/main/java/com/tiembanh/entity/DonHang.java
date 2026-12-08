package com.tiembanh.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Getter @Setter
public class DonHang {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
  @ManyToOne private TaiKhoan khach;
  @ManyToOne private SanPham sanPham;
  private int soLuong;
  private BigDecimal tongTien; // chốt giá lúc đặt
  private LocalDateTime ngayDat = LocalDateTime.now();
  private String trangThai = "DA_DAT"; // DA_DAT, DANG_LAM, DA_GIAO, DA_HUY
}
