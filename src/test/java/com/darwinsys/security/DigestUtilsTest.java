package com.darwinsys.security;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class DigestUtilsTest {

	@Test
	public void testmd5() {

		final String clear = "Once, upon a midnight dreary...";
		
		System.out.println("Original is " + clear);

		String digest = DigestUtils.md5(clear);
		System.out.println("Digest is " + digest);

		// echo -n "Once, upon a midnight dreary..." | md5
		final String expected = "d367bcfa2fdb30f5e8cb762585338e37";
		assertEquals(expected, digest, "Digestion");
	}

	@Test
	public void testSha256() {

		final String clear = "Once, upon a midnight dreary...";

		System.out.println("Original is " + clear);

		String digest = DigestUtils.sha256(clear);
		System.out.println("Digest is " + digest);

		// echo -n "Once, upon a midnight dreary..." | sha256
		final String expected = "4c53cf6b4f0bab9799e1873ee6c80de5c3a95d164d3383eea88a90c5fbc39815";
		assertEquals(expected, digest, "Digestion");
	}
}
