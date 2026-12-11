package com.indentia.backend.indent.seed;

import java.util.List;

/**
 * SAMPLE data for development and demos, ported from the prototype's seed files
 * ({@code indent-edi/client/prisma/seed.ts} and {@code seed-sample.ts}). Nothing here is company data: the SRS
 * leaves departments, indent types and units open (SRS 7.3, 7.4), so these are placeholders.
 *
 * <p>Pure data, no behaviour. {@code ReferenceDataSeeder} and {@code SampleIndentSeeder} turn it into rows.
 * Indents carry the prototype's status label; the schema has only Draft and Submitted, so every other label
 * becomes SUBMITTED (docs/plan/reference/schema-mapping.md, "Statuses as data").
 */
final class SampleData {

    private SampleData() {}

    record Department(String code, String name) {}

    /** The order matters: the first two are the departments of the dev employees. */
    static final List<Department> DEPARTMENTS = List.of(
            new Department("PRODUCTION", "Production"),
            new Department("MAINTENANCE", "Maintenance"),
            new Department("QUALITY_CONTROL", "Quality Control"),
            new Department("STORES", "Stores"),
            new Department("ADMINISTRATION", "Administration"));

    static final List<String> INDENT_TYPES = List.of("Purchase", "Maintenance", "Production", "Consumables");

    /** An item master row and its opening stock. An empty drawing number means none. */
    record Item(String name, String specification, String drawingNumber, String unit, int stock) {}

    /** The prototype's {@code BASE_ITEMS}. */
    static final List<Item> BASE_ITEMS = List.of(
            new Item("Mild Steel Rod 12mm", "IS 2062 Gr B", "DRG-1001", "Kg", 500),
            new Item("Ball Bearing 6205", "SKF 6205-2RS", "DRG-1002", "Nos", 120),
            new Item("Hydraulic Oil ISO 68", "Servo System 68", "", "Litre", 850),
            new Item("V-Belt A-52", "Fenner A52", "DRG-1004", "Nos", 40),
            new Item("Welding Electrode 3.15mm", "E6013", "", "Kg", 300),
            new Item("Safety Gloves (Leather)", "IS 6994", "", "Pair", 200),
            new Item("Motor Starter 15HP", "L&T MK1", "DRG-1007", "Nos", 5),
            new Item("PVC Pipe 2 inch", "ASTM D1785", "", "Meter", 600));

    /** The prototype's {@code NEW_ITEMS}. Zero and low stocks are deliberate (they exercise the stock warnings). */
    static final List<Item> NEW_ITEMS = List.of(
            new Item("Hex Bolt M12 x 50", "IS 1363 Gr 8.8", "DRG-1009", "Nos", 1200),
            new Item("Hex Nut M12", "IS 1363 Gr 8", "DRG-1010", "Nos", 2500),
            new Item("Flat Washer M12", "IS 2016", "", "Nos", 0),
            new Item("Copper Wire 2.5 sq mm", "FR-LSH, 1100V", "", "Meter", 640),
            new Item("MCB 32A Single Pole", "Schneider Acti9", "DRG-1013", "Nos", 18),
            new Item("Lubricating Grease EP2", "Servo Gem EP2", "", "Kg", 75),
            new Item("Cutting Oil", "Soluble, 5% emulsion", "", "Litre", 210),
            new Item("Angle Grinder Disc 4 inch", "Norton 100x3x16", "", "Nos", 6),
            new Item("Safety Helmet", "IS 2925, yellow", "", "Nos", 55),
            new Item("Safety Shoes (Steel Toe)", "IS 15298", "", "Pair", 3),
            new Item("Hydraulic Hose 1/2 inch", "SAE 100R2AT", "DRG-1019", "Meter", 90),
            new Item("Pressure Gauge 0-10 bar", "Dial 63mm, bottom entry", "DRG-1020", "Nos", 12),
            new Item("Stainless Steel Sheet 2mm", "SS304, 1250x2500", "DRG-1021", "Kg", 430),
            new Item("Mild Steel Plate 10mm", "IS 2062 E250", "DRG-1022", "Kg", 2100),
            new Item("Paint Primer Red Oxide", "IS 2074", "", "Litre", 40),
            new Item("Thinner", "Industrial grade", "", "Litre", 0),
            new Item("A4 Paper Ream", "75 GSM", "", "Nos", 120),
            new Item("Toner Cartridge", "HP 85A compatible", "", "Nos", 4),
            new Item("Proximity Sensor M18", "PNP, NO, 8mm", "DRG-1027", "Nos", 9),
            new Item("Gear Oil EP 90", "SAE 90", "", "Litre", 160));

