// ==================== ENUMERATIONS ====================

enum PlotType {
    RES_5_MARLA(4_000_000),
    RES_10_MARLA(7_500_000),
    RES_1_KANAL(14_000_000),
    COMM_SHOP(3_000_000),
    COMM_OFFICE(5_000_000),
    PARKING(200_000);
    
    private final double basePrice;
    
    PlotType(double basePrice) {
        this.basePrice = basePrice;
    }
    
    public double getBasePrice() {
        return basePrice;
    }
}

enum ShapeType {
    RECTANGLE,
    TRAPEZOID,
    L_SHAPE
}

// ==================== PLOT CLASSES ====================

class Plot {
    protected String id;
    protected PlotType type;
    protected ShapeType shape;
    protected double[] dimensions;
    protected double area;
    protected double price;
    protected boolean available;
    
    public Plot(String id, PlotType type, ShapeType shape, double[] dimensions) {
        this.id = id;
        this.type = type;
        this.shape = shape;
        this.dimensions = dimensions;
        this.area = computeArea();
        this.price = calculatePrice();
        this.available = true;
    }
    
    protected double calculatePrice() {
        return type.getBasePrice();
    }
    
    public double computeArea() {
        switch (shape) {
            case RECTANGLE:
                return dimensions[0] * dimensions[1];
            case TRAPEZOID:
                return ((dimensions[0] + dimensions[1]) / 2.0) * dimensions[2];
            case L_SHAPE:
                return (dimensions[0] * dimensions[1]) + (dimensions[2] * dimensions[3]);
            default:
                return 0;
        }
    }
    
    public boolean book() {
        if (!available) {
            return false;
        }
        available = false;
        return true;
    }
    
    public void cancel() {
        available = true;
    }
    
    public String getSummary() {
        return String.format("%s | %s | %.1f sq | %,.0f PKR | %s",
            id, type, area, price, available ? "Available" : "Booked");
    }
    
    public String getId() { return id; }
    public PlotType getType() { return type; }
    public boolean isAvailable() { return available; }
    public double getArea() { return area; }
}

class CornerPlot extends Plot {
    private double secondFrontage;
    
    public CornerPlot(String id, PlotType type, ShapeType shape, double[] dimensions, double secondFrontage) {
        super(id, type, shape, dimensions);
        this.secondFrontage = secondFrontage;
        this.area = computeArea();
        this.price = calculatePrice();
    }
    
    @Override
    protected double calculatePrice() {
        return type.getBasePrice() * 1.08; // 8% corner premium
    }
    
    @Override
    public double computeArea() {
        // For corner plots, use dual frontage
        if (shape == ShapeType.RECTANGLE) {
            return (dimensions[0] + secondFrontage) * dimensions[1] / 2.0;
        }
        return super.computeArea() * 1.05; // 5% more area for corner
    }
    
    @Override
    public String getSummary() {
        return String.format("%s | %s CORNER | %.1f sq | %,.0f PKR | %s",
            id, type, area, price, available ? "Available" : "Booked");
    }
}

// ==================== PARK CLASS ====================

class Park {
    private String name;
    private ShapeType shape;
    private double[] dimensions;
    private double area;
    
    public Park(String name, ShapeType shape, double[] dimensions) {
        this.name = name;
        this.shape = shape;
        this.dimensions = dimensions;
        this.area = computeArea();
    }
    
    public double computeArea() {
        switch (shape) {
            case RECTANGLE:
                return dimensions[0] * dimensions[1];
            case TRAPEZOID:
                return ((dimensions[0] + dimensions[1]) / 2.0) * dimensions[2];
            case L_SHAPE:
                return (dimensions[0] * dimensions[1]) + (dimensions[2] * dimensions[3]);
            default:
                return 0;
        }
    }
    
    public String getSummary() {
        return String.format("%s (%s, %.1f sq)", name, shape, area);
    }
}

// ==================== SHOP CLASS ====================

class Shop {
    private String id;
    private double price;
    private boolean available;
    
    public Shop(String id) {
        this.id = id;
        this.price = PlotType.COMM_SHOP.getBasePrice();
        this.available = true;
    }
    
    public boolean book() {
        if (!available) return false;
        available = false;
        return true;
    }
    
    public void cancel() {
        available = true;
    }
    
    public String getSummary() {
        return String.format("%s | %,.0f PKR | %s", 
            id, price, available ? "Available" : "Booked");
    }
    
    public boolean isAvailable() { return available; }
    public String getId() { return id; }
}

