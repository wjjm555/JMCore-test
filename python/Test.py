import socket
import threading
import struct
import time
import json
from enum import Enum
from abc import ABC, abstractmethod
from dataclasses import dataclass
from typing import List, Dict, Any


@dataclass
class ClassWrapper():
    def __init__(self, sdkName: str, simpleName: str, name: str, comment: str, id: str):
        self.sdkName = sdkName
        self.simpleName = simpleName
        self.name = name
        self.comment = comment
        self.id = id


@dataclass
class ParamWrapper():
    def __init__(self, name: str, type: str, comment: str, data: str = "", isInterface: bool = False, unableDeliver: bool = False, interfaceMethods: List[Dict[str, Any]] = []):
        self.name = name
        self.type = type
        self.comment = comment
        self.data = data
        self.isInterface = isInterface
        self.unableDeliver = unableDeliver
        self.interfaceMethods = [MethodWrapper(**(method_data or {})) for method_data in (interfaceMethods or [])]


@dataclass
class MethodWrapper():
    def __init__(self, name: str = "", id: str = "", comment: str = "", returnType: str = "", returnUnableDeliver: bool = False, paramWrappers: List[Dict[str, Any]] = []):
        self.name = name
        self.id = id
        self.comment = comment
        self.returnType = returnType
        self.returnUnableDeliver = returnUnableDeliver
        self.paramWrappers = [ParamWrapper(**(param_data or {})) for param_data in (paramWrappers or [])]


@dataclass
class ConstructorWrapper():
    def __init__(self, name: str, id: str, comment: str, paramWrappers: List[Dict[str, Any]] = []):
        self.name = name
        self.id = id
        self.comment = comment
        self.paramWrappers = [ParamWrapper(**(param_data or {})) for param_data in (paramWrappers or [])]


class TestCallBack(ABC):
    @abstractmethod
    def on_get_all_class_success(self, messageId: str, classList: list[ClassWrapper]):
        pass

    @abstractmethod
    def on_get_class_constructor_success(self, messageId: str, constructorList: list[ConstructorWrapper]):
        pass

    @abstractmethod
    def on_get_class_method_success(self, messageId: str, methodList: list[MethodWrapper]):
        pass

    @abstractmethod
    def on_execute_init_success(self, messageId: str, objectId: str):
        pass

    @abstractmethod
    def on_execute_method_success(self, messageId: str, returnData: Any):
        pass

    @abstractmethod
    def on_callback_success(self, messageId: str, callbackId: str, callbackName: str, callbackArgs: list):
        pass

    @abstractmethod
    def on_callback_return_success(self, messageId: str, callbackId: str):
        pass

    @abstractmethod
    def on_message_error(self, messageId, responseCode, responseMsg):
        pass


class MessageRequestID(Enum):
    GET_ALL_CLASS = 1
    GET_CLASS_METHOD = 2
    GET_CLASS_CONSTRUCTOR = 3
    EXECUTE_INIT = 11
    EXECUTE_METHOD = 12
    CALLBACK = 21
    CALLBACK_RETURN = 22


class MessageResponseID(Enum):
    Success = 0
    Error = -1
    NotExist = -1000
    Existed = -1001
    ParamError = -1002
    Unknown = -10000


class _TestSocketBase(ABC):

    def __init__(self, host, port, connect_callback):
        self.host = host
        self.port = port
        self.connect_callback = connect_callback
        self.is_connected = False
        self.message_callback = None
        self.sockets = []

    @abstractmethod
    def connect(self):  # 抽象方法
        pass

    @abstractmethod
    def disconnect(self):
        pass

    def set_message_callback(self, callback):
        self.message_callback = callback

    def send_message(self, message):
        if self.is_connected:
            # print(f"send_message: {message}")
            to_remove = []
            str_to_bytes = message.encode('utf-8')
            number_to_send = len(str_to_bytes)
            for i, (client_connnection, client_address) in enumerate(self.sockets):
                try:
                    client_connnection.send(number_to_send.to_bytes(4, 'big'))
                    client_connnection.sendall(str_to_bytes)
                except Exception as e:
                    to_remove.append(i)
                    print(f"Failed to send message: {e}")
            for i in sorted(to_remove, reverse=True):
                self.sockets.pop(i)

    def receive_messages(self, socket_connection, socket_address):
        while self.is_connected:
            try:
                length_bytes = socket_connection.recv(4)
                data_length = struct.unpack('!I', length_bytes)[0]
                # print(f"Receive length : {data_length}")
                response = self._recv_all(socket_connection, data_length).decode('utf-8')
                # response = socket_connection.recv_all(data_length).decode('utf-8')
                if response:
                    # print(f"Received : {response}")
                    if (self.message_callback):
                        self.message_callback(socket_address, response)
                else:
                    print("Received error.")
            except Exception as e:
                print(f"Error receiving message: {e}")
                self._remove_socket(socket_connection)
                if (self.connect_callback):
                    self.connect_callback(socket_address, False)
                break

    def _recv_all(self, sock, length):
        data = bytearray()
        while len(data) < length:
            packet = sock.recv(length - len(data))
            # if not packet:  # 连接关闭
            #     raise ConnectionError("Connection closed prematurely")
            data.extend(packet)
        return bytes(data)

    def _remove_socket(self, socket_connection):
        for i, (client_connnection, client_address) in enumerate(self.sockets):
            if client_connnection == socket_connection:
                self.sockets.pop(i)
                # print(f"Client {client_address} removed")
                break


