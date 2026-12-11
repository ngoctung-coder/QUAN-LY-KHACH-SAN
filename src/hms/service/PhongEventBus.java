package hms.service;

import java.util.ArrayList;
import java.util.List;

/**
 * Observer Pattern (Mục 15): Đồng bộ sơ đồ phòng khi trạng thái thay đổi.
 */
public class PhongEventBus {
    private static final PhongEventBus INSTANCE = new PhongEventBus();
    private final List<PhongObserver> observers = new ArrayList<>();

    private PhongEventBus() {}

    public static PhongEventBus getInstance() { return INSTANCE; }

    public void dangKy(PhongObserver observer) {
        if (!observers.contains(observer)) observers.add(observer);
    }

    public void huyDangKy(PhongObserver observer) {
        observers.remove(observer);
    }

    public void phatSuKien(String soPhong) {
        for (PhongObserver o : observers) {
            o.onPhongTrangThaiChanged(soPhong);
        }
    }
}
