package com.tiembanh.config;

import com.tiembanh.entity.SanPham;
import com.tiembanh.entity.TaiKhoan;
import com.tiembanh.repository.SanPhamRepository;
import com.tiembanh.repository.TaiKhoanRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.math.BigDecimal;
import java.util.List;

@Configuration
public class DuLieuMau {
  // 6 sản phẩm khớp với bảng SanPham mẫu trong bài tiểu luận
  private static final List<SanPham> DANH_SACH = List.of(
      moi("Bánh kem Strawberry 16cm", "Bánh kem sinh nhật, cốt bông lan, kem tươi và dâu tây", 380000, 9),
      moi("Bánh kem Socola 16cm", "Bánh kem sinh nhật, socola đậm vị", 380000, 9),
      moi("Bánh kem trái cây 16cm", "Bánh kem phủ trái cây tươi theo mùa", 445000, 2),
      moi("Mousse xoài 16cm", "Bánh mousse xoài mềm mịn", 485000, 18),
      moi("Bánh kem Thiên Nga", "Bánh kem sinh nhật tạo hình thiên nga", 695000, 21),
      moi("Sweetin Dream Cake", "Bánh kem sinh nhật vị ngọt nhẹ", 385000, 50));

  @Bean
  CommandLineRunner seed(TaiKhoanRepository tk, SanPhamRepository sp,
                         PasswordEncoder enc, @Value("${admin.password}") String adminPass) {
    return args -> {
      if (tk.findByTenDangNhap("admin").isEmpty()) {
        TaiKhoan a = new TaiKhoan();
        a.setTenDangNhap("admin");
        a.setMatKhau(enc.encode(adminPass));
        a.setHoTen("Quản lý cửa hàng");
        a.setVaiTro("ADMIN");
        tk.save(a);
      }
      // Chỉ đồng bộ một lần: khi sản phẩm đầu tiên chưa phải bánh Strawberry của bài tiểu luận.
      // Sau đó giá và tồn kho do quản lý chỉnh trên web được giữ nguyên.
      List<SanPham> cu = sp.findAll(Sort.by("id"));
      boolean daDongBo = !cu.isEmpty() && DANH_SACH.get(0).getTen().equals(cu.get(0).getTen());
      if (daDongBo) return;
      for (int i = 0; i < DANH_SACH.size(); i++) {
        SanPham mau = DANH_SACH.get(i);
        SanPham s = i < cu.size() ? cu.get(i) : new SanPham();
        s.setTen(mau.getTen()); s.setMoTa(mau.getMoTa());
        s.setGia(mau.getGia()); s.setTonKho(mau.getTonKho());
        sp.save(s);
      }
    };
  }

  private static SanPham moi(String ten, String moTa, long gia, int kho) {
    SanPham s = new SanPham();
    s.setTen(ten); s.setMoTa(moTa); s.setGia(BigDecimal.valueOf(gia)); s.setTonKho(kho);
    return s;
  }
}
