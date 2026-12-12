plugins {
    java
    application
    // استفاده از نسخه باثبات پلاگین جاوااف‌ایکس برای گریدل
    id("org.openjfx.javafxplugin") version "0.0.14"
}

group = "org.filesystem"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

javafx {
    // نسخه جاوااف‌ایکس (ترجیحاً مطابق با نسخه JDK دسکتاپ خودت، مثلاً 17 یا 21)
    version = "21"

    // اصلاح شد: در کاتلین باید دقیقاً به این شکل از listOf استفاده شود
    modules = listOf("javafx.controls", "javafx.graphics")
}

application {
    // کلاس لانچر برای اجرای گرافیک بدون ارور ماژولار
    mainClass.set("org.filesystem.AppLauncher")
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
}

tasks.test {
    useJUnitPlatform()
}