// ==================== COMMERCIAL MARKET CLASS ====================

class CommercialMarket {
    private Shop[] shops;
    private int shopCount;
    
    public CommercialMarket(int capacity) {
        shops = new Shop[capacity];
        shopCount = 0;
    }
    
    public void addShop(Shop shop) {
        if (shopCount >= shops.length) {
            // Manual array growth
            Shop[] newShops = new Shop[shops.length * 2];
            for (int i = 0; i < shopCount; i++) {
                newShops[i] = shops[i];
            }
            shops = newShops;
        }
        shops[shopCount++] = shop;
    }
    
    public Shop[] findVacantShops() {
        // Two-pass filtering
        int count = 0;
        for (int i = 0; i < shopCount; i++) {
            if (shops[i].isAvailable()) count++;
        }
        
        Shop[] vacant = new Shop[count];
        int idx = 0;
        for (int i = 0; i < shopCount; i++) {
            if (shops[i].isAvailable()) {
                vacant[idx++] = shops[i];
            }
        }
        return vacant;
    }
    
    public int countVacant() {
        int count = 0;
        for (int i = 0; i < shopCount; i++) {
            if (shops[i].isAvailable()) count++;
        }
        return count;
    }
    
    public void printShops() {
        System.out.println("  Market Shops:");
        for (int i = 0; i < shopCount; i++) {
            System.out.println("    " + shops[i].getSummary());
        }
    }
    
    public int getShopCount() { return shopCount; }
}

// ==================== BLOCK CLASS ====================

class Block {
    private String name;
    private Plot[][] plots;
    private Park[] parks;
    private int parkCount;
    private CommercialMarket market;
    
    public Block(String name, int[] streetLengths) {
        this.name = name;
        this.plots = new Plot[streetLengths.length][];
        this.parks = new Park[2];
        this.parkCount = 0;
        this.market = new CommercialMarket(20);
        
        initializePlots(streetLengths);
    }
    
    private void initializePlots(int[] streetLengths) {
        for (int street = 0; street < streetLengths.length; street++) {
            int length = streetLengths[street];
            plots[street] = new Plot[length];
            
            // Determine plot type based on street (1-indexed)
            PlotType plotType;
            ShapeType shape;
            double[] dims;
            
            switch (street + 1) {
                case 1:
                    plotType = PlotType.RES_5_MARLA;
                    shape = ShapeType.RECTANGLE;
                    dims = new double[]{25, 50};
                    break;
                case 2:
                    plotType = PlotType.RES_10_MARLA;
                    shape = ShapeType.RECTANGLE;
                    dims = new double[]{30, 60};
                    break;
                case 3:
                    plotType = PlotType.RES_1_KANAL;
                    shape = ShapeType.TRAPEZOID;
                    dims = new double[]{40, 50, 35};
                    break;
                case 4:
                    plotType = PlotType.COMM_SHOP;
                    shape = ShapeType.RECTANGLE;
                    dims = new double[]{20, 40};
                    break;
                case 5:
                    plotType = PlotType.COMM_OFFICE;
                    shape = ShapeType.RECTANGLE;
                    dims = new double[]{25, 50};
                    break;
                default:
                    plotType = PlotType.RES_5_MARLA;
                    shape = ShapeType.RECTANGLE;
                    dims = new double[]{25, 50};
            }
            
            for (int plotNum = 0; plotNum < length; plotNum++) {
                String id = String.format("%d-%03d", street + 1, plotNum + 1);
                
                // Every 5th plot is PARKING
                if ((plotNum + 1) % 5 == 0) {
                    plots[street][plotNum] = new Plot(id, PlotType.PARKING, 
                        ShapeType.RECTANGLE, new double[]{10, 20});
                }
                // Every 4th plot on streets 1-3 is CornerPlot
                else if (street < 3 && (plotNum + 1) % 4 == 0) {
                    plots[street][plotNum] = new CornerPlot(id, plotType, shape, dims, 10);
                }
                else {
                    plots[street][plotNum] = new Plot(id, plotType, shape, dims);
                }
            }
        }
    }
    
    public void addPark(Park park) {
        if (parkCount < parks.length) {
            parks[parkCount++] = park;
        }
    }
    
    public Plot findPlot(String id) {
        for (int i = 0; i < plots.length; i++) {
            for (int j = 0; j < plots[i].length; j++) {
                if (plots[i][j].getId().equals(id)) {
                    return plots[i][j];
                }
            }
        }
        return null;
    }
    
