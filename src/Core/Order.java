package Core;

import Values.Money;
import Enums.OrderStatus;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Order {
    private int id;
    private int studentId;
    private OrderStatus status;
    private List<OrderItem> items;
    private LocalDateTime orderDate;

    public Order() {
        this.items = new ArrayList<>();
        this.orderDate = LocalDateTime.now(); //بيرجع التاريخ والوقت بالضبط دلوقتي (لحظة إنشاء الكائن).
        this.status = OrderStatus.NEW;
        /*
        dah enum ay talab byt3ml bytsgl k NEW fl awel
         */
    }

    public Order(int studentId) {
        this(); //call default constructor
        this.studentId = studentId;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public List<OrderItem> getItems() {
        return new ArrayList<>(items);
    }

    public void addItem(MenuItem item, int qty) {
        if (item == null) {
            throw new IllegalArgumentException("Menu item cannot be null");
        }
        if (qty <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }

        OrderItem orderItem = new OrderItem(item.getId(), item.getName(), item.getPrice(), qty);
        items.add(orderItem);
    }

    public Money total() {
        if (items.isEmpty()) {
            return null;
        }

        Money total = null;
        for (OrderItem item : items) {
            Money lineTotal = item.lineTotal(); //بيحسب إجمالي السعر للعنصر الواحد (مثلاً: سعر المنتج × الكمية).
            if (total == null) {
                /*
                لو total لسه null (يعني أول مرة يدخل اللوب):

يخلي total = lineTotal (يعني أول منتج = الإجمالي الأولي).

لو مش أول مرة (يعني فيه إجمالي متسجل):

يعمل total.add(lineTotal) → ويجمع الإجمالي القديم + سعر المنتج الجديد.

ويرجع يحفظ الناتج في total.
                 */
                total = lineTotal;
            } else {
                total = total.add(lineTotal);
            }
        }
        return total;
    }

    public void markPreparing() {
        this.status = OrderStatus.PREPARING;
        /*
        دي ميثود بتغيّر حالة الطلب (status) إلى PREPARING.

يعني الطلب دلوقتي بيتجهّز (ممكن يكون في المطبخ أو جاري تحضيره).
         */
    }

    public void markReady() {
        this.status = OrderStatus.READY;
        /*
        دي ميثود تانية بتغيّر حالة الطلب إلى READY.

معناها إن الطلب جاهز للاستلام/التسليم.
         */
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
        /*
        دي getter method للخاصية orderDate.

وظيفتها ترجّعلك تاريخ ووقت إنشاء الطلب.

النوع LocalDateTime يعني بيرجع التاريخ + الوقت مع بعض.
         */
    }

    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
        /*
        دي setter method للخاصية orderDate.

يعني لو حابب تغيّر أو تعيّن تاريخ الطلب يدويًا (بدل اللي اتسجل تلقائيًا وقت الإنشاء)، تقدر تستخدمها.
         */
    }

    // Legacy methods for compatibility
    public Student getStudent() {
        return null; // Will be loaded from repository
        /*
        دي Getter للطالب اللي عامل الطلب.

دلوقتي راجعة null (يعني مش راجعة حاجة فعلًا).

الكومنت بيقول إنها هتتجاب من repository → يعني في المستقبل الكود هيستعمل Data Access Object (DAO) أو Repository Pattern علشان يجيب الطالب من قاعدة البيانات بناءً على studentId
         */
    }

    public void setStudent(Student student) {
        /*
        دي Setter للطالب.

لو الطالب مش null:

بياخد الـ id بتاع الطالب (student.getId())

ويحفظه في الخاصية studentId جوه الطلب.

الهدف: ربط الطلب برقم الطالب بدل ما نحمل الكائن كله دلوقتي
         */
        if (student != null) {
            this.studentId = student.getId();
        }
    }

    public Money getTotalAmount() {
        return total();
    }

    // Helper methods for DAO loading
    public void clearItems() {
        /*
        ميثود مساعدة بتفضي قائمة الـ items.

بتستخدم غالبًا لما DAO أو Repository يحمّل عناصر جديدة للطلب من الداتابيز، فلازم يفضي القائمة القديمة الأول علشان يضيف البيانات الجديدة.
         */
        this.items.clear();
    }

    public void addItemWithoutCalculation(MenuItem menuItem, int quantity) {
        OrderItem orderItem = new OrderItem(menuItem.getId(), menuItem.getName(), menuItem.getPrice(), quantity);
        /*
        هنا بيعمل كائن جديد من نوع OrderItem.

بيبعته القيم الأساسية من الـ menuItem:

menuItem.getId() → رقم العنصر.

menuItem.getName() → اسم العنصر.

menuItem.getPrice() → سعر العنصر (كائن Money).

quantity → الكمية المطلوبة.

يعني بيحوّل عنصر المينيو (MenuItem) إلى عنصر في الطلب (OrderItem) مع الكمية
         */
        items.add(orderItem);
        //بعد ما أنشأ OrderItem، بيضيفه إلى قائمة items بتاعة الطلب.
    }

    public void setTotalAmount(Money totalAmount) {
        // Used by DAO when loading from database
    }

    // Inner class for order items
    public static class OrderItem {
        private int menuItemId;
        private String nameSnapshot;
        //سخة من اسم العنصر وقت إضافته (علشان حتى لو الاسم اتغير في المينيو بعدين، يفضل الطلب محتفظ بالاسم الأصلي).
        private Money unitPrice;
        private int qty;

        public OrderItem(int menuItemId, String nameSnapshot, Money unitPrice, int qty) {
            this.menuItemId = menuItemId;
            this.nameSnapshot = nameSnapshot;
            this.unitPrice = unitPrice;
            this.qty = qty;
        }

        public int getMenuItemId() {
            return menuItemId;
        }

        public String getNameSnapshot() {
            return nameSnapshot;
        }

        public Money getUnitPrice() {
            return unitPrice;
        }

        public int getQty() {
            return qty;
        }

        public Money lineTotal() {
            return unitPrice.multiply(qty);
            /*
            unitPrice → ده سعر الوحدة (مثلاً: سعر بيتزا واحدة = 100 جنيه).

qty → الكمية (مثلاً: 3 بيتزا).

unitPrice.multiply(qty) → بيضرب السعر × الكمية → يطلع الإجمالي.
             */
        }

        // Legacy compatibility method
        public MenuItem getMenuItem() {
            MenuItem item = new MenuItem();
            item.setId(menuItemId);
            item.setName(nameSnapshot);
            item.setPrice(unitPrice);
            return item;
        }

        public int getQuantity() {
            return qty;
        }

        public void setQuantity(int qty) {
            if (qty <= 0) {
                throw new IllegalArgumentException("Quantity must be positive");
            }
            this.qty = qty;
        }
    }
}
