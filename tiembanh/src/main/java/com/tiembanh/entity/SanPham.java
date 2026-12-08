package com.tiembanh.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Entity @Getter @Setter
public class SanPham {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
  private String ten;
  @Column(length = 500) private String moTa;
  private BigDecimal gia;
  private int tonKho;
}
