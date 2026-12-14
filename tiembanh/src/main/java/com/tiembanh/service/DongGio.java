package com.tiembanh.service;

import com.tiembanh.entity.SanPham;
import lombok.AllArgsConstructor;
import lombok.Getter;
import java.math.BigDecimal;

// Một dòng hiển thị trong trang giỏ hàng
@Getter @AllArgsConstructor
public class DongGio {
  private final SanPham sanPham;
  private final int soLuong;
  private final BigDecimal thanhTien;
}
