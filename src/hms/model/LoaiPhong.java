package hms.model;

public class LoaiPhong {
    private String ma;
    private String ten;
    private int sucChua;
    private double giaDem;
    private double giaGio;
    private String tienNghi;
    private boolean ngungSuDung;

    public LoaiPhong() {}

    public LoaiPhong(String ma, String ten, int sucChua, double giaDem, double giaGio, String tienNghi, boolean ngungSuDung) {
        this.ma = ma;
        this.ten = ten;
        this.sucChua = sucChua;
        this.giaDem = giaDem;
        this.giaGio = giaGio;
        this.tienNghi = tienNghi;
        this.ngungSuDung = ngungSuDung;
    }

    public String getMa() { return ma; }
    public void setMa(String ma) { this.ma = ma; }
    public String getTen() { return ten; }
    public void setTen(String ten) { this.ten = ten; }
    public int getSucChua() { return sucChua; }
    public void setSucChua(int sucChua) { this.sucChua = sucChua; }
    public double getGiaDem() { return giaDem; }
    public void setGiaDem(double giaDem) { this.giaDem = giaDem; }
    public double getGiaGio() { return giaGio; }
    public void setGiaGio(double giaGio) { this.giaGio = giaGio; }
    public String getTienNghi() { return tienNghi; }
    public void setTienNghi(String tienNghi) { this.tienNghi = tienNghi; }
    public boolean isNgungSuDung() { return ngungSuDung; }
    public void setNgungSuDung(boolean ngungSuDung) { this.ngungSuDung = ngungSuDung; }

    public static String tenTiengViet(String maLoai) {
        if (maLoai == null) return "";
        switch (maLoai.trim().toUpperCase()) {
            case "STD": return "Phòng Đơn / Tiêu chuẩn (2 người)";
            case "SUP": return "Phòng Đôi / Cao cấp (2 người)";
            case "DLX": return "Phòng Sang trọng (3 người)";
            case "SUT": return "Phòng Hạng sang / Gia đình (4 người)";
            default:    return maLoai;
        }
    }

    @Override
    public String toString() { return tenTiengViet(ma) + " (" + String.format("%,.0f", giaDem) + "đ/đêm)"; }
}
