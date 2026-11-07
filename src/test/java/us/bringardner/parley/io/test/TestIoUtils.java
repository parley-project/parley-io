/**
 * <PRE>
 *
 * Copyright 1998-2026 <A href="http://bringardner.us/tony">Tony Bringardner</A>
 *
 *
 *   Licensed under the Apache License, Version 2.0 (the "License");
 *   you may not use this file except in compliance with the License.
 *   You may obtain a copy of the License at
 *
 *       <A href="http://www.apache.org/licenses/LICENSE-2.0">http://www.apache.org/licenses/LICENSE-2.0</A>
 *
 *   Unless required by applicable law or agreed to in writing, software
 *   distributed under the License is distributed on an "AS IS" BASIS,
 *   WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *   See the License for the specific language governing permissions and
 *   limitations under the License.
 *  </PRE>
 *
 *
 *	@author Tony Bringardner
 */
package us.bringardner.parley.io.test;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

import us.bringardner.parley.io.IoUtils;

public class TestIoUtils {

	@Test
	public void testCloseQuietly() {
		AtomicInteger closed = new AtomicInteger();
		AutoCloseable ok = closed::incrementAndGet;
		AutoCloseable failsIo = () -> { closed.incrementAndGet(); throw new IOException("close failed"); };
		AutoCloseable failsRuntime = () -> { closed.incrementAndGet(); throw new IllegalStateException("close failed"); };

		IoUtils.closeQuietly(ok);
		IoUtils.closeQuietly(failsIo);
		IoUtils.closeQuietly(failsRuntime);
		IoUtils.closeQuietly((AutoCloseable) null);
		assertEquals(3, closed.get(), "Each one is closed and nothing is thrown");

		closed.set(0);
		IoUtils.closeQuietly(failsIo, null, ok, failsRuntime, ok);
		assertEquals(4, closed.get(), "A failure doesn't stop the rest being closed");
		IoUtils.closeQuietly((AutoCloseable[]) null);
	}
	@Test
	public void decodeUtf8OrLatin1() {
		// Valid UTF-8 is read as UTF-8
		assertEquals("caf\u00e9", IoUtils.decodeUtf8OrLatin1("caf\u00e9".getBytes(java.nio.charset.StandardCharsets.UTF_8)));
		// Not UTF-8 (a lone 0xE9): Latin-1, every byte kept
		assertEquals("caf\u00e9", IoUtils.decodeUtf8OrLatin1(new byte[] {'c', 'a', 'f', (byte) 0xE9}));
		assertEquals("", IoUtils.decodeUtf8OrLatin1(new byte[0]));
		// A buffer: position to limit, and the buffer isn't changed
		java.nio.ByteBuffer b = java.nio.ByteBuffer.wrap("xxabc".getBytes(java.nio.charset.StandardCharsets.UTF_8));
		b.position(2);
		assertEquals("abc", IoUtils.decodeUtf8OrLatin1(b));
		assertEquals(2, b.position());
	}
}
