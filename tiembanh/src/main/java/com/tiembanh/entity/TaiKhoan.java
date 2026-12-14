package com.tiembanh.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

// Bảng bổ sung cho website: tài khoản đăng nhập, gắn với khách hàng hoặc nhân viên
@Entity @Table(name = "TaiKhoan") @Getter @Setter
public class TaiKhoan {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "MaTK") private Long maTK;
  @Column(name = "TenDangNhap", length = 30, unique = true, nullable = false) private String tenDangNhap;
  @Column(name = "MatKhau", length = 100, nullable = false) private String matKhau;
  @Column(name = "VaiTro", length = 10, nullable = false) private String vaiTro; // ADMIN hoặc KHACH
  @OneToOne @JoinColumn(name = "MaKH") private KhachHang khachHang;
  @OneToOne @JoinColumn(name = "MaNV") private NhanVien nhanVien;
}