    public boolean bookPlot(String id) {
        Plot plot = findPlot(id);
        if (plot != null) {
            return plot.book();
        }
        return false;
    }
    
    public boolean cancelBooking(String id) {
        Plot plot = findPlot(id);
        if (plot != null) {
            plot.cancel();
            return true;
        }
        return false;
    }
    
    public int countAvailable() {
        int count = 0;
        for (int i = 0; i < plots.length; i++) {
            for (int j = 0; j < plots[i].length; j++) {
                if (plots[i][j].isAvailable()) count++;
            }
        }
        return count;
    }
    
    public int countAvailableByType(PlotType type) {
        int count = 0;
        for (int i = 0; i < plots.length; i++) {
            for (int j = 0; j < plots[i].length; j++) {
                if (plots[i][j].getType() == type && plots[i][j].isAvailable()) {
                    count++;
                }
            }
        }
        return count;
    }
    
    public void printStreetLayout() {
        System.out.println("Street Layout for " + name + ":");
        for (int i = 0; i < plots.length; i++) {
            System.out.print("  Street " + (i + 1) + ": ");
            for (int j = 0; j < plots[i].length; j++) {
                System.out.print("[" + (plots[i][j].isAvailable() ? "A" : "X") + "] ");
            }
            System.out.println();
        }
    }
    
    public void printPlotDetails() {
        System.out.println("Plot Details for " + name + ":");
        for (int i = 0; i < plots.length; i++) {
            for (int j = 0; j < plots[i].length; j++) {
                System.out.println("  " + plots[i][j].getSummary());
            }
        }
    }
    
    public void printAmenities() {
        System.out.println("Amenities in " + name + ":");
        System.out.println("  Parks:");
        for (int i = 0; i < parkCount; i++) {
            System.out.println("    " + parks[i].getSummary());
        }
        System.out.println("  Commercial Market: " + market.getShopCount() + 
            " shops, " + market.countVacant() + " vacant");
    }
    
    public String getName() { return name; }
    public CommercialMarket getMarket() { return market; }
    public Plot[][] getPlots() { return plots; }
}

// ==================== HOUSING SOCIETY CLASS ====================

class HousingSociety {
    private String name;
    private Block[] blocks;
    private int blockCount;
    
    public HousingSociety(String name, int initialCapacity) {
        this.name = name;
        this.blocks = new Block[initialCapacity];
        this.blockCount = 0;
    }
    
    public void addBlock(Block block) {
        if (blockCount >= blocks.length) {
            // Manual array growth
            Block[] newBlocks = new Block[blocks.length * 2];
            for (int i = 0; i < blockCount; i++) {
                newBlocks[i] = blocks[i];
            }
            blocks = newBlocks;
        }
        blocks[blockCount++] = block;
    }
    
    public void addBlockWithCustomStreets(String blockName, int[] streetLengths) {
        Block block = new Block(blockName, streetLengths);
        addBlock(block);
    }
    
    public Block findBlock(String blockName) {
        for (int i = 0; i < blockCount; i++) {
            if (blocks[i].getName().equals(blockName)) {
                return blocks[i];
            }
        }
        return null;
    }
    
    public boolean bookPlot(String blockName, String plotId) {
        Block block = findBlock(blockName);
        if (block != null) {
            return block.bookPlot(plotId);
        }
        return false;
    }
    
    public boolean cancelBooking(String blockName, String plotId) {
        Block block = findBlock(blockName);
        if (block != null) {
            return block.cancelBooking(plotId);
        }
        return false;
    }
    
    public int getTotalsByType(PlotType type) {
        int count = 0;
        for (int i = 0; i < blockCount; i++) {
            Plot[][] plots = blocks[i].getPlots();
            for (int j = 0; j < plots.length; j++) {
                for (int k = 0; k < plots[j].length; k++) {
                    if (plots[j][k].getType() == type) count++;
                }
            }
        }
        return count;
    }
    
    public int getAvailableByType(PlotType type) {
        int count = 0;
        for (int i = 0; i < blockCount; i++) {
            count += blocks[i].countAvailableByType(type);
        }
        return count;
    }
    
    public void printReport() {
        System.out.println("\n========================================");
        System.out.println("SOCIETY: " + name);
        System.out.println("========================================");
        
        for (int i = 0; i < blockCount; i++) {
            System.out.println("\n--- " + blocks[i].getName() + " ---");
            blocks[i].printStreetLayout();
        }
    }
    
    public String getName() { return name; }
    public Block[] getBlocks() { return blocks; }
    public int getBlockCount() { return blockCount; }
}

