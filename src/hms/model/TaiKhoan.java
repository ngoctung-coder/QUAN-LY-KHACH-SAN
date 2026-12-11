package hms.model;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class TaiKhoan {
    private String tenDangNhap;
    private String maNV;
    private String matKhauBam;
    private VaiTro vaiTro;
    private boolean biKhoa;
    private int soLanSaiLienTiep;
    private NhanVien nhanVien;

    public TaiKhoan() {}

    public TaiKhoan(String tenDangNhap, String maNV, String matKhauBam, VaiTro vaiTro, boolean biKhoa, int soLanSaiLienTiep) {
        this.tenDangNhap = tenDangNhap;
        this.maNV = maNV;
        this.matKhauBam = matKhauBam;
        this.vaiTro = vaiTro;
        this.biKhoa = biKhoa;
        this.soLanSaiLienTiep = soLanSaiLienTiep;
    }

    public static String bamMatKhau(String matKhauTho) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(matKhauTho.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Không hỗ trợ SHA-256", e);
        }
    }

    public boolean dangNhap(String matKhauTho) {
        if (biKhoa) return false;
        String bam = bamMatKhau(matKhauTho);
        if (bam.equalsIgnoreCase(matKhauBam)) {
            soLanSaiLienTiep = 0;
            return true;
        }
        soLanSaiLienTiep++;
        if (soLanSaiLienTiep >= 5) {
            biKhoa = true;
        }
        return false;
    }

    public boolean coQuyen(ChucNang cn) {
        if (nhanVien != null) {
            return nhanVien.layChucNangDuocPhep().contains(cn);
        }
        return NhanVienFactory.taoNhanVien(vaiTro, maNV, tenDangNhap).layChucNangDuocPhep().contains(cn);
    }

    public String getTenDangNhap() { return tenDangNhap; }
    public void setTenDangNhap(String tenDangNhap) { this.tenDangNhap = tenDangNhap; }
    public String getMaNV() { return maNV; }
    public void setMaNV(String maNV) { this.maNV = maNV; }
    public String getMatKhauBam() { return matKhauBam; }
    public void setMatKhauBam(String matKhauBam) { this.matKhauBam = matKhauBam; }
    public VaiTro getVaiTro() { return vaiTro; }
    public void setVaiTro(VaiTro vaiTro) { this.vaiTro = vaiTro; }
    public boolean isBiKhoa() { return biKhoa; }
    public void setBiKhoa(boolean biKhoa) { this.biKhoa = biKhoa; }
    public int getSoLanSaiLienTiep() { return soLanSaiLienTiep; }
    public void setSoLanSaiLienTiep(int soLanSaiLienTiep) { this.soLanSaiLienTiep = soLanSaiLienTiep; }
    public NhanVien getNhanVien() { return nhanVien; }
    public void setNhanVien(NhanVien nhanVien) { this.nhanVien = nhanVien; }
}
