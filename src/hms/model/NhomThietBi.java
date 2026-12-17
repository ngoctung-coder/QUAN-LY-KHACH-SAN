package hms.model;

public enum NhomThietBi {
    DIEN_TU("Điện tử", 5),
    NOI_THAT("Nội thất", 10),
    DO_VAI("Đồ vải", 2),
    DO_VE_SINH("Đồ vệ sinh", 7),
    KHAC("Khác", 3);

    private final String ten;
    private final int tuoiThoMacDinhNam;

    NhomThietBi(String ten, int tuoiThoMacDinhNam) {
        this.ten = ten;
        this.tuoiThoMacDinhNam = tuoiThoMacDinhNam;
    }

    public String getTen() {
        return ten;
    }

    public int getTuoiThoMacDinhNam() {
        return tuoiThoMacDinhNam;
    }

    public static NhomThietBi fromCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            return KHAC;
        }
        try {
            return NhomThietBi.valueOf(code.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return KHAC;
        }
    }

    @Override
    public String toString() {
        return ten;
    }
}
