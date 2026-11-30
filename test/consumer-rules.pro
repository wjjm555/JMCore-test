# RTest 注解在运行时通过 getAnnotation 反射读取，混淆时必须保留注解本身与注解用法

-keep @interface com.wjjm.vehicle.test.annotation.TestAble { *; }
-keep @interface com.wjjm.vehicle.test.annotation.TestAbleClass { *; }

# 保留被 @TestAbleClass 标注的类（TestImp 通过 Class.forName + getAnnotation 扫描）
-keep @com.wjjm.vehicle.test.annotation.TestAbleClass class * { *; }

# 保留被 @TestAble 标注的字段、方法与构造方法（TestImp 反射查找与调用）
-keepclassmembers class * {
    @com.wjjm.vehicle.test.annotation.TestAble *;
}
