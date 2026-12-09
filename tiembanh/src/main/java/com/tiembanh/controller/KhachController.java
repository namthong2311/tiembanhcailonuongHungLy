package com.tiembanh.controller;

import com.tiembanh.entity.DanhGia;
import com.tiembanh.entity.TaiKhoan;
import com.tiembanh.repository.*;
import com.tiembanh.service.CuaHangService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.security.Principal;

@Controller @RequiredArgsConstructor
public class KhachController {
  private final SanPhamRepository sp;
  private final DonHangRepository dh;
  private final DanhGiaRepository dg;
  private final TaiKhoanRepository tk;
  private final PasswordEncoder enc;
  private final CuaHangService service;

  @GetMapping("/")
  public String home(Model m) {
    m.addAttribute("sanPhams", sp.findAll(Sort.by("id")));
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
    TaiKhoan t = new TaiKhoan();
    t.setTenDangNhap(tenDangNhap); t.setMatKhau(enc.encode(matKhau));
    t.setHoTen(hoTen); t.setSoDienThoai(soDienThoai); t.setDiaChi(diaChi);
    t.setVaiTro("KHACH");
    tk.save(t);
    ra.addFlashAttribute("ok", "Đăng ký thành công, mời bạn đăng nhập");
    return "redirect:/login";
  }

  @PostMapping("/khach/dat-mua")
  public String datMua(@RequestParam Long sanPhamId, @RequestParam int soLuong,
                       Principal p, RedirectAttributes ra) {
    try { service.datMua(p.getName(), sanPhamId, soLuong); ra.addFlashAttribute("ok", "Đặt mua thành công"); }
    catch (IllegalArgumentException e) { ra.addFlashAttribute("loi", e.getMessage()); }
    return "redirect:/khach/don-hang";
  }

  @GetMapping("/khach/don-hang")
  public String donCuaToi(Principal p, Model m) {
    m.addAttribute("donHangs", dh.findByKhachTenDangNhapOrderByNgayDatDesc(p.getName()));
    return "khach-don-hang";
  }

  @PostMapping("/khach/huy/{id}")
  public String huy(@PathVariable Long id, Principal p, RedirectAttributes ra) {
    try { service.huy(p.getName(), id); ra.addFlashAttribute("ok", "Đã hủy đơn"); }
    catch (IllegalArgumentException e) { ra.addFlashAttribute("loi", e.getMessage()); }
    return "redirect:/khach/don-hang";
  }

  @PostMapping("/khach/danh-gia")
  public String danhGia(@RequestParam int soSao, @RequestParam String noiDung,
                        Principal p, RedirectAttributes ra) {
    DanhGia d = new DanhGia();
    d.setKhach(tk.findByTenDangNhap(p.getName()).orElseThrow());
    d.setSoSao(Math.max(1, Math.min(5, soSao)));
    d.setNoiDung(noiDung);
    dg.save(d);
    ra.addFlashAttribute("ok", "Cảm ơn bạn đã đánh giá");
    return "redirect:/";
  }
}
