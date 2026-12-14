package com.tiembanh.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity @Table(name = "DanhGia") @Getter @Setter
public class DanhGia {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "MaDG") private Long maDG;
  @ManyToOne @JoinColumn(name = "MaKH") private KhachHang khachHang;
  @Column(name = "SoSao") private int soSao;
  @Column(name = "NoiDung", length = 1000) private String noiDung;
  @Column(name = "NgayTao") private LocalDateTime ngayTao = LocalDateTime.now();
}
