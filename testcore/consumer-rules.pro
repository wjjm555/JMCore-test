# RTest 通过 ByteBuddy 动态生成接口实现并反射调用被 @TestAble/@TestAbleClass 标注的类，
# 使用方开启混淆时请保留被标注的类与方法（注解库 JMCore-test 的 consumer-rules 已包含相应规则），
# 并保留作为测试参数传入的接口类型（ByteBuddy 在运行时实现这些接口）。
