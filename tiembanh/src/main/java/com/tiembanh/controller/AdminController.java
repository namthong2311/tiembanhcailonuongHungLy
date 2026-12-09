package com.tiembanh.controller;

import com.tiembanh.entity.DonHang;
import com.tiembanh.entity.SanPham;
import com.tiembanh.repository.DonHangRepository;
import com.tiembanh.repository.SanPhamRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.math.BigDecimal;
import java.util.List;

@Controller @RequestMapping("/admin") @RequiredArgsConstructor
public class AdminController {
  private final DonHangRepository dh;
  private final SanPhamRepository sp;

  @GetMapping("/don-hang")
  public String donHang(Model m) {
    m.addAttribute("donHangs", dh.findAllByOrderByNgayDatDesc());
    return "admin-don-hang";
  }

  @PostMapping("/don-hang/{id}/trang-thai")
  public String doiTrangThai(@PathVariable Long id, @RequestParam String trangThai) {
    if (List.of("DANG_LAM", "DA_GIAO").contains(trangThai)) {
      DonHang d = dh.findById(id).orElseThrow();
      if (!"DA_HUY".equals(d.getTrangThai())) { d.setTrangThai(trangThai); dh.save(d); }
    }
    return "redirect:/admin/don-hang";
  }

  @GetMapping("/san-pham")
  public String sanPham(Model m) {
    m.addAttribute("sanPhams", sp.findAll(Sort.by("id")));
    return "admin-san-pham";
  }

  @PostMapping("/san-pham/{id}")
  public String capNhat(@PathVariable Long id, @RequestParam BigDecimal gia,
                        @RequestParam int tonKho, RedirectAttributes ra) {
    if (gia.signum() >= 0 && tonKho >= 0) {
      SanPham s = sp.findById(id).orElseThrow();
      s.setGia(gia); s.setTonKho(tonKho); sp.save(s);
      ra.addFlashAttribute("ok", "Đã lưu " + s.getTen() + ": giá " + gia.toBigInteger() + " đ, tồn kho " + tonKho);
    } else {
      ra.addFlashAttribute("loi", "Giá và tồn kho phải >= 0");
    }
    return "redirect:/admin/san-pham";
  }
}
