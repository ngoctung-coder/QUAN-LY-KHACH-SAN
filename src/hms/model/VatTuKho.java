package hms.model;

public class VatTuKho {
    private String maHang;
    private String tenHang;
    private String donVi;
    private int tonKho;
    private int mucToiThieu;

    public VatTuKho() {}

    public VatTuKho(String maHang, String tenHang, String donVi, int tonKho, int mucToiThieu) {
        this.maHang = maHang;
        this.tenHang = tenHang;
        this.donVi = donVi;
        this.tonKho = tonKho;
        this.mucToiThieu = mucToiThieu;
    }

    public String getTrangThai() {
        return tonKho < mucToiThieu ? "Dưới mức tối thiểu" : "Đủ tồn";
    }

    public String getMaHang() { return maHang; }
    public void setMaHang(String maHang) { this.maHang = maHang; }
    public String getTenHang() { return tenHang; }
    public void setTenHang(String tenHang) { this.tenHang = tenHang; }
    public String getDonVi() { return donVi; }
    public void setDonVi(String donVi) { this.donVi = donVi; }
    public int getTonKho() { return tonKho; }
    public void setTonKho(int tonKho) { this.tonKho = tonKho; }
    public int getMucToiThieu() { return mucToiThieu; }
    public void setMucToiThieu(int mucToiThieu) { this.mucToiThieu = mucToiThieu; }
}
