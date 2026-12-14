package com.tiembanh.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity @Table(name = "KhachHang") @Getter @Setter
public class KhachHang {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "MaKH") private Long maKH;
  @Column(name = "HoTen", length = 50, nullable = false) private String hoTen;
  @Column(name = "SoDienThoai", length = 10) private String soDienThoai;
  @Column(name = "DiaChi", length = 100) private String diaChi;
}
