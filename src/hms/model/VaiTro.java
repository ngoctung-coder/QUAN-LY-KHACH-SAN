package hms.model;

public enum VaiTro {
    ADMIN("Quản trị viên"),
    LE_TAN("Lễ tân"),
    BUONG_PHONG("Nhân viên buồng phòng"),
    NHAN_VIEN_KHO("Nhân viên kho"),
    QUAN_LY("Quản lý");

    private final String ten;

    VaiTro(String ten) { this.ten = ten; }

    public String getTen() { return ten; }
}