    /**
     * One line of a sample indent.
     *
     * @param department    line department, or {@code null} for the indent's own department
     * @param stockSnapshot the stock recorded when the line was entered, or {@code null} to record the item's
     *                      current stock (the stale draft adds 30, see {@link Indent#staleStockSnapshot()})
     */
    record Line(
            String item, String department, String purpose, int quantity, String requiredDate, Integer stockSnapshot) {}

    /**
     * A sample indent. {@code creator} is the full name of a {@code DemoUsers} user, whose email becomes
     * {@code created_by}. {@code prototypeStatus} is the prototype's label ({@code Draft}, {@code Submitted},
     * {@code Pending Approval}, {@code Approved}, {@code Rejected}, {@code Cancelled}).
     */
    record Indent(
            String date,
            String time,
            String type,
            String department,
            String creator,
            String remark,
            String prototypeStatus,
            List<Line> lines) {

        boolean isDraft() {
            return "Draft".equals(prototypeStatus);
        }

        /** The one deliberately stale draft: its snapshot is higher than today's stock (SRS 9.6 demo). */
        boolean staleStockSnapshot() {
            return remark != null && remark.startsWith("Stock snapshot is stale");
        }
    }

    private static Line line(String item, String purpose, int quantity, String requiredDate) {
        return new Line(item, null, purpose, quantity, requiredDate, null);
    }

    private static Line line(String item, String department, String purpose, int quantity, String requiredDate) {
        return new Line(item, department, purpose, quantity, requiredDate, null);
    }

