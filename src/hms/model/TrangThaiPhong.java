package hms.model;

public enum TrangThaiPhong {
    TRONG("Trống"),
    DA_DAT("Đã đặt"),
    DANG_SU_DUNG("Đang sử dụng"),
    DANG_DON_DEP("Đang dọn"),
    BAO_TRI("Bảo trì");

    private final String ten;

    TrangThaiPhong(String ten) { this.ten = ten; }

    public String getTen() { return ten; }
}
