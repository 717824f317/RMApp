package javaprograms;
import java.util.*; 
import java.time.*; 
 
class Order { 
private String orderId; 
private String buyer; 
private List<String> items; 
private double totalAmount; 
private LocalDate purchaseDate; 
 
public Order(String orderId, String buyer, List<String> items, double totalAmount, LocalDate 
purchaseDate) { 
this.orderId = orderId; 
this.buyer = buyer; 
this.items = items; 
this.totalAmount = totalAmount; 
this.purchaseDate = purchaseDate; 
} 
 
public String getOrderId() { return orderId; } 
public String getBuyer() { return buyer; } 
public List<String> getItems() { return items; } 
public double getTotalAmount() { return totalAmount; } 
public LocalDate getPurchaseDate() { return purchaseDate; } 
 
@Override 
public String toString() { 
return "Order{" + 
"orderId='" + orderId + '\'' + 
", buyer='" + buyer + '\'' + 
", items=" + items + 
", totalAmount=" + totalAmount + 
", purchaseDate=" + purchaseDate + 
'}'; 
} 
} 
class ReturnRequest { 
private String rmaId; 
private String orderId; 
private String reason; 
private String condition; 
private String status;  
@Override 
public String toString() { 
	return "ReturnRequest{" + 
			"rmaId='" + rmaId + '\'' + 
			", orderId='" + orderId + '\'' + 
			", reason='" + reason + '\'' + 
			", condition='" + condition + '\'' + 
			", status='" + status + '\'' + 
			'}'; 
}
public ReturnRequest(String rmaId, String orderId, String reason, String condition) 
{ 
this.rmaId = rmaId; 
this.orderId = orderId; 
this.reason = reason; 
this.condition = condition; 
this.status = "REQUESTED"; 
} 
public void approve() { 
if (status.equals("REQUESTED")) status = "APPROVED"; 
} 
public void deny() { 
if (status.equals("REQUESTED")) status = "DENIED"; 
} 
public void markRefunded() { 
if (status.equals("APPROVED")) status = "REFUNDED"; 
} 
public String getRmaId() { return rmaId; } 
public String getOrderId() { return orderId; } 
public String getReason() { return reason; } 
public String getCondition() { return condition; } 
public String getStatus() { return status; }
public String getString() {
return "ReturnRequest{" + 
"rmaId='" + rmaId + '\'' + 
", orderId='" + orderId + '\'' + 
", reason='" + reason + '\'' + 
", condition='" + condition + '\'' + 
", status='" + status + '\'' + 
'}'; 
} 
} 
abstract class Refund { 
protected String refundId; 
protected String rmaId; 
protected String method; 
protected double amount; 
protected LocalDate processedDate; 
 
public Refund(String refundId, String rmaId, String method, double amount) { 
this.refundId = refundId; 
this.rmaId = rmaId; 
this.method = method; 
this.amount = amount; 
} 
 
public abstract void processRefund(); // Overridden in subclasses 
 
@Override 
public String toString() { 
return "Refund{" + 
"refundId='" + refundId + '\'' + 
", rmaId='" + rmaId + '\'' + 
", method='" + method + '\'' + 
", amount=" + amount + 
", processedDate=" + processedDate + 
'}'; 
} 
} 
class CardRefund extends Refund { 
public CardRefund(String refundId, String rmaId, double amount) { 
super(refundId, rmaId, "Card", amount); 
} 
 
@Override 
public void processRefund() { 
processedDate = LocalDate.now(); 
System.out.println("Processing Card Refund of Rs." + amount + " for RMA " + rmaId); 
} 
} 
 
class WalletRefund extends Refund { 
public WalletRefund(String refundId, String rmaId, double amount) { 
super(refundId, rmaId, "Wallet", amount); 
} 
 
@Override 
public void processRefund() { 
processedDate = LocalDate.now(); 
System.out.println("Processing Wallet Refund of Rs." + amount + " for RMA " + rmaId); 
} 
} 
class RMAService { 
private Map<String, Order> orders = new HashMap<>(); 
private Map<String, ReturnRequest> rmaRequests = new HashMap<>(); 
private List<Refund> refunds = new ArrayList<>(); 
 
public void addOrder(Order order) { 
orders.put(order.getOrderId(), order); 
} 
public ReturnRequest createRMA(String orderId, String reason, String condition) { 
String rmaId = "RMA" + (rmaRequests.size() + 1); 
ReturnRequest rma = new ReturnRequest(rmaId, orderId, reason, condition); 
rmaRequests.put(rmaId, rma); 
return rma; 
} 
 
public ReturnRequest createRMA(String orderId, String reason, String condition, String 
photoProof) { 
System.out.println("Photo proof attached: " + photoProof); 
return createRMA(orderId, reason, condition); 
} 
public void inspectItem(String rmaId) { 
ReturnRequest rma = rmaRequests.get(rmaId); 
if (rma != null) { 
if (rma.getCondition().equalsIgnoreCase("Good")) rma.approve(); 
else rma.deny(); 
} 
} 
public void processRefund(String rmaId, String type) { 
ReturnRequest rma = rmaRequests.get(rmaId); 
if (rma != null && rma.getStatus().equals("APPROVED")) { 
double amount = orders.get(rma.getOrderId()).getTotalAmount(); 
Refund refund; 
if (type.equalsIgnoreCase("Card")) { 
refund = new CardRefund("RF" + (refunds.size() + 1), rmaId, amount); 
} else { 
refund = new WalletRefund("RF" + (refunds.size() + 1), rmaId, amount); 
} 
refund.processRefund(); 
refunds.add(refund); 
rma.markRefunded(); 
} 
} 
public void printSummary() { 
System.out.println("\n--- Daily RMA Summary ---"); 
rmaRequests.values().forEach(System.out::println); 
 
System.out.println("\n--- Daily Refund Summary ---"); 
refunds.forEach(System.out::println); 
} 
} 
public class RMAppMain { 
public static void main(String[] args) { 
RMAService service = new RMAService(); 
Order o1 = new Order("O1", "Raj", Arrays.asList("Shoes", "Shirt"), 1500.0, 
LocalDate.now().minusDays(5)); 
Order o2 = new Order("O2", "Priya", Arrays.asList("Watch"), 3000.0, 
LocalDate.now().minusDays(2)); 
service.addOrder(o1); 
service.addOrder(o2); 
ReturnRequest r1 = service.createRMA("O1", "Size issue", "Good"); 
ReturnRequest r2 = service.createRMA("O2", "Broken strap", "Damaged", "photo.jpg"); 
 
service.inspectItem(r1.getRmaId()); 
service.inspectItem(r2.getRmaId()); 
 
service.processRefund(r1.getRmaId(), "Card"); 
service.processRefund(r2.getRmaId(), "Wallet"); 
 
service.printSummary(); 
} 
}
