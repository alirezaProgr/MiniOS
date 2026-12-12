package org.filesystem;

public class NodeList {

    // هر دانه از زنجیر لیست پیوندی ما یک ListNode است که یک آیتم و آدرس نفر بعدی را دارد
    public static class ListNode {
        public Item data;       // اطلاعات فایل یا پوشه
        public ListNode next;   // اشاره‌گر به نفر بعدی در لیست

        public ListNode(Item data) {
            this.data = data;
            this.next = null;
        }
    }

    private ListNode head = null; // شروع لیست ما
    private int size = 0;         // تعداد آیتم‌های داخل این لیست

    // اضافه کردن یک فایل یا پوشه جدید به انتهای لیست
    public void add(Item item) {
        ListNode newNode = new ListNode(item);
        if (head == null) {
            head = newNode; // اگر لیست خالی بود، نود جدید می‌شود اولین نفر
        } else {
            ListNode current = head;
            while (current.next != null) { // رفتن به انتهای لیست
                current = current.next;
            }
            current.next = newNode; // وصل کردن نود جدید به انتهای لیست
        }
        size++;
    }

    // پیدا کردن یک آیتم با استفاده از نام آن (برای چک کردن تکراری نبودن یا پیدا کردن مسیر) [cite: 103, 130]
    public Item find(String name) {
        ListNode current = head;
        while (current != null) {
            if (current.data.name.equals(name)) {
                return current.data; // پیدا شد!
            }
            current = current.next;
        }
        return null; // پیدا نشد
    }

    // حذف یک آیتم از لیست بر اساس نام آن (مخصوص دستور rm) [cite: 141, 143]
    public boolean remove(String name) {
        if (head == null) return false;

        // اگر آیتم اول لیست همان گزینه‌ای بود که باید حذف شود
        if (head.data.name.equals(name)) {
            head = head.next;
            size--;
            return true;
        }

        // جستجو در بقیه لیست برای پیدا کردن و دور زدن نود حذفی
        ListNode current = head;
        while (current.next != null) {
            if (current.next.data.name.equals(name)) {
                current.next = current.next.next; // نود بعدی را از زنجیر حذف کن
                size--;
                return true;
            }
            current = current.next;
        }
        return false;
    }

    // مرتب‌سازی حبابی (Bubble Sort) لیست بر اساس حروف الفبا (برا دستور ls)
    public void sort() {
        if (size < 2) return; // لیست خالی یا تک‌آیتمی نیازی به مرتب‌سازی ندارد
        boolean swapped;
        do {
            swapped = false;
            ListNode current = head;
            while (current != null && current.next != null) {
                // مقایسه حروف الفبای نام دو آیتم کنار هم
                if (current.data.name.compareTo(current.next.data.name) > 0) {
                    // جابجا کردن دیتای نودها در صورت جابجا بودن ترتیب الفبا
                    Item temp = current.data;
                    current.data = current.next.data;
                    current.next.data = temp;
                    swapped = true;
                }
                current = current.next;
            }
        } while (swapped);
    }

    // متدهای ساده برای گرفتن اطلاعات لیست
    public ListNode getHead() { return head; }
    public int getSize() { return size; }
}
