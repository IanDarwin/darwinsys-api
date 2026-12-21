package com.darwinsys.numbers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.text.FieldPosition;
import java.text.ParseException;

public class OrdinalFormatTest {

	OrdinalFormat target;

	@BeforeEach
	public void init() {
		target = new OrdinalFormat();
	}

	/*
	 * Test for StringBuffer format(long, StringBuffer, FieldPosition)
	 */
	@ParameterizedTest(name = "Input {0} should return {1}")
	@CsvSource({
			"1,  1st",
			"2,  2nd",
			"3,  3rd",
			"10, 10th",
			"11, 11th",
			"12, 12th",
			"13, 13th",
			"14, 14th",
			"15, 15th",
			"19, 19th",
			"20, 20th",
			"21, 21st",
			// "22, 22nd",
			"27, 27th",
			"29, 29th",
			"20, 20th",
			"31, 31st",
			"32, 32nd",
	})
	public void formatLongStringBufferFieldPositionTest(long num, String exp) {
		StringBuffer sb = new StringBuffer();
		FieldPosition fp = new FieldPosition(0);
		target.format(num, sb,fp);
		assertEquals(exp, sb.toString());
	}

	/*
	 * Class under test for StringBuffer format(long, StringBuffer, FieldPosition)
	 */
	@Test
	public void formatlongStringBufferFieldPosition() {
	}

	/*
	 * Class under test for StringBuffer format(double, StringBuffer, FieldPosition)
	 */
	@Test
	public void formatdoubleStringBufferFieldPosition() {
	}

	/*
	 * Class under test for Number parse(String, ParsePosition)
	 */
	@Test
	public void parseString() throws ParseException {
		assertEquals(43768, target.parse("43768th"));
	}
}
/*

	@ParameterizedTest(name = "Year {0} should declare Easter as {1}")
	@CsvSource(textBlock = """
		1900,'1900-04-15'
		1951,'1951-03-25'
		1977,'1977-04-10'
		2000,'2000-04-23'
		2001,'2001-04-15'
		2020,'2020-04-12'
		2023,'2023-04-09'
		""")
	void convert(int year, String expected) {
		assertEquals(expected, Easter.findHolyDay(year).toString());
	}
}

 */
