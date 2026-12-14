package com.tiembanh.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity @Table(name = "LoaiBanh") @Getter @Setter
public class LoaiBanh {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "MaLoai") private Long maLoai;
  @Column(name = "TenLoai", length = 50, nullable = false) private String tenLoai;
  @Column(name = "MoTa", length = 200) private String moTa;
}