// ==================== CITY HOUSING CLASS ====================

class CityHousing {
    private String cityName;
    private HousingSociety[] societies;
    private int societyCount;
    
    public CityHousing(String cityName, int initialCapacity) {
        this.cityName = cityName;
        this.societies = new HousingSociety[initialCapacity];
        this.societyCount = 0;
    }
    
    public void addSociety(HousingSociety society) {
        if (societyCount >= societies.length) {
            // Manual array growth
            HousingSociety[] newSocieties = new HousingSociety[societies.length * 2];
            for (int i = 0; i < societyCount; i++) {
                newSocieties[i] = societies[i];
            }
            societies = newSocieties;
        }
        societies[societyCount++] = society;
    }
    
    public HousingSociety findSociety(String name) {
        for (int i = 0; i < societyCount; i++) {
            if (societies[i].getName().equals(name)) {
                return societies[i];
            }
        }
        return null;
    }
    
    public boolean bookPlot(String societyName, String blockName, String plotId) {
        HousingSociety society = findSociety(societyName);
        if (society != null) {
            return society.bookPlot(blockName, plotId);
        }
        return false;
    }
    
    public boolean cancelBooking(String societyName, String blockName, String plotId) {
        HousingSociety society = findSociety(societyName);
        if (society != null) {
            return society.cancelBooking(blockName, plotId);
        }
        return false;
    }
    
    public String findFirstAvailableKanalCorner() {
        for (int i = 0; i < societyCount; i++) {
            HousingSociety society = societies[i];
            for (int j = 0; j < society.getBlockCount(); j++) {
                Block block = society.getBlocks()[j];
                Plot[][] plots = block.getPlots();
                
                for (int k = 0; k < plots.length; k++) {
                    for (int l = 0; l < plots[k].length; l++) {
                        Plot plot = plots[k][l];
                        if (plot instanceof CornerPlot && 
                            plot.getType() == PlotType.RES_1_KANAL && 
                            plot.isAvailable()) {
                            return String.format("%s > %s > Plot %s (%s CORNER, area %.1f sq, %,.0f PKR)",
                                society.getName(), block.getName(), plot.getId(), 
                                plot.getType(), plot.getArea(), plot.price);
                        }
                    }
                }
            }
        }
        return "No available RES_1_KANAL corner plots found.";
    }
    
    public void printCityReport() {
        System.out.println("\n########################################");
        System.out.println("CITY: " + cityName);
        System.out.println("########################################");
        
        for (int i = 0; i < societyCount; i++) {
            societies[i].printReport();
        }
    }
    
    public String getCityName() { return cityName; }
}

// ==================== DEMO CLASSES ====================

class PlotDemo {
    public static void main(String[] args) {
        System.out.println("=== PLOT DEMO ===\n");
        
        // Regular plot
        Plot regularPlot = new Plot("1-001", PlotType.RES_5_MARLA, 
            ShapeType.RECTANGLE, new double[]{25, 50});
        System.out.println("Regular Plot: " + regularPlot.getSummary());
        
        // Corner plot
        CornerPlot cornerPlot = new CornerPlot("3-004", PlotType.RES_1_KANAL, 
            ShapeType.TRAPEZOID, new double[]{40, 50, 35}, 10);
        System.out.println("Corner Plot: " + cornerPlot.getSummary());
        
        // Booking
        System.out.println("\nBooking regular plot...");
        regularPlot.book();
        System.out.println("After booking: " + regularPlot.getSummary());
        
        // Try to book again
        System.out.println("\nTrying to book again...");
        boolean success = regularPlot.book();
        System.out.println("Booking " + (success ? "successful" : "failed"));
        
        // Cancel
        System.out.println("\nCancelling booking...");
        regularPlot.cancel();
        System.out.println("After cancellation: " + regularPlot.getSummary());
    }
}

