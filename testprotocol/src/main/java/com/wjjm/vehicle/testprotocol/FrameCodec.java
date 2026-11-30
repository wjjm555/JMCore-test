package com.wjjm.vehicle.testprotocol;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * RTest 通讯线格式：4 字节大端长度前缀 + UTF-8 编码的 JSON 内容。
 * 任何语言的客户端按此格式收发即可与 Android 端 RTest 框架通讯。
 */
public final class FrameCodec {

    /** 长度前缀的字节数 */
    public static final int LENGTH_FIELD_SIZE = 4;

    /** 单帧内容的最大字节数，防止按不可信长度前缀分配内存 */
    public static final int MAX_FRAME_LENGTH = 16 * 1024 * 1024;

    private FrameCodec() {
    }

    /**
     * 将 JSON 字符串编码为一帧：4 字节大端长度前缀 + UTF-8 字节内容。
     */
    public static byte[] encodeFrame(String data) {
        byte[] bytes = data.getBytes(StandardCharsets.UTF_8);
        byte[] frame = new byte[LENGTH_FIELD_SIZE + bytes.length];
        writeInt(frame, 0, bytes.length);
        System.arraycopy(bytes, 0, frame, LENGTH_FIELD_SIZE, bytes.length);
        return frame;
    }

    /**
     * 向输出流写入一帧。
     */
    public static void writeFrame(OutputStream outputStream, String data) throws IOException {
        outputStream.write(encodeFrame(data));
        outputStream.flush();
    }

    /**
     * 从输入流读取一帧；流结束时返回 null，帧不完整时抛出 IOException。
     */
    public static String readFrame(InputStream inputStream) throws IOException {
        byte[] lenBuffer = new byte[LENGTH_FIELD_SIZE];
        int read = inputStream.read(lenBuffer);
        if (read < 0) {
            return null;
        }
        readFully(inputStream, lenBuffer, read);

        int length = readInt(lenBuffer, 0);
        if (length < 0 || length > MAX_FRAME_LENGTH) {
            throw new IOException("Illegal frame length: " + length);
        }

        byte[] buffer = new byte[length];
        readFully(inputStream, buffer, 0);
        return new String(buffer, StandardCharsets.UTF_8);
    }

    /**
     * 从 4 字节大端编码中读取 int 值。
     */
    public static int readInt(byte[] buffer, int offset) {
        int result = 0;
        for (int i = 0; i < LENGTH_FIELD_SIZE; i++) {
            result = (result << 8) | (buffer[offset + i] & 0xFF);
        }
        return result;
    }

    /**
     * 将 int 值编码为 4 字节大端字节数组。
     */
    public static byte[] intToBytes(int value) {
        byte[] bytes = new byte[LENGTH_FIELD_SIZE];
        writeInt(bytes, 0, value);
        return bytes;
    }

    private static void writeInt(byte[] buffer, int offset, int value) {
        buffer[offset] = (byte) (value >> 24);
        buffer[offset + 1] = (byte) (value >> 16);
        buffer[offset + 2] = (byte) (value >> 8);
        buffer[offset + 3] = (byte) value;
    }

    private static void readFully(InputStream inputStream, byte[] buffer, int offset) throws IOException {
        while (offset < buffer.length) {
            int count = inputStream.read(buffer, offset, buffer.length - offset);
            if (count < 0) {
                throw new EOFException("Connection closed before the frame was fully read");
            }
            offset += count;
        }
    }
}
