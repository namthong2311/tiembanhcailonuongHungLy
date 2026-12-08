package com.tiembanh.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity @Getter @Setter
public class TaiKhoan {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
  @Column(unique = true, nullable = false) private String tenDangNhap;
  private String matKhau;
  private String hoTen;
  private String soDienThoai;
  private String diaChi;
  private String vaiTro; // ADMIN hoặc KHACH
}