class CityDemo {
    public static void main(String[] args) {
        System.out.println("=== LAHORE HOUSING SOCIETY MANAGEMENT SYSTEM ===\n");
        
        // Create Lahore city
        CityHousing lahore = new CityHousing("Lahore", 5);
        
        // Create LDA Avenue 1
        HousingSociety lda1 = new HousingSociety("LDA Avenue 1", 5);
        int[] defaultStreets = {10, 11, 12, 13, 14};
        
        // Add blocks to LDA Avenue 1
        Block blockA1 = new Block("Block A", defaultStreets);
        blockA1.addPark(new Park("Central Park", ShapeType.RECTANGLE, new double[]{100, 150}));
        blockA1.addPark(new Park("Kids Park", ShapeType.RECTANGLE, new double[]{50, 75}));
        for (int i = 1; i <= 15; i++) {
            blockA1.getMarket().addShop(new Shop("Shop-" + String.format("%02d", i)));
        }
        lda1.addBlock(blockA1);
        
        Block blockB1 = new Block("Block B", defaultStreets);
        blockB1.addPark(new Park("Green Park", ShapeType.RECTANGLE, new double[]{80, 120}));
        for (int i = 1; i <= 12; i++) {
            blockB1.getMarket().addShop(new Shop("Shop-" + String.format("%02d", i)));
        }
        lda1.addBlock(blockB1);
        
        Block blockC1 = new Block("Block C", defaultStreets);
        blockC1.addPark(new Park("Family Park", ShapeType.RECTANGLE, new double[]{90, 130}));
        for (int i = 1; i <= 18; i++) {
            blockC1.getMarket().addShop(new Shop("Shop-" + String.format("%02d", i)));
        }
        lda1.addBlock(blockC1);
        
        // Create LDA Avenue 2
        HousingSociety lda2 = new HousingSociety("LDA Avenue 2", 5);
        
        Block blockA2 = new Block("Block A", defaultStreets);
        blockA2.addPark(new Park("Main Park", ShapeType.RECTANGLE, new double[]{110, 160}));
        for (int i = 1; i <= 14; i++) {
            blockA2.getMarket().addShop(new Shop("Shop-" + String.format("%02d", i)));
        }
        lda2.addBlock(blockA2);
        
        Block blockB2 = new Block("Block B", defaultStreets);
        blockB2.addPark(new Park("Community Park", ShapeType.RECTANGLE, new double[]{85, 125}));
        for (int i = 1; i <= 16; i++) {
            blockB2.getMarket().addShop(new Shop("Shop-" + String.format("%02d", i)));
        }
        lda2.addBlock(blockB2);
        
        Block blockC2 = new Block("Block C", defaultStreets);
        blockC2.addPark(new Park("Sports Park", ShapeType.RECTANGLE, new double[]{95, 140}));
        for (int i = 1; i <= 20; i++) {
            blockC2.getMarket().addShop(new Shop("Shop-" + String.format("%02d", i)));
        }
        lda2.addBlock(blockC2);
        
        // Add societies to city
        lahore.addSociety(lda1);
        lahore.addSociety(lda2);
        
        // Print initial reports
        lahore.printCityReport();
        
        // Workflow demonstration
        System.out.println("\n\n=== WORKFLOW DEMONSTRATION ===");
        
        // 1. Book plot 3-007 in LDA Avenue 1, Block A
        System.out.println("\n1. Booking plot 3-007 in LDA Avenue 1, Block A...");
        boolean booked = lahore.bookPlot("LDA Avenue 1", "Block A", "3-007");
        System.out.println("Booking " + (booked ? "successful" : "failed"));
        blockA1.printStreetLayout();
        
        // 2. Try to book same plot again
        System.out.println("\n2. Attempting to book the same plot again...");
        booked = lahore.bookPlot("LDA Avenue 1", "Block A", "3-007");
        System.out.println("Booking " + (booked ? "successful (ERROR!)" : "failed (correct)"));
        
        // 3. Cancel booking
        System.out.println("\n3. Cancelling booking for plot 3-007...");
        boolean cancelled = lahore.cancelBooking("LDA Avenue 1", "Block A", "3-007");
        System.out.println("Cancellation " + (cancelled ? "successful" : "failed"));
        blockA1.printStreetLayout();
        
        // 4. Search for first available RES_1_KANAL corner plot in LDA Avenue 2
        System.out.println("\n4. Searching for first available RES_1_KANAL corner plot in LDA Avenue 2...");
        String result = lahore.findFirstAvailableKanalCorner();
        System.out.println("Result: " + result);
        
        // 5. List first three vacant shops in Block C market of LDA Avenue 1
        System.out.println("\n5. First three vacant shops in LDA Avenue 1, Block C market:");
        Shop[] vacantShops = blockC1.getMarket().findVacantShops();
        for (int i = 0; i < Math.min(3, vacantShops.length); i++) {
            System.out.println("   " + vacantShops[i].getSummary());
        }
        
        // Print amenities for a block
        System.out.println("\n6. Amenities in LDA Avenue 1, Block A:");
        blockA1.printAmenities();
        
        System.out.println("\n\n=== DEMO COMPLETE ===");
    }
}