class _TestSocketClient(_TestSocketBase):

    def __init__(self, host, port, connect_callback):
        super().__init__(host, port, connect_callback)

    def connect(self):
        if not self.is_connected:
            try:
                socket_client = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
                socket_client.connect((self.host, self.port))
                # socket_address = socket_client.getsockname()  # 获取客户端本地地址
                socket_address = socket_client.getpeername()  # 获取服务端地址
                self.is_connected = True
                if (self.connect_callback):
                    self.connect_callback(socket_address, self.is_connected)
                # print("Connected success.")

                threading.Thread(target=self.receive_messages, args=(socket_client, socket_address), daemon=True).start()
                self.sockets.append((socket_client, socket_address))
            except Exception as e:
                if (self.connect_callback):
                    self.connect_callback(None, self.is_connected)
                print(f"Failed to connect: {e}")

    def disconnect(self):
        if self.is_connected:
            self.is_connected = False
            for i, (client_connnection, client_address) in enumerate(self.sockets):
                try:
                    client_connnection.shutdown(socket.SHUT_RDWR)  # 关闭读写
                    client_connnection.close()
                    if (self.connect_callback):
                        self.connect_callback(client_address, self.is_connected)
                    # print("Disconnected.")
                except Exception as e:
                    print(f"Error while disconnecting: {e}")
        self.sockets.clear()


class _TestSocketServer(_TestSocketBase):

    def __init__(self, host, port, connect_callback):
        super().__init__(host, port, connect_callback)

    def connect(self):
        server_thread = threading.Thread(target=self._run_server, daemon=True)
        server_thread.start()

    def disconnect(self):
        if self.is_connected:
            self.is_connected = False
            for i, (client_connnection, client_address) in enumerate(self.sockets):
                try:
                    client_connnection.shutdown(socket.SHUT_RDWR)  # 关闭读写
                    client_connnection.close()

                    if (self.connect_callback):
                        self.connect_callback(client_address, self.is_connected)
                    # print("Disconnected.")
                except Exception as e:
                    print(f"Error while disconnecting: {e}")
        self.sockets.clear()
        try:
            # 创建一个临时连接来解除 accept() 阻塞
            wake_socket = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
            wake_socket.connect((self.host, self.port))
            wake_socket.close()
        except:
            pass
        # 关闭主 socket
        self.socket_server.close()

    def _run_server(self):
        if not self.is_connected:
            try:
                self.socket_server = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
                self.socket_server.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)
                self.socket_server.bind((self.host, self.port))
                self.socket_server.listen()

                while True:
                    socket_client, socket_address = self.socket_server.accept()
                    # print(f"Connected by {socket_address}")
                    self.is_connected = True
                    if (self.connect_callback):
                        self.connect_callback(socket_address, self.is_connected)
                    threading.Thread(target=self.receive_messages, args=(socket_client, socket_address), daemon=True).start()
                    self.sockets.append((socket_client, socket_address))
            except Exception as e:
                if (self.connect_callback):
                    self.connect_callback(None, self.is_connected)
                print(f"Failed to connect: {e}")


class _MessageWrapper():
    _last_id = 0

    def __init__(self, type: int, data: str = None, id: int = None):
        if (id):
            self.id = id
        else:
            # 同毫秒内可能发送多条消息，id 必须唯一，否则响应会串台
            self.id = max(int(time.time() * 1000), _MessageWrapper._last_id + 1)
            _MessageWrapper._last_id = self.id
        self.type = type
        self.data = data

    def set_data(self, data):
        self.data = data


class _MessageChildWrapper():
    def __init__(self, id: str, data: str = None):
        self.id = id
        self.data = data


class _MessageResponse():
    def __init__(self, code: int, msg: str = None, data: str = None):
        self.code = code
        self.msg = msg
        self.data = data


