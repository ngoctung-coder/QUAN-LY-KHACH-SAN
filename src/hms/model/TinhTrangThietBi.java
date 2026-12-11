package hms.model;

public enum TinhTrangThietBi {
    BINH_THUONG("Bình thường"),
    HONG("Hỏng"),
    MAT("Mất");

    private final String moTa;

    TinhTrangThietBi(String moTa) {
        this.moTa = moTa;
    }

    public String getMoTa() {
        return moTa;
    }
}
