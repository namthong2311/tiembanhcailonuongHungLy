package com.tiembanh.service;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;
import java.util.LinkedHashMap;
import java.util.Map;

// Giỏ hàng lưu theo phiên đăng nhập: mã sản phẩm -> số lượng
@Component @SessionScope
public class GioHang {
  private final Map<Long, Integer> items = new LinkedHashMap<>();

  public void them(Long maSP, int soLuong) { items.merge(maSP, soLuong, Integer::sum); }
  public void dat(Long maSP, int soLuong) { if (soLuong <= 0) items.remove(maSP); else items.put(maSP, soLuong); }
  public void xoa(Long maSP) { items.remove(maSP); }
  public void lamTrong() { items.clear(); }
  public Map<Long, Integer> getItems() { return items; }
}
