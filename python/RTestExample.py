import RTest
import json

classId = ''
constructorId = ''
methodId = ''
callbackId = ''


class RTestCallBackImp(RTest.RTestCallBack):

    def on_get_all_class_success(self, messageId, classList):
        print(f"on_get_all_class_success:{classList}")
        for item in classList:
            print(f'class:{item.sdkName},{item.simpleName},{item.name},{item.comment},{item.id}')
            global classId
            classId = item.id
        # 获取这个类的所有可以测试的构造方法
        rtest.get_testable_constructor_by_class(classId)

    def on_get_class_constructor_success(self, messageId, constructorList):
        # print(f"on_get_class_constructor_success:{type(messageData)}")
        print(f"constructor length: {constructorList}")
        global constructorId
        constructorId = constructorList[2].id
        # for item in constructorList:
        #     print(f'constructor:{item.id},{item.name},{item.comment}')
        #     for paramItem in item.paramWrappers:
        #         print(f'type:{type(paramItem)}')
        #         print(f'param:{paramItem.name},{paramItem.type},{paramItem.comment},{paramItem.data},{paramItem.isInterface},{paramItem.unableDeliver},{paramItem.interfaceMethods}')

        # data = []
        array = [1008600, "This is From Python"]
        # rtest.execute_init(constructorId)
        rtest.execute_init(constructorId, array)

    def on_get_class_method_success(self, messageId, methodList):
        print(f"on_get_class_method_success:{methodList}")
        print(f"method length: {len(methodList)}")
        method = methodList[1]  # 12 13 1 2
        global methodId
        methodId = method.id
        print(f"method name:{method.name}")

        # child = {"onTest3": "This is onTest3 Result"}
        data = [""]
        # rtest.execute_method(methodId)
        rtest.execute_method(methodId, data)
        # for index, item in enumerate(methodList):
        #     print(f'method:{index}:{item.name}')
        #     for paramItem in item.paramWrappers:
        #         print(f'type:{type(paramItem)}')
        #         print(f'param:{paramItem.name},{paramItem.type},{paramItem.comment},{paramItem.data},{paramItem.isInterface},{paramItem.unableDeliver},{paramItem.interfaceMethods}')

    def on_execute_init_success(self, messageId, objectId):
        print(f"on_execute_init_success:{objectId}")
        global classId
        rtest.get_testable_methods_by_class(classId)

    def on_execute_method_success(self, messageId, messageData):
        print(f"on_execute_method_success:{messageData},{type(messageData)}")

    def on_callback_success(self, messageId, callbackId1, callbackName,callbackArgs):
        print(f"on_callback_success:{callbackId1},{callbackName},{callbackArgs}")
        global callbackId
        callbackId = callbackId1

    def on_callback_return_success(self, messageId, messageData):
        print(f"on_callback_return_success:{messageId}{messageData}")

    def on_message_error(self, messageId, responseCode, responseMsg):
        print(f"on_message_error:{messageId}{responseCode}{responseMsg}")


def connect_callback(address, connected):
    print(f"Connect Result:{address}:{connected}")


rtest = RTest.RTestManager(connect_callback, 6789, '192.168.0.4')

rtest.set_rtest_callback(RTestCallBackImp())

# 连接到服务器
rtest.connect()
# 获取所有可以测试的类
rtest.get_all_testable_class()

# 等待一段时间以观察接收的消息
input("Press Enter to disconnect...\n")

msgId = rtest.execute_callback_return(callbackId, 10)
# print(f"execute_callback_return:{msgId}")
# 等待一段时间以观察接收的消息
input("Press Enter to disconnect...\n")
# 断开连接
rtest.disconnect()
