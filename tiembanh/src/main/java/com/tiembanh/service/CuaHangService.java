package com.tiembanh.service;

import com.tiembanh.entity.DonHang;
import com.tiembanh.entity.SanPham;
import com.tiembanh.repository.DonHangRepository;
import com.tiembanh.repository.SanPhamRepository;
import com.tiembanh.repository.TaiKhoanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;

@Service @RequiredArgsConstructor
public class CuaHangService {
  private final SanPhamRepository sp;
  private final DonHangRepository dh;
  private final TaiKhoanRepository tk;

  @Transactional
  public void datMua(String username, Long spId, int soLuong) {
    if (soLuong < 1) throw new IllegalArgumentException("Số lượng không hợp lệ");
    SanPham s = sp.findById(spId).orElseThrow();
    if (s.getTonKho() < soLuong) throw new IllegalArgumentException("Không đủ hàng trong kho");
    s.setTonKho(s.getTonKho() - soLuong);
    DonHang d = new DonHang();
    d.setKhach(tk.findByTenDangNhap(username).orElseThrow());
    d.setSanPham(s);
    d.setSoLuong(soLuong);
    d.setTongTien(s.getGia().multiply(BigDecimal.valueOf(soLuong)));
    dh.save(d);
  }

  @Transactional
  public void huy(String username, Long donId) {
    DonHang d = dh.findById(donId).orElseThrow();
    if (!d.getKhach().getTenDangNhap().equals(username))
      throw new IllegalArgumentException("Đây không phải đơn của bạn");
    if (!"DA_DAT".equals(d.getTrangThai()))
      throw new IllegalArgumentException("Đơn đã được làm hoặc đã giao, không thể hủy");
    d.setTrangThai("DA_HUY");
    d.getSanPham().setTonKho(d.getSanPham().getTonKho() + d.getSoLuong());
  }
}
