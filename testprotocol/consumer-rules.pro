# 协议对象通过 Gson 按字段名序列化/反序列化（Python 等客户端也依赖这些 JSON 字段名），
# 消费方混淆时必须保留协议类的类名与字段名
-keep class com.wjjm.vehicle.testprotocol.** { *; }
