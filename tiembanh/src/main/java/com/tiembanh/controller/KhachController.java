package com.tiembanh.controller;

import com.tiembanh.entity.DanhGia;
import com.tiembanh.entity.KhachHang;
import com.tiembanh.entity.SanPham;
import com.tiembanh.entity.TaiKhoan;
import com.tiembanh.repository.*;
import com.tiembanh.service.CuaHangService;
import com.tiembanh.service.DongGio;
import com.tiembanh.service.GioHang;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.math.BigDecimal;
import java.security.Principal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

@Controller @RequiredArgsConstructor
public class KhachController {
  private final SanPhamRepository sp;
  private final HoaDonRepository hd;
  private final DanhGiaRepository dg;
  private final TaiKhoanRepository tk;
  private final KhachHangRepository kh;
  private final PasswordEncoder enc;
  private final CuaHangService service;
  private final GioHang gio;

  private KhachHang khach(Principal p) {
    return tk.findByTenDangNhap(p.getName()).orElseThrow().getKhachHang();
  }

  @GetMapping("/")
  public String home(Model m) {
    m.addAttribute("sanPhams", sp.findAll(Sort.by("maSP")));
    m.addAttribute("danhGias", dg.findAllByOrderByNgayTaoDesc());
    return "index";
  }

  @GetMapping("/login") public String login() { return "login"; }
  @GetMapping("/register") public String registerForm() { return "register"; }

  @PostMapping("/register")
  public String register(@RequestParam String tenDangNhap, @RequestParam String matKhau,
        @RequestParam String hoTen, @RequestParam String soDienThoai,
        @RequestParam String diaChi, RedirectAttributes ra) {
    if (tk.findByTenDangNhap(tenDangNhap).isPresent()) {
      ra.addFlashAttribute("loi", "Tên đăng nhập đã tồn tại");
      return "redirect:/register";
    }
    if (soDienThoai.length() > 10 || tenDangNhap.length() > 30 || hoTen.length() > 50 || diaChi.length() > 100) {
      ra.addFlashAttribute("loi", "Thông tin quá dài (số điện thoại tối đa 10 số)");
      return "redirect:/register";
    }
    KhachHang k = new KhachHang();
    k.setHoTen(hoTen); k.setSoDienThoai(soDienThoai); k.setDiaChi(diaChi);
    k = kh.save(k);
    TaiKhoan t = new TaiKhoan();
    t.setTenDangNhap(tenDangNhap); t.setMatKhau(enc.encode(matKhau));
    t.setVaiTro("KHACH"); t.setKhachHang(k);
    tk.save(t);
    ra.addFlashAttribute("ok", "Đăng ký thành công, mời bạn đăng nhập");
    return "redirect:/login";
  }

  // ---------- Giỏ hàng ----------
  @PostMapping("/khach/gio-hang/them")
  public String themGio(@RequestParam Long sanPhamId, @RequestParam int soLuong, RedirectAttributes ra) {
    SanPham s = sp.findById(sanPhamId).orElse(null);
    if (s == null || soLuong < 1) {
      ra.addFlashAttribute("loi", "Sản phẩm hoặc số lượng không hợp lệ");
    } else {
      gio.them(sanPhamId, soLuong);
      ra.addFlashAttribute("ok", "Đã thêm " + soLuong + " x " + s.getTenSP() + " vào giỏ hàng");
    }
    return "redirect:/";
  }

  @GetMapping("/khach/gio-hang")
  public String xemGio(Model m) {
    List<DongGio> dong = new ArrayList<>();
    BigDecimal tong = BigDecimal.ZERO;
    for (var e : gio.getItems().entrySet()) {
      SanPham s = sp.findById(e.getKey()).orElse(null);
      if (s == null) continue;
      BigDecimal tt = s.getGiaBan().multiply(BigDecimal.valueOf(e.getValue()));
      dong.add(new DongGio(s, e.getValue(), tt));
      tong = tong.add(tt);
    }
    m.addAttribute("dong", dong);
    m.addAttribute("tong", tong);
    return "gio-hang";
  }

  @PostMapping("/khach/gio-hang/sua")
  public String suaGio(@RequestParam Long sanPhamId, @RequestParam int soLuong) {
    gio.dat(sanPhamId, soLuong);
    return "redirect:/khach/gio-hang";
  }

  @PostMapping("/khach/gio-hang/xoa")
  public String xoaGio(@RequestParam Long sanPhamId) {
    gio.xoa(sanPhamId);
    return "redirect:/khach/gio-hang";
  }

  @PostMapping("/khach/dat-hang")
  public String datHang(Principal p, RedirectAttributes ra) {
    try {
      service.datHang(p.getName(), new LinkedHashMap<>(gio.getItems()));
      gio.lamTrong();
      ra.addFlashAttribute("ok", "Đặt hàng thành công");
      return "redirect:/khach/don-hang";
    } catch (IllegalArgumentException e) {
      ra.addFlashAttribute("loi", e.getMessage());
      return "redirect:/khach/gio-hang";
    }
  }

  // ---------- Hóa đơn của tôi ----------
  @GetMapping("/khach/don-hang")
  public String donCuaToi(Principal p, Model m) {
    m.addAttribute("hoaDons", hd.findByKhachHangMaKHOrderByNgayLapDesc(khach(p).getMaKH()));
    return "khach-don-hang";
  }

  @PostMapping("/khach/huy/{id}")
  public String huy(@PathVariable Long id, Principal p, RedirectAttributes ra) {
    try { service.huy(p.getName(), id); ra.addFlashAttribute("ok", "Đã hủy hóa đơn"); }
    catch (IllegalArgumentException e) { ra.addFlashAttribute("loi", e.getMessage()); }
    return "redirect:/khach/don-hang";
  }

  @PostMapping("/khach/danh-gia")
  public String danhGia(@RequestParam int soSao, @RequestParam String noiDung,
                        Principal p, RedirectAttributes ra) {
    DanhGia d = new DanhGia();
    d.setKhachHang(khach(p));
    d.setSoSao(Math.max(1, Math.min(5, soSao)));
    d.setNoiDung(noiDung);
    dg.save(d);
    ra.addFlashAttribute("ok", "Cảm ơn bạn đã đánh giá");
    return "redirect:/";
  }
}
