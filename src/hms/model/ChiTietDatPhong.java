package hms.model;

public class ChiTietDatPhong {
    private int id;
    private String maPhieu;
    private String soPhong;
    private double giaApDung;
    private int soNguoiLon = 1;
    private int soTreEm = 0;

    public ChiTietDatPhong() {}

    public ChiTietDatPhong(String maPhieu, String soPhong, double giaApDung, int soNguoiLon, int soTreEm) {
        this.maPhieu = maPhieu;
        this.soPhong = soPhong;
        this.giaApDung = giaApDung;
        this.soNguoiLon = soNguoiLon;
        this.soTreEm = soTreEm;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getMaPhieu() { return maPhieu; }
    public void setMaPhieu(String maPhieu) { this.maPhieu = maPhieu; }
    public String getSoPhong() { return soPhong; }
    public void setSoPhong(String soPhong) { this.soPhong = soPhong; }
    public double getGiaApDung() { return giaApDung; }
    public void setGiaApDung(double giaApDung) { this.giaApDung = giaApDung; }
    public int getSoNguoiLon() { return soNguoiLon; }
    public void setSoNguoiLon(int soNguoiLon) { this.soNguoiLon = soNguoiLon; }
    public int getSoTreEm() { return soTreEm; }
    public void setSoTreEm(int soTreEm) { this.soTreEm = soTreEm; }
}
