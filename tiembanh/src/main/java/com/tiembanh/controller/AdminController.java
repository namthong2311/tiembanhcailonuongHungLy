package com.tiembanh.controller;

import com.tiembanh.entity.SanPham;
import com.tiembanh.repository.HoaDonRepository;
import com.tiembanh.repository.SanPhamRepository;
import com.tiembanh.service.CuaHangService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.math.BigDecimal;
import java.security.Principal;

@Controller @RequestMapping("/admin") @RequiredArgsConstructor
public class AdminController {
  private final HoaDonRepository hd;
  private final SanPhamRepository sp;
  private final CuaHangService service;

  @GetMapping("/don-hang")
  public String donHang(Model m) {
    m.addAttribute("hoaDons", hd.findAllByOrderByNgayLapDesc());
    return "admin-don-hang";
  }

  @PostMapping("/don-hang/{id}/trang-thai")
  public String doiTrangThai(@PathVariable Long id, @RequestParam String trangThai,
                             Principal p, RedirectAttributes ra) {
    try { service.doiTrangThai(p.getName(), id, trangThai); ra.addFlashAttribute("ok", "Đã cập nhật hóa đơn " + id); }
    catch (IllegalArgumentException e) { ra.addFlashAttribute("loi", e.getMessage()); }
    return "redirect:/admin/don-hang";
  }

  @GetMapping("/san-pham")
  public String sanPham(Model m) {
    m.addAttribute("sanPhams", sp.findAll(Sort.by("maSP")));
    return "admin-san-pham";
  }

  @PostMapping("/san-pham/{id}")
  public String capNhat(@PathVariable Long id, @RequestParam BigDecimal gia,
                        @RequestParam int tonKho, RedirectAttributes ra) {
    if (gia.signum() >= 0 && tonKho >= 0) {
      SanPham s = sp.findById(id).orElseThrow();
      s.setGiaBan(gia); s.setSoLuongTon(tonKho); sp.save(s);
      ra.addFlashAttribute("ok", "Đã lưu " + s.getTenSP() + ": giá " + gia.toBigInteger() + " đ, tồn kho " + tonKho);
    } else {
      ra.addFlashAttribute("loi", "Giá và tồn kho phải >= 0");
    }
    return "redirect:/admin/san-pham";
  }
}
