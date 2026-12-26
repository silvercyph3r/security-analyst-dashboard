package edu.vcu.cyber.dashboard.util;

import org.junit.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertNull;

public class CSVParserTest
{
	private static String[] row(String text) throws IOException
	{
		return CSVParser.readRow(new BufferedReader(new StringReader(text)));
	}

	@Test
	public void quotedFieldsKeepEveryCharacter() throws IOException
	{
		assertArrayEquals(new String[]{"a", "b, c", "say \"hi\"", "end."}, row("a,\"b, c\",\"say \"\"hi\"\"\",\"end.\"\n"));
	}

	@Test
	public void quotedFieldsCanSpanLines() throws IOException
	{
		BufferedReader in = new BufferedReader(new StringReader("1,\"two\nlines\"\r\n2,x\n"));
		assertArrayEquals(new String[]{"1", "two\nlines"}, CSVParser.readRow(in));
		assertArrayEquals(new String[]{"2", "x"}, CSVParser.readRow(in));
		assertNull(CSVParser.readRow(in));
	}

	@Test
	public void emptyFieldsAndMissingFinalNewline() throws IOException
	{
		assertArrayEquals(new String[]{"", "b", ""}, row(",b,"));
		assertNull(row(""));
	}

	@Test
	public void relatedAttacksAreNamedInFull()
	{
		assertArrayEquals(new String[]{"CWE-20"}, CSVParser.related("CWE-", "CWE-20"));
		assertArrayEquals(new String[]{"CAPEC-148", "CAPEC-627"}, CSVParser.related("CAPEC-", "['148', 'CAPEC-627']"));
		assertArrayEquals(new String[0], CSVParser.related("CVE-", "['N/A']"));
		assertArrayEquals(new String[0], CSVParser.related("CVE-", ""));
	}
}
