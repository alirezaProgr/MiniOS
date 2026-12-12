package org.filesystem;


public class Item {
    public String name;        // نام فایل یا پوشه
    public boolean isDir;      // اگر true باشد یعنی پوشه است، اگر false یعنی فایل است
    public Item parent;        // اشاره به پوشه بالاسری (برای دستور cd .. یا ساخت مسیرهای مطلق)

    // مخصوص پوشه‌ها: لیستی از آیتم‌های داخل این پوشه
    public NodeList children;

    // مخصوص فایل‌ها: حجم فایل به بایت و دیتای متنی درون آن
    public int size;
    public String content;

    //  مخصوص وقتی که می‌خواهیم یک "پوشه" بسازیم
    public Item(String name, Item parent) {
        this.name = name;
        this.isDir = true;
        this.parent = parent;
        this.children = new NodeList(); // پوشه می‌تواند داخلش فرزند داشته باشد
        this.size = 0;
        this.content = "";
    }

    //   مخصوص وقتی که می‌خواهیم یک "فایل" بسازیم
    public Item(String name, int size, Item parent) {
        this.name = name;
        this.isDir = false;
        this.parent = parent;
        this.children = null; // فایل که خودش نمی‌تواند داخلش فایل دیگری داشته باشد
        this.size = size;
        this.content = ""; // در ابتدا محتوای داخل فایل متنی تهی است
    }
}
