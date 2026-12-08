package com.tiembanh.config;

import com.tiembanh.entity.SanPham;
import com.tiembanh.entity.TaiKhoan;
import com.tiembanh.repository.SanPhamRepository;
import com.tiembanh.repository.TaiKhoanRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.math.BigDecimal;

@Configuration
public class DuLieuMau {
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
      if (sp.count() == 0) {
        sp.save(moi("Bánh kem dâu", "Cốt bông lan, kem tươi, dâu tây", 189000, 10));
        sp.save(moi("Bánh kem socola", "Socola Bỉ đậm vị", 250000, 8));
        sp.save(moi("Bánh kem trà xanh", "Matcha thơm nhẹ", 220000, 6));
      }
    };
  }

  private static SanPham moi(String ten, String moTa, long gia, int kho) {
    SanPham s = new SanPham();
    s.setTen(ten); s.setMoTa(moTa); s.setGia(BigDecimal.valueOf(gia)); s.setTonKho(kho);
    return s;
  }
}
