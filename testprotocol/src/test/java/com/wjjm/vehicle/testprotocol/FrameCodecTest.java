package com.wjjm.vehicle.testprotocol;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class FrameCodecTest {

    @Test
    public void testEncodeFramePrefix() {
        byte[] frame = FrameCodec.encodeFrame("hello");
        assertEquals(4 + 5, frame.length);
        assertEquals(0, frame[0]);
        assertEquals(0, frame[1]);
        assertEquals(0, frame[2]);
        assertEquals(5, frame[3]);
        assertEquals("hello", new String(frame, 4, 5, StandardCharsets.UTF_8));
    }

    @Test
    public void testIntToBytesBigEndian() {
        byte[] bytes = FrameCodec.intToBytes(0x12345678);
        assertEquals((byte) 0x12, bytes[0]);
        assertEquals((byte) 0x34, bytes[1]);
        assertEquals((byte) 0x56, bytes[2]);
        assertEquals((byte) 0x78, bytes[3]);
    }

    @Test
    public void testReadIntBigEndian() {
        byte[] bytes = new byte[]{(byte) 0x12, (byte) 0x34, (byte) 0x56, (byte) 0x78};
        assertEquals(0x12345678, FrameCodec.readInt(bytes, 0));
    }

    @Test
    public void testReadFrameRoundTrip() throws IOException {
        String data = "{\"id\":123,\"type\":1}";
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        FrameCodec.writeFrame(baos, data);
        assertEquals(data, FrameCodec.readFrame(new ByteArrayInputStream(baos.toByteArray())));
    }

    @Test
    public void testReadFrameUtf8Content() throws IOException {
        String data = "中文消息";
        ByteArrayInputStream in = new ByteArrayInputStream(FrameCodec.encodeFrame(data));
        assertEquals(data, FrameCodec.readFrame(in));
    }

    @Test
    public void testReadFrameEmptyString() throws IOException {
        ByteArrayInputStream in = new ByteArrayInputStream(FrameCodec.encodeFrame(""));
        assertEquals("", FrameCodec.readFrame(in));
    }

    @Test
    public void testReadFrameMultipleFrames() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        FrameCodec.writeFrame(baos, "first");
        FrameCodec.writeFrame(baos, "second");
        ByteArrayInputStream in = new ByteArrayInputStream(baos.toByteArray());
        assertEquals("first", FrameCodec.readFrame(in));
        assertEquals("second", FrameCodec.readFrame(in));
        assertNull(FrameCodec.readFrame(in));
    }

    @Test
    public void testReadFrameEndOfStream() throws IOException {
        assertNull(FrameCodec.readFrame(new ByteArrayInputStream(new byte[0])));
    }

    @Test
    public void testReadFramePartialReads() throws IOException {
        final byte[] frame = FrameCodec.encodeFrame("partial-read-test");
        InputStream slow = new InputStream() {
            private int index = 0;

            @Override
            public int read() {
                if (index >= frame.length) return -1;
                return frame[index++] & 0xFF;
            }
        };
        assertEquals("partial-read-test", FrameCodec.readFrame(slow));
    }

    @Test(expected = IOException.class)
    public void testReadFrameTruncatedLength() throws IOException {
        FrameCodec.readFrame(new ByteArrayInputStream(new byte[]{0, 0}));
    }

    @Test(expected = IOException.class)
    public void testReadFrameTruncatedContent() throws IOException {
        FrameCodec.readFrame(new ByteArrayInputStream(new byte[]{0, 0, 0, 100, 1, 2, 3}));
    }

    @Test(expected = IOException.class)
    public void testReadFrameLengthOverLimit() throws IOException {
        FrameCodec.readFrame(new ByteArrayInputStream(FrameCodec.intToBytes(FrameCodec.MAX_FRAME_LENGTH + 1)));
    }

    @Test(expected = IOException.class)
    public void testReadFrameNegativeLength() throws IOException {
        FrameCodec.readFrame(new ByteArrayInputStream(new byte[]{(byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF}));
    }

    @Test
    public void testWriteFrameOutput() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        FrameCodec.writeFrame(baos, "abc");
        assertArrayEquals(new byte[]{0, 0, 0, 3, 'a', 'b', 'c'}, baos.toByteArray());
    }
}
