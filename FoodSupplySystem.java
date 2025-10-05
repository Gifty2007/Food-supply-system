package javaexp;
import java.util.*;

//---------------------- Supplier ----------------------
class Supplier {
 private int supplierId;
 private String name;
 private String contactInfo;

 public Supplier(int supplierId, String name, String contactInfo) {
     this.supplierId = supplierId;
     this.name = name;
     this.contactInfo = contactInfo;
 }

 public int getSupplierId() { return supplierId; }
 public String getName() { return name; }
 public String getContactInfo() { return contactInfo; }

 @Override
 public String toString() {
     return supplierId + " - " + name + " (" + contactInfo + ")";
 }
}

//---------------------- Item ----------------------
class Item {
 private int itemId;
 private String name;
 private double unitPrice;

 public Item(int itemId, String name, double unitPrice) {
     this.itemId = itemId;
     this.name = name;
     this.unitPrice = unitPrice;
 }

 public int getItemId() { return itemId; }
 public String getName() { return name; }
 public double getUnitPrice() { return unitPrice; }

 @Override
 public String toString() {
     return itemId + " - " + name + " (₹" + unitPrice + ")";
 }
}

//---------------------- PurchaseOrderLine ----------------------
class PurchaseOrderLine {
 private int lineId;
 private Item item;
 private int quantity;

 public PurchaseOrderLine(int lineId, Item item, int quantity) {
     this.lineId = lineId;
     this.item = item;
     this.quantity = quantity;
 }

 public Item getItem() { return item; }
 public int getQuantity() { return quantity; }

 @Override
 public String toString() {
     return "Line " + lineId + ": " + item.getName() + " x " + quantity;
 }
}

//---------------------- PurchaseOrder ----------------------
class PurchaseOrder {
 private int orderId;
 private Supplier supplier;
 private List<PurchaseOrderLine> orderLines = new ArrayList<>();

 public PurchaseOrder(int orderId, Supplier supplier) {
     this.orderId = orderId;
     this.supplier = supplier;
 }

 public int getOrderId() { return orderId; }
 public Supplier getSupplier() { return supplier; }
 public List<PurchaseOrderLine> getOrderLines() { return orderLines; }

 public void addOrderLine(PurchaseOrderLine line) {
     orderLines.add(line);
 }

 @Override
 public String toString() {
     return "PO#" + orderId + " Supplier: " + supplier.getName();
 }
}

//---------------------- GoodsReceipt ----------------------
class GoodsReceipt {
 private int receiptId;
 private PurchaseOrderLine orderLine;
 private int receivedQty;

 public GoodsReceipt(int receiptId, PurchaseOrderLine orderLine, int receivedQty) {
     this.receiptId = receiptId;
     this.orderLine = orderLine;
     this.receivedQty = receivedQty;
 }

 public int getReceiptId() { return receiptId; }
 public int getReceivedQty() { return receivedQty; }
 public PurchaseOrderLine getOrderLine() { return orderLine; }

 @Override
 public String toString() {
     return "Receipt#" + receiptId + " Item: " + orderLine.getItem().getName() + " Received: " + receivedQty;
 }
}

//---------------------- InspectionLot ----------------------
class InspectionLot {
 private int lotId;
 private GoodsReceipt receipt;
 private int acceptedQty;
 private int rejectedQty;
 private String rejectionReason;

 public InspectionLot(int lotId, GoodsReceipt receipt, int acceptedQty, int rejectedQty, String reason) {
     this.lotId = lotId;
     this.receipt = receipt;
     this.acceptedQty = acceptedQty;
     this.rejectedQty = rejectedQty;
     this.rejectionReason = reason;
 }

 public int getAcceptedQty() { return acceptedQty; }
 public int getRejectedQty() { return rejectedQty; }
 public GoodsReceipt getReceipt() { return receipt; }

 public void showInspectionResult() {
     System.out.println("Inspection Lot " + lotId +
             ": Accepted = " + acceptedQty +
             ", Rejected = " + rejectedQty +
             ", Reason = " + rejectionReason);
 }
}

//---------------------- Main System ----------------------
public class FoodSupplySystem {
 private static Scanner sc = new Scanner(System.in);
 private static List<Supplier> suppliers = new ArrayList<>();
 private static List<Item> items = new ArrayList<>();
 private static List<PurchaseOrder> orders = new ArrayList<>();
 private static List<GoodsReceipt> receipts = new ArrayList<>();
 private static List<InspectionLot> inspections = new ArrayList<>();
 private static Map<Item, Integer> inventory = new HashMap<>();

