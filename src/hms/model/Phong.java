package hms.model;

public class Phong {
    private final String soPhong;
    private final int tang;
    private final String maLoai;
    private final TrangThaiPhong trangThai;
    private final boolean ngungSuDung;

    public Phong(String soPhong, int tang, String maLoai, TrangThaiPhong trangThai, boolean ngungSuDung) {
        this.soPhong = soPhong;
        this.tang = tang;
        this.maLoai = maLoai;
        this.trangThai = trangThai;
        this.ngungSuDung = ngungSuDung;
    }

    public String getSoPhong() { return soPhong; }
    public int getTang() { return tang; }
    public String getMaLoai() { return maLoai; }
    public TrangThaiPhong getTrangThai() { return trangThai; }
    public boolean isNgungSuDung() { return ngungSuDung; }
}