class TestManager():

    def __init__(self, callback, port, host=None):
        if (host):
            self.test_socket = _TestSocketClient(host, port, callback)
        else:
            self.test_socket = _TestSocketServer(self.get_local_ip(), port, callback)
        self.test_socket.set_message_callback(self._on_message_back)

    def get_local_ip(self):
        """获取本机局域网 IP（推荐）"""
        try:
            # 创建一个 UDP 套接字（不实际发送数据）
            s = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
            s.connect(("8.8.8.8", 80))  # 连接 Google DNS
            local_ip = s.getsockname()[0]  # 获取本地绑定的 IP
        except Exception as e:
            local_ip = "127.0.0.1"  # 失败则返回回环地址
        finally:
            s.close()
            print(f"Local Ip {local_ip}")
        return local_ip

    def set_test_callback(self, callback: TestCallBack):
        self.testCallback = callback

    def _dict_to_obj(self, data: Dict[str, Any], cls):
        if cls == List[MethodWrapper]:
            return [self._dict_to_obj(item, MethodWrapper) for item in data]
        elif cls == List[ParamWrapper]:
            return [self._dict_to_obj(item, ParamWrapper) for item in data]
        return cls(**data)

    def _on_message_back(self, address, message):
        message = _MessageWrapper(**json.loads(message))
        response = _MessageResponse(**json.loads(message.data))
        if (self.testCallback):
            if response.code == MessageResponseID.Success.value:
                messageType = message.type
                if messageType == MessageRequestID.GET_ALL_CLASS.value:
                    self.testCallback.on_get_all_class_success(message.id, [ClassWrapper(**data) for data in response.data])
                elif messageType == MessageRequestID.GET_CLASS_CONSTRUCTOR.value:
                    self.testCallback.on_get_class_constructor_success(message.id, [ConstructorWrapper(**data) for data in response.data])
                elif messageType == MessageRequestID.GET_CLASS_METHOD.value:
                    self.testCallback.on_get_class_method_success(message.id, [MethodWrapper(**data) for data in response.data])
                elif messageType == MessageRequestID.EXECUTE_INIT.value:
                    self.testCallback.on_execute_init_success(message.id, response.data)
                elif messageType == MessageRequestID.EXECUTE_METHOD.value:
                    self.testCallback.on_execute_method_success(message.id, response.data)
                elif messageType == MessageRequestID.CALLBACK.value:
                    self.testCallback.on_callback_success(message.id, response.data['id'], response.data['name'], json.loads(response.data['data']))
                elif messageType == MessageRequestID.CALLBACK_RETURN.value:
                    self.testCallback.on_callback_return_success(message.id, response.data)
            else:
                self.testCallback.on_message_error(message.id, response.code, response.msg)

    def connect(self):
        self.test_socket.connect()

    def disconnect(self):
        self.test_socket.disconnect()

    def get_all_testable_class(self):
        message = _MessageWrapper(MessageRequestID.GET_ALL_CLASS.value)
        self.test_socket.send_message(json.dumps(message.__dict__))
        return message.id

    def get_testable_constructor_by_class(self, classId: str):
        message = _MessageWrapper(MessageRequestID.GET_CLASS_CONSTRUCTOR.value)
        message.set_data(json.dumps(_MessageChildWrapper(classId).__dict__))
        self.test_socket.send_message(json.dumps(message.__dict__))
        return message.id

    def get_testable_methods_by_class(self, classId: str):
        message = _MessageWrapper(MessageRequestID.GET_CLASS_METHOD.value)
        message.set_data(json.dumps(_MessageChildWrapper(classId).__dict__))
        self.test_socket.send_message(json.dumps(message.__dict__))
        return message.id

    def execute_init(self, constructorId: str, data: list = []):
        message = _MessageWrapper(MessageRequestID.EXECUTE_INIT.value)
        message.set_data(json.dumps(_MessageChildWrapper(constructorId, json.dumps(data)).__dict__))
        self.test_socket.send_message(json.dumps(message.__dict__))
        return message.id

    def execute_method(self, methodId: str, data: list = []):
        message = _MessageWrapper(MessageRequestID.EXECUTE_METHOD.value)
        message.set_data(json.dumps(_MessageChildWrapper(methodId, json.dumps(data)).__dict__))
        self.test_socket.send_message(json.dumps(message.__dict__))
        return message.id

    def execute_callback_return(self, callbackId: str, data: str = ""):
        message = _MessageWrapper(MessageRequestID.CALLBACK_RETURN.value)
        message.set_data(json.dumps(_MessageChildWrapper(callbackId, data).__dict__))
        self.test_socket.send_message(json.dumps(message.__dict__))
        return message.id
