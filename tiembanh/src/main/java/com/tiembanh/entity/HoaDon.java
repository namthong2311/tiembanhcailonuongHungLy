package com.tiembanh.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity @Table(name = "HoaDon") @Getter @Setter
public class HoaDon {
  public static final String DA_DAT = "Đã đặt";
  public static final String DANG_LAM = "Đang làm";
  public static final String DA_GIAO = "Đã giao";
  public static final String DA_HUY = "Đã hủy";

  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "MaHD") private Long maHD;
  @ManyToOne @JoinColumn(name = "MaKH") private KhachHang khachHang;
  @ManyToOne @JoinColumn(name = "MaNV") private NhanVien nhanVien;
  @Column(name = "NgayLap") private LocalDateTime ngayLap = LocalDateTime.now();
  @Column(name = "TongTien", precision = 18, scale = 2) private BigDecimal tongTien = BigDecimal.ZERO;
  @Column(name = "TrangThai", length = 20, nullable = false) private String trangThai = DA_DAT;
  @OneToMany(mappedBy = "hoaDon") private List<ChiTietHoaDon> chiTiet = new ArrayList<>();
}
