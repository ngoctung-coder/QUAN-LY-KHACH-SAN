package hms.model;

public enum HangKhach {
    THUONG(0.0),
    BAC(0.05),
    VANG(0.10),
    VIP(0.15);

    private final double tyLeGiam;

    HangKhach(double tyLeGiam) {
        this.tyLeGiam = tyLeGiam;
    }

    public double getTyLeGiam() {
        return tyLeGiam;
    }

    public static HangKhach xacDinhHangTheoChiTieu(double tongChiTieu) {
        if (tongChiTieu >= 30_000_000) return VIP;
        if (tongChiTieu >= 15_000_000) return VANG;
        if (tongChiTieu >= 5_000_000) return BAC;
        return THUONG;
    }
}
