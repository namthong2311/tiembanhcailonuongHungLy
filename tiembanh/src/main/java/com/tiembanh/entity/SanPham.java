package com.tiembanh.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Entity @Table(name = "SanPham") @Getter @Setter
public class SanPham {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "MaSP") private Long maSP;
  @Column(name = "TenSP", length = 100, nullable = false) private String tenSP;
  @ManyToOne @JoinColumn(name = "MaLoai") private LoaiBanh loaiBanh;
  @Column(name = "GiaBan", precision = 18, scale = 2) private BigDecimal giaBan;
  @Column(name = "SoLuongTon") private int soLuongTon;
  @Column(name = "HinhAnh", length = 200) private String hinhAnh;
}