 public static void main(String[] args) {
     while (true) {
         System.out.println("\n=== Food Supply Procurement System ===");
         System.out.println("1. Add Supplier");
         System.out.println("2. Add Item");
         System.out.println("3. Create Purchase Order");
         System.out.println("4. Receive Goods");
         System.out.println("5. Create Inspection");
         System.out.println("6. Record Acceptance/Rejection");
         System.out.println("7. Inventory Summary");
         System.out.println("8. Exit");
         System.out.print("Enter choice: ");
         int choice = sc.nextInt();

         switch (choice) {
             case 1 -> addSupplier();
             case 2 -> addItem();
             case 3 -> createPurchaseOrder();
             case 4 -> receiveGoods();
             case 5 -> createInspection();
             case 6 -> recordAcceptanceRejection();
             case 7 -> showInventory();
             case 8 -> System.exit(0);
             default -> System.out.println("Invalid Choice!");
         }
     }
 }

 private static void addSupplier() {
     System.out.print("Enter Supplier Id, Name, Contact: ");
     int id = sc.nextInt();
     String name = sc.next();
     String contact = sc.next();
     suppliers.add(new Supplier(id, name, contact));
     System.out.println("Supplier added.");
 }

 private static void addItem() {
     System.out.print("Enter Item Id, Name, Price: ");
     int id = sc.nextInt();
     String name = sc.next();
     double price = sc.nextDouble();
     Item it = new Item(id, name, price);
     items.add(it);
     inventory.put(it, 0);
     System.out.println("Item added.");
 }

 private static void createPurchaseOrder() {
     if (suppliers.isEmpty()) {
         System.out.println("Add suppliers first!");
         return;
     }
     System.out.print("Enter Order Id and Supplier Id: ");
     int oid = sc.nextInt();
     int sid = sc.nextInt();
     Supplier sup = suppliers.stream().filter(s -> s.getSupplierId() == sid).findFirst().orElse(null);
     if (sup == null) {
         System.out.println("Invalid Supplier!");
         return;
     }
     PurchaseOrder po = new PurchaseOrder(oid, sup);

     System.out.print("Enter Item Id and Qty: ");
     int iid = sc.nextInt();
     int qty = sc.nextInt();
     Item it = items.stream().filter(i -> i.getItemId() == iid).findFirst().orElse(null);
     if (it != null) {
         po.addOrderLine(new PurchaseOrderLine(1, it, qty));
         orders.add(po);
         System.out.println("Purchase Order Created: " + po);
     } else {
         System.out.println("Invalid Item Id!");
     }
 }

 private static void receiveGoods() {
     if (orders.isEmpty()) {
         System.out.println("No Orders Available!");
         return;
     }
     System.out.print("Enter Order Id to receive: ");
     int oid = sc.nextInt();
     PurchaseOrder po = orders.stream().filter(o -> o.getOrderId() == oid).findFirst().orElse(null);
     if (po == null) {
         System.out.println("Invalid Order!");
         return;
     }
     for (PurchaseOrderLine line : po.getOrderLines()) {
         System.out.print("Enter received quantity for " + line.getItem().getName() + ": ");
         int qty = sc.nextInt();
         GoodsReceipt gr = new GoodsReceipt(receipts.size() + 1, line, qty);
         receipts.add(gr);
         System.out.println("Goods Received: " + gr);
     }
 }

 private static void createInspection() {
     if (receipts.isEmpty()) {
         System.out.println("No Receipts Available!");
         return;
     }
     System.out.print("Enter Receipt Id for Inspection: ");
     int rid = sc.nextInt();
     GoodsReceipt gr = receipts.stream()
             .filter(r -> r.getReceiptId() == rid)
             .findFirst()
             .orElse(null);
     if (gr == null) {
         System.out.println("Invalid Receipt!");
         return;
     }
     System.out.print("Enter accepted quantity: ");
     int acc = sc.nextInt();
     int rej = gr.getReceivedQty() - acc;
     System.out.print("Enter rejection reason: ");
     String reason = sc.next();
     InspectionLot il = new InspectionLot(inspections.size() + 1, gr, acc, rej, reason);
     inspections.add(il);
     il.showInspectionResult();
 }

 private static void recordAcceptanceRejection() {
     if (inspections.isEmpty()) {
         System.out.println("No Inspections Recorded!");
         return;
     }
     for (InspectionLot il : inspections) {
         il.showInspectionResult();
         Item it = il.getReceipt().getOrderLine().getItem();
         int currentStock = inventory.getOrDefault(it, 0);
         inventory.put(it, currentStock + il.getAcceptedQty());
     }
     System.out.println("Stock updated based on inspections.");
 }

 private static void showInventory() {
     System.out.println("=== Inventory Summary ===");
     for (Map.Entry<Item, Integer> entry : inventory.entrySet()) {
         System.out.println(entry.getKey().getName() + " -> Stock: " + entry.getValue());
     }
 }
}
