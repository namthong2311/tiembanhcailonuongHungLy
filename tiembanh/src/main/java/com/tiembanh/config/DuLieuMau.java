package com.tiembanh.config;

import com.tiembanh.entity.*;
import com.tiembanh.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Configuration
public class DuLieuMau {
  @Bean
  CommandLineRunner seed(LoaiBanhRepository lb, SanPhamRepository sp, NhanVienRepository nv,
                         KhachHangRepository kh, HoaDonRepository hd, ChiTietHoaDonRepository ct,
                         TaiKhoanRepository tk, PasswordEncoder enc,
                         @Value("${admin.password}") String adminPass) {
    return args -> {
      // Dữ liệu mẫu giống phần "Dữ liệu thử nghiệm" trong bài tiểu luận (chỉ nạp khi CSDL còn trống)
      if (lb.count() == 0) {
        LoaiBanh sinhNhat = lb.save(loai("Bánh kem sinh nhật", "Bánh kem trang trí cho dịp sinh nhật"));
        LoaiBanh traiCay = lb.save(loai("Bánh kem trái cây", "Bánh kem phủ trái cây tươi"));
        LoaiBanh mousse = lb.save(loai("Bánh mousse", "Bánh mousse mềm mịn, vị trái cây"));

        List<SanPham> ds = new ArrayList<>();
        ds.add(sp.save(banh("Bánh kem Strawberry 16cm", sinhNhat, 380000, 9, 1)));
        ds.add(sp.save(banh("Bánh kem Socola 16cm", sinhNhat, 380000, 9, 2)));
        ds.add(sp.save(banh("Bánh kem trái cây 16cm", traiCay, 445000, 2, 3)));
        ds.add(sp.save(banh("Mousse xoài 16cm", mousse, 485000, 18, 4)));
        ds.add(sp.save(banh("Bánh kem Thiên Nga", sinhNhat, 695000, 21, 5)));
        ds.add(sp.save(banh("Sweetin Dream Cake", sinhNhat, 385000, 50, 6)));

        NhanVien nv1 = nv.save(nhanVien("Nguyễn Thanh Sang", "Bán bánh", "0982917721", LocalDate.of(2024, 2, 21)));
        nv.save(nhanVien("Lê Tấn Tài", "Kế toán", "0845621789", LocalDate.of(2024, 5, 15)));
        nv.save(nhanVien("Trần Minh Tấn", "Bảo vệ", "0523482102", LocalDate.of(2025, 1, 1)));

        KhachHang k1 = kh.save(khachHang("Lê Văn Tí", "0909552617", "33 Trương Công Định, Quận Tân Bình cũ"));
        KhachHang k2 = kh.save(khachHang("Nguyễn Lê Quý", "0912453780", "102 Nơ Trang Long, Quận Bình Thạnh cũ"));
        KhachHang k3 = kh.save(khachHang("Trương Xuân Trường", "0355613680", "68 Cao Thắng, Quận 3 cũ"));

        hoaDonMau(hd, ct, k1, nv1, LocalDateTime.of(2024, 8, 18, 9, 0), new SanPham[]{ds.get(0)}, new int[]{1});
        hoaDonMau(hd, ct, k2, nv1, LocalDateTime.of(2025, 3, 17, 10, 30), new SanPham[]{ds.get(3), ds.get(5)}, new int[]{1, 1});
        hoaDonMau(hd, ct, k3, nv1, LocalDateTime.of(2026, 9, 8, 15, 0), new SanPham[]{ds.get(2)}, new int[]{3});
      }

      // Tài khoản quản lý gắn với một nhân viên
      if (tk.findByTenDangNhap("admin").isEmpty()) {
        NhanVien quanLy = nv.findAll().stream()
            .filter(n -> "Lê Tấn Tài".equals(n.getHoTen())).findFirst()
            .orElseGet(() -> nv.save(nhanVien("Quản lý cửa hàng", "Quản lý", "0900000000", LocalDate.now())));
        TaiKhoan a = new TaiKhoan();
        a.setTenDangNhap("admin");
        a.setMatKhau(enc.encode(adminPass));
        a.setVaiTro("ADMIN");
        a.setNhanVien(quanLy);
        tk.save(a);
      }
    };
  }

  private static void hoaDonMau(HoaDonRepository hd, ChiTietHoaDonRepository ct, KhachHang k, NhanVien n,
                                LocalDateTime ngay, SanPham[] sps, int[] sl) {
    HoaDon h = new HoaDon();
    h.setKhachHang(k); h.setNhanVien(n); h.setNgayLap(ngay); h.setTrangThai(HoaDon.DA_GIAO);
    h = hd.save(h);
    BigDecimal tong = BigDecimal.ZERO;
    for (int i = 0; i < sps.length; i++) {
      ChiTietHoaDon c = new ChiTietHoaDon();
      c.setId(new ChiTietHoaDonId(h.getMaHD(), sps[i].getMaSP()));
      c.setHoaDon(h); c.setSanPham(sps[i]); c.setSoLuong(sl[i]); c.setDonGia(sps[i].getGiaBan());
      BigDecimal tt = sps[i].getGiaBan().multiply(BigDecimal.valueOf(sl[i]));
      c.setThanhTien(tt);
      ct.save(c);
      tong = tong.add(tt);
    }
    h.setTongTien(tong);
    hd.save(h);
  }

  private static LoaiBanh loai(String ten, String moTa) {
    LoaiBanh l = new LoaiBanh(); l.setTenLoai(ten); l.setMoTa(moTa); return l;
  }

  private static SanPham banh(String ten, LoaiBanh loai, long gia, int ton, int soAnh) {
    SanPham s = new SanPham();
    s.setTenSP(ten); s.setLoaiBanh(loai); s.setGiaBan(BigDecimal.valueOf(gia));
    s.setSoLuongTon(ton); s.setHinhAnh("/images/banh-" + soAnh + ".jpg");
    return s;
  }

  private static NhanVien nhanVien(String ten, String chucVu, String sdt, LocalDate ngay) {
    NhanVien n = new NhanVien(); n.setHoTen(ten); n.setChucVu(chucVu); n.setSoDienThoai(sdt); n.setNgayVaoLam(ngay); return n;
  }

  private static KhachHang khachHang(String ten, String sdt, String diaChi) {
    KhachHang k = new KhachHang(); k.setHoTen(ten); k.setSoDienThoai(sdt); k.setDiaChi(diaChi); return k;
  }
}
