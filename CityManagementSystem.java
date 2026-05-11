import java.util.*;

// ==========================================
// PART I & III - SMART DEVICES
// ==========================================

interface EnergyConsumable {
    double getMonthlyBill(double pricePerKWh);
    void togglePower();
}

abstract class SmartDevice implements EnergyConsumable, Comparable<SmartDevice> {
    protected String deviceId;
    protected String location; // Adăugat conform cerinței
    protected boolean isOn;
    protected int hoursRunning;

    public SmartDevice(String id, String location, int hoursRunning) {
        this.deviceId = id;
        this.location = location;
        this.hoursRunning = hoursRunning;
        this.isOn = false;
    }

    public void togglePower() {
        this.isOn = !this.isOn;
        System.out.println("Device " + deviceId + " la " + location + " este acum " + (isOn ? "PORNIT" : "OPRIT"));
    }

    public abstract double calculateKWh();

    @Override
    public double getMonthlyBill(double pricePerKWh) {
        return calculateKWh() * pricePerKWh;
    }

    // Cerință Part III: Implementare Comparable pentru sortare după consum
    @Override
    public int compareTo(SmartDevice other) {
        return Double.compare(this.calculateKWh(), other.calculateKWh());
    }

    @Override
    public String toString() {
        return String.format("[ID: %s | Locație: %s | Status: %s | Consum: %.2f kWh]", 
                deviceId, location, (isOn ? "ON" : "OFF"), calculateKWh());
    }
}

class StreetLight extends SmartDevice {
    public StreetLight(String id, String location, int hours) {
        super(id, location, hours);
    }

    @Override
    public double calculateKWh() {
        // Consumă 0.5 kWh pe oră doar dacă este PORNIT
        return isOn ? (hoursRunning * 0.5) : 0;
    }
}

class IndustrialMachine extends SmartDevice {
    public IndustrialMachine(String id, String location, int hours) {
        super(id, location, hours);
    }

    @Override
    public double calculateKWh() {
        double baseConsumption = hoursRunning * 15.0;
        // Dacă funcționează > 10 ore, consumul crește cu 20%
        if (hoursRunning > 10) {
            return baseConsumption * 1.20;
        }
        return baseConsumption;
    }
}

// ==========================================
// PART II - CITY AUDITOR & TAXES
// ==========================================

interface Taxable {
    double VAT_RATE = 0.19; // 19%
    double calculateCityTax();
}

interface Maintainable {
    boolean needsUrgentService();
    double getMaintenanceCost();
    void performService();
}

class PublicTransport implements Taxable, Maintainable {
    private String lineId;
    private double totalKilometers;

    public PublicTransport(String lineId, double totalKilometers) {
        this.lineId = lineId;
        this.totalKilometers = totalKilometers;
    }

    @Override
    public double calculateCityTax() {
        return totalKilometers * 0.5 * (1 + VAT_RATE);
    }

    @Override
    public boolean needsUrgentService() {
        return totalKilometers > 5000;
    }

    @Override
    public double getMaintenanceCost() {
        return totalKilometers * 1.2;
    }

    @Override
    public void performService() {
        System.out.println("Service efectuat pentru linia " + lineId);
        this.totalKilometers = 0;
    }

    @Override
    public String toString() {
        return "Autobuz Linia: " + lineId + " (" + totalKilometers + " km)";
    }
}

class Building implements Taxable {
    private String address;
    private double squareMeters;

    public Building(String address, double squareMeters) {
        this.address = address;
        this.squareMeters = squareMeters;
    }

    @Override
    public double calculateCityTax() {
        return squareMeters * 10.0;
    }

    @Override
    public String toString() {
        return "Clădire: " + address + " (" + squareMeters + " mp)";
    }
}

class CityAuditor {
    private List<Taxable> taxableItems = new ArrayList<>();
    private List<Maintainable> maintenanceItems = new ArrayList<>();

    public void addItem(Object item) {
        if (item instanceof Taxable) taxableItems.add((Taxable) item);
        if (item instanceof Maintainable) maintenanceItems.add((Maintainable) item);
    }

    public double calculateTotalTaxRevenue() {
        double total = 0;
        for (Taxable t : taxableItems) {
            total += t.calculateCityTax();
        }
        return total;
    }

    public void runMaintenanceReport() {
        System.out.println("\n--- RAPORT ÎNTREȚINERE URGENȚE ---");
        for (Maintainable m : maintenanceItems) {
            if (m.needsUrgentService()) {
                System.out.println(m.toString() + " - COST: " + m.getMaintenanceCost() + " RON");
            }
        }
    }
}

// ==========================================
// MAIN EXECUTION
// ==========================================

public class CityManagementSystem {
    public static void main(String[] args) {
        // Test Part I & III (Smart Devices)
        System.out.println("=== PART I: Smart Devices ===");
        List<SmartDevice> devices = new ArrayList<>();
        devices.add(new StreetLight("L-01", "Centru", 12));
        devices.add(new IndustrialMachine("M-AX", "Zona Ind", 8));
        devices.add(new IndustrialMachine("M-PRO", "Zona Ind", 15));

        for (SmartDevice d : devices) {
            d.togglePower();
            System.out.println(d);
        }

        // Sortare (Part III)
        Collections.sort(devices);
        System.out.println("\nDispozitive sortate după consum (kWh):");
        devices.forEach(System.out::println);

        // Test Part II (City Auditor)
        System.out.println("\n=== PART II: City Auditor ===");
        CityAuditor auditor = new CityAuditor();
        
        auditor.addItem(new PublicTransport("Bus 10", 6000)); // Urgent
        auditor.addItem(new PublicTransport("Bus 05", 2000));
        auditor.addItem(new PublicTransport("Bus 21", 1500));
        auditor.addItem(new Building("Str. Mare 1", 250));
        auditor.addItem(new Building("Bv. Eroilor 5", 1000));

        System.out.printf("Venit Total din Taxe: %.2f RON\n", auditor.calculateTotalTaxRevenue());
        auditor.runMaintenanceReport();
    }
}