import java.util.*;

// ===================== MAIN =====================
public class Main {
    public static void main(String[] args) {

        Order order = new Order();

        order.addItem("Ноутбук", 1, 350000);
        order.addItem("Мышь", 1, 5000);

        // ===== СКИДКА =====
        DiscountCalculator discountCalculator = new DiscountCalculator();
        discountCalculator.addRule(new PercentageDiscount(10));
        double discount = discountCalculator.calculate(order.getSubtotal());
        order.setDiscount(discount);

        // ===== ОПЛАТА И ДОСТАВКА =====
        order.setPaymentMethod(new CreditCardPayment());
        order.setDeliveryMethod(new CourierDelivery());

        // ===== УВЕДОМЛЕНИЕ =====
        INotification notification = new EmailNotification();

        order.processOrder();
        notification.sendNotification("Ваш заказ успешно оформлен!");
    }
}

// ===================== ORDER =====================
class Order {
    private List<OrderItem> items = new ArrayList<>();
    private IPayment paymentMethod;
    private IDelivery deliveryMethod;
    private double discount;

    public void addItem(String name, int quantity, double price) {
        items.add(new OrderItem(name, quantity, price));
    }

    public double getSubtotal() {
        return items.stream()
                .mapToDouble(OrderItem::getTotalPrice)
                .sum();
    }

    public double calculateTotal() {
        return getSubtotal() - discount;
    }

    public void setDiscount(double discount) {
        this.discount = discount;
    }

    public void setPaymentMethod(IPayment paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public void setDeliveryMethod(IDelivery deliveryMethod) {
        this.deliveryMethod = deliveryMethod;
    }

    public void processOrder() {
        double total = calculateTotal();
        paymentMethod.processPayment(total);
        deliveryMethod.deliverOrder(this);
    }
}

// ===================== ORDER ITEM =====================
class OrderItem {
    private String name;
    private int quantity;
    private double price;

    public OrderItem(String name, int quantity, double price) {
        this.name = name;
        this.quantity = quantity;
        this.price = price;
    }

    public double getTotalPrice() {
        return quantity * price;
    }
}

// ===================== PAYMENT =====================
interface IPayment {
    void processPayment(double amount);
}

class CreditCardPayment implements IPayment {
    @Override
    public void processPayment(double amount) {
        System.out.println("Оплата картой: " + amount);
    }
}

class PayPalPayment implements IPayment {
    @Override
    public void processPayment(double amount) {
        System.out.println("Оплата через PayPal: " + amount);
    }
}

class BankTransferPayment implements IPayment {
    @Override
    public void processPayment(double amount) {
        System.out.println("Банковский перевод: " + amount);
    }
}

// ===================== DELIVERY =====================
interface IDelivery {
    void deliverOrder(Order order);
}

class CourierDelivery implements IDelivery {
    @Override
    public void deliverOrder(Order order) {
        System.out.println("Доставка курьером");
    }
}

class PostDelivery implements IDelivery {
    @Override
    public void deliverOrder(Order order) {
        System.out.println("Доставка почтой");
    }
}

class PickUpPointDelivery implements IDelivery {
    @Override
    public void deliverOrder(Order order) {
        System.out.println("Самовывоз из пункта выдачи");
    }
}

// ===================== NOTIFICATION =====================
interface INotification {
    void sendNotification(String message);
}

class EmailNotification implements INotification {
    @Override
    public void sendNotification(String message) {
        System.out.println("Email: " + message);
    }
}

class SmsNotification implements INotification {
    @Override
    public void sendNotification(String message) {
        System.out.println("SMS: " + message);
    }
}

// ===================== DISCOUNT =====================
interface IDiscountRule {
    double calculateDiscount(double total);
}

class PercentageDiscount implements IDiscountRule {
    private double percent;

    public PercentageDiscount(double percent) {
        this.percent = percent;
    }

    @Override
    public double calculateDiscount(double total) {
        return total * percent / 100;
    }
}

class DiscountCalculator {
    private List<IDiscountRule> rules = new ArrayList<>();

    public void addRule(IDiscountRule rule) {
        rules.add(rule);
    }

    public double calculate(double total) {
        return rules.stream()
                .mapToDouble(rule -> rule.calculateDiscount(total))
                .sum();
    }
}