    /** The prototype's {@code DEMO_INDENTS} (two submitted indents, with explicit stock snapshots) and {@code SPECS}. */
    static final List<Indent> INDENTS = List.of(
            // --- DEMO_INDENTS ---
            new Indent(
                    "2026-09-24",
                    "12:59",
                    "Purchase",
                    "Production",
                    "Amit Patil",
                    null,
                    "Submitted",
                    List.of(
                            new Line("Mild Steel Rod 12mm", null, "Frame fabrication", 53, "2026-09-26", 500),
                            new Line("Safety Gloves (Leather)", null, "Shop floor", 34, "2026-09-29", 200))),
            new Indent(
                    "2026-09-24",
                    "14:43",
                    "Purchase",
                    "Stores",
                    "Soham Kale",
                    null,
                    "Submitted",
                    List.of(new Line("Motor Starter 15HP", null, "Spare", 2, "2026-09-30", 5))),
            // --- SPECS ---
            new Indent(
                    "2026-10-01",
                    "09:15",
                    "Purchase",
                    "Production",
                    "Amit Patil",
                    "Monthly raw material for fabrication line",
                    "Approved",
                    List.of(
                            line("Mild Steel Rod 12mm", "Frame fabrication", 400, "2026-10-10"),
                            line("Mild Steel Plate 10mm", "Base plates", 800, "2026-10-10"),
                            line("Welding Electrode 3.15mm", "Welding stock", 60, "2026-10-08"))),
            new Indent(
                    "2026-10-02",
                    "11:40",
                    "Maintenance",
                    "Maintenance",
                    "Neha Kulkarni",
                    null,
                    "Approved",
                    List.of(
                            line("Ball Bearing 6205", "Conveyor motor bearings", 20, "2026-10-06"),
                            line("Lubricating Grease EP2", "Preventive maintenance", 15, "2026-10-06"))),
            new Indent(
                    "2026-10-05",
                    "10:05",
                    "Consumables",
                    "Administration",
                    "Rohit Deshmukh",
                    "Office stationery top-up",
                    "Approved",
                    List.of(
                            line("A4 Paper Ream", "Office use", 40, "2026-10-12"),
                            line("Toner Cartridge", "Printer replacement", 6, "2026-10-12"))),
            new Indent(
                    "2026-10-06",
                    "14:20",
                    "Production",
                    "Production",
                    "Amit Patil",
                    "Rejected: quantity exceeds monthly budget",
                    "Rejected",
                    List.of(line("Stainless Steel Sheet 2mm", "Cladding job", 1500, "2026-10-20"))),
            new Indent(
                    "2026-10-08",
                    "08:50",
                    "Maintenance",
                    "Maintenance",
                    "Neha Kulkarni",
                    null,
                    "Approved",
                    List.of(
                            line("Hydraulic Oil ISO 68", "Press oil change", 200, "2026-10-15"),
                            line("Hydraulic Hose 1/2 inch", "Press hose replacement", 20, "2026-10-15"),
                            line("Pressure Gauge 0-10 bar", "Calibration swap", 4, "2026-10-15"))),
            new Indent(
                    "2026-10-09",
                    "16:10",
                    "Purchase",
                    "Quality Control",
                    "Sneha Joshi",
                    "Cancelled: item no longer required",
                    "Cancelled",
                    List.of(line("Pressure Gauge 0-10 bar", "Inspection bench", 2, "2026-10-18"))),
            new Indent(
                    "2026-10-12",
                    "09:30",
                    "Purchase",
                    "Stores",
                    "Vikram Rane",
                    "Safety stock replenishment",
                    "Approved",
                    List.of(
                            line("Safety Gloves (Leather)", "Stores", "Safety stock", 100, "2026-10-22"),
                            line("Safety Helmet", "Stores", "Safety stock", 30, "2026-10-22"),
                            line("Safety Shoes (Steel Toe)", "Stores", "Safety stock", 40, "2026-10-22"))),
            new Indent(
                    "2026-10-14",
                    "12:00",
                    "Production",
                    "Production",
                    "Amit Patil",
                    null,
                    "Pending Approval",
                    List.of(
                            line("Hex Bolt M12 x 50", "Assembly line", 2000, "2026-10-28"),
                            line("Hex Nut M12", "Assembly line", 2000, "2026-10-28"),
                            line("Flat Washer M12", "Assembly line (stock is zero)", 4000, "2026-10-28"))),
            new Indent(
                    "2026-10-15",
                    "15:25",
                    "Maintenance",
                    "Maintenance",
                    "Neha Kulkarni",
                    null,
                    "Pending Approval",
                    List.of(
                            line("Motor Starter 15HP", "Compressor starter failure", 1, "2026-10-19"),
                            line("MCB 32A Single Pole", "Production", "Panel replacement", 10, "2026-10-19"))),
            new Indent(
                    "2026-10-16",
                    "10:45",
                    "Consumables",
                    "Production",
                    "Sneha Joshi",
                    null,
                    "Submitted",
                    List.of(
                            line("Cutting Oil", "Lathe coolant", 100, "2026-10-24"),
                            line("Angle Grinder Disc 4 inch", "Fabrication", 50, "2026-10-24"))),
            new Indent(
                    "2026-10-19",
                    "09:00",
                    "Purchase",
                    "Production",
                    "Rohit Deshmukh",
                    "Paint shop requirement",
                    "Submitted",
                    List.of(
                            line("Paint Primer Red Oxide", "Surface coating", 80, "2026-10-30"),
                            line("Thinner", "Paint thinning (stock is zero)", 60, "2026-10-30"))),
            new Indent(
                    "2026-10-20",
                    "13:35",
                    "Maintenance",
                    "Maintenance",
                    "Vikram Rane",
                    null,
                    "Submitted",
                    List.of(
                            line("V-Belt A-52", "Blower belt", 12, "2026-10-27"),
                            line("Gear Oil EP 90", "Gearbox oil change", 60, "2026-10-27"))),
            new Indent(
                    "2026-10-22",
                    "11:10",
                    "Purchase",
                    "Quality Control",
                    "Sneha Joshi",
                    null,
                    "Draft",
                    List.of(
                            line("Proximity Sensor M18", "Gauging fixture", 8, "2026-11-05"),
                            line("Copper Wire 2.5 sq mm", "Fixture wiring", 100, "2026-11-05"))),
            new Indent(
                    "2026-10-26",
                    "09:20",
                    "Production",
                    "Production",
                    "Amit Patil",
                    "Draft: awaiting drawing confirmation",
                    "Draft",
                    List.of(line("Mild Steel Rod 12mm", "Next batch", 600, "2026-11-12"))),
            new Indent(
                    "2026-10-27",
                    "14:50",
                    "Consumables",
                    "Administration",
                    "Rohit Deshmukh",
                    null,
                    "Draft",
                    List.of(line("A4 Paper Ream", "Quarterly stock", 100, "2026-11-10"))),
            new Indent(
                    "2026-10-28",
                    "10:30",
                    "Maintenance",
                    "Stores",
                    "Vikram Rane",
                    "Stock snapshot is stale: stock changed after this draft was started",
                    "Draft",
                    List.of(line("Ball Bearing 6205", "Stores", "Spare stock", 50, "2026-11-14"))));
}
