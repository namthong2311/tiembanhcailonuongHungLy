package com.tiembanh.service;

import com.tiembanh.entity.*;
import com.tiembanh.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service @RequiredArgsConstructor
public class CuaHangService {
  private final SanPhamRepository sp;
  private final HoaDonRepository hd;
  private final ChiTietHoaDonRepository ct;
  private final TaiKhoanRepository tk;

  /** Lập hóa đơn từ giỏ hàng: một hóa đơn gồm nhiều dòng chi tiết. */
  @Transactional
  public void datHang(String username, Map<Long, Integer> gio) {
    if (gio.isEmpty()) throw new IllegalArgumentException("Giỏ hàng đang trống");
    KhachHang k = tk.findByTenDangNhap(username).orElseThrow().getKhachHang();
    if (k == null) throw new IllegalArgumentException("Chỉ tài khoản khách hàng mới đặt hàng được");

    HoaDon h = new HoaDon();
    h.setKhachHang(k);
    h = hd.save(h);

    BigDecimal tong = BigDecimal.ZERO;
    for (Map.Entry<Long, Integer> e : gio.entrySet()) {
      int soLuong = e.getValue();
      if (soLuong < 1) throw new IllegalArgumentException("Số lượng không hợp lệ");
      SanPham s = sp.findById(e.getKey())
          .orElseThrow(() -> new IllegalArgumentException("Sản phẩm không còn tồn tại"));
      if (s.getSoLuongTon() < soLuong)
        throw new IllegalArgumentException("Không đủ hàng trong kho: " + s.getTenSP());
      s.setSoLuongTon(s.getSoLuongTon() - soLuong);

      ChiTietHoaDon c = new ChiTietHoaDon();
      c.setId(new ChiTietHoaDonId(h.getMaHD(), s.getMaSP()));
      c.setHoaDon(h);
      c.setSanPham(s);
      c.setSoLuong(soLuong);
      c.setDonGia(s.getGiaBan());
      BigDecimal thanhTien = s.getGiaBan().multiply(BigDecimal.valueOf(soLuong));
      c.setThanhTien(thanhTien);
      ct.save(c);
      tong = tong.add(thanhTien);
    }
    h.setTongTien(tong);
    hd.save(h);
  }

  @Transactional
  public void huy(String username, Long maHD) {
    HoaDon h = hd.findById(maHD).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy hóa đơn"));
    KhachHang k = tk.findByTenDangNhap(username).orElseThrow().getKhachHang();
    if (k == null || h.getKhachHang() == null || !h.getKhachHang().getMaKH().equals(k.getMaKH()))
      throw new IllegalArgumentException("Đây không phải hóa đơn của bạn");
    if (!HoaDon.DA_DAT.equals(h.getTrangThai()))
      throw new IllegalArgumentException("Đơn đã được làm hoặc đã giao, không thể hủy");
    h.setTrangThai(HoaDon.DA_HUY);
    for (ChiTietHoaDon c : h.getChiTiet()) {
      SanPham s = c.getSanPham();
      s.setSoLuongTon(s.getSoLuongTon() + c.getSoLuong());
    }
  }

  @Transactional
  public void doiTrangThai(String adminUsername, Long maHD, String trangThai) {
    if (!List.of(HoaDon.DANG_LAM, HoaDon.DA_GIAO).contains(trangThai))
      throw new IllegalArgumentException("Trạng thái không hợp lệ");
    HoaDon h = hd.findById(maHD).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy hóa đơn"));
    if (HoaDon.DA_HUY.equals(h.getTrangThai()))
      throw new IllegalArgumentException("Hóa đơn đã hủy, không thể đổi trạng thái");
    h.setTrangThai(trangThai);
    h.setNhanVien(tk.findByTenDangNhap(adminUsername).orElseThrow().getNhanVien());
  }
}
