package com.tiembanh.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity @Getter @Setter
public class DanhGia {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
  @ManyToOne private TaiKhoan khach;
  private int soSao;
  @Column(length = 1000) private String noiDung;
  private LocalDateTime ngayTao = LocalDateTime.now();
}
