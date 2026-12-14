package com.tiembanh.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

@Entity @Table(name = "NhanVien") @Getter @Setter
public class NhanVien {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "MaNV") private Long maNV;
  @Column(name = "HoTen", length = 50, nullable = false) private String hoTen;
  @Column(name = "ChucVu", length = 30) private String chucVu;
  @Column(name = "SoDienThoai", length = 10) private String soDienThoai;
  @Column(name = "NgayVaoLam") private LocalDate ngayVaoLam = LocalDate.now();
}
