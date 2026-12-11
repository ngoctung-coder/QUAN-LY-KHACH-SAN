package hms.model;

import java.time.LocalTime;

public class ThamSoHeThong {
    private static ThamSoHeThong instance;

    private LocalTime gioNhanChuan = LocalTime.of(14, 0);
    private LocalTime gioTraChuan = LocalTime.of(12, 0);
    private LocalTime gioGiuPhong = LocalTime.of(18, 0);
    private int hanCocDienThoaiGio = 24;
    private double tyLeCocToiThieu = 0.20;
    private double vat = 0.10;
    private double phanTramGiamToiDa = 0.30;

    private ThamSoHeThong() {}

    public static synchronized ThamSoHeThong getInstance() {
        if (instance == null) {
            instance = new ThamSoHeThong();
        }
        return instance;
    }

    public LocalTime getGioNhanChuan() { return gioNhanChuan; }
    public void setGioNhanChuan(LocalTime gioNhanChuan) { this.gioNhanChuan = gioNhanChuan; }
    public LocalTime getGioTraChuan() { return gioTraChuan; }
    public void setGioTraChuan(LocalTime gioTraChuan) { this.gioTraChuan = gioTraChuan; }
    public LocalTime getGioGiuPhong() { return gioGiuPhong; }
    public void setGioGiuPhong(LocalTime gioGiuPhong) { this.gioGiuPhong = gioGiuPhong; }
    public int getHanCocDienThoaiGio() { return hanCocDienThoaiGio; }
    public void setHanCocDienThoaiGio(int hanCocDienThoaiGio) { this.hanCocDienThoaiGio = hanCocDienThoaiGio; }
    public double getTyLeCocToiThieu() { return tyLeCocToiThieu; }
    public void setTyLeCocToiThieu(double tyLeCocToiThieu) { this.tyLeCocToiThieu = tyLeCocToiThieu; }
    public double getVat() { return vat; }
    public void setVat(double vat) { this.vat = vat; }
    public double getPhanTramGiamToiDa() { return phanTramGiamToiDa; }
    public void setPhanTramGiamToiDa(double phanTramGiamToiDa) { this.phanTramGiamToiDa = phanTramGiamToiDa; }
}
