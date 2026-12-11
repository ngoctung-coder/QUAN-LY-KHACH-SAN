package hms.model;

public class KhachOCung {
    private int id;
    private String maLuuTru;
    private String hoTen;
    private int namSinh;
    private String loaiGiayTo;
    private String soGiayTo;

    public KhachOCung() {}

    public KhachOCung(String maLuuTru, String hoTen, int namSinh, String loaiGiayTo, String soGiayTo) {
        this.maLuuTru = maLuuTru;
        this.hoTen = hoTen;
        this.namSinh = namSinh;
        this.loaiGiayTo = loaiGiayTo;
        this.soGiayTo = soGiayTo;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getMaLuuTru() { return maLuuTru; }
    public void setMaLuuTru(String maLuuTru) { this.maLuuTru = maLuuTru; }
    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }
    public int getNamSinh() { return namSinh; }
    public void setNamSinh(int namSinh) { this.namSinh = namSinh; }
    public String getLoaiGiayTo() { return loaiGiayTo; }
    public void setLoaiGiayTo(String loaiGiayTo) { this.loaiGiayTo = loaiGiayTo; }
    public String getSoGiayTo() { return soGiayTo; }
    public void setSoGiayTo(String soGiayTo) { this.soGiayTo = soGiayTo; }
}
