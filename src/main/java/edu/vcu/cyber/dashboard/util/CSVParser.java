package edu.vcu.cyber.dashboard.util;

import edu.vcu.cyber.dashboard.av.AttackVector;
import edu.vcu.cyber.dashboard.av.AttackVectors;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Reads the attack vectors that cybok-cli writes
 */
public class CSVParser
{
	private static final int COLUMNS = 9;

	/**
	 * Adds every attack vector in the file to the current ones
	 *
	 * @return how many rows were read
	 */
	public static int readCSV(File file) throws IOException
	{
		int read = 0, skipped = 0;
		try (BufferedReader in = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8))
		{
			readRow(in); // the header
			String[] row;
			while ((row = readRow(in)) != null)
			{
				if (addAttack(row))
					read++;
				else
					skipped++;
			}
		}
		if (skipped > 0)
			System.err.println(file.getName() + ": skipped " + skipped + " rows that are not attack vectors");
		return read;
	}

	private static boolean addAttack(String[] row)
	{
		if (row.length < COLUMNS)
			return false;

		AttackVector attack;
		try
		{
			attack = new AttackVector(row[3], row[4]);
		}
		catch (IllegalArgumentException e)
		{
			return false; // not from CAPEC, CWE or CVE
		}
		attack.description = row[2];
		attack.related_cwe = related("CWE-", row[5]);
		attack.related_capec = related("CAPEC-", row[6]);
		attack.related_cve = related("CVE-", row[7]);
		attack.contents = row[8];
		AttackVectors.addAttack(attack, row[0]);
		return true;
	}

	/**
	 * Lists look like CWE-20, or ['148', '627'], or ['N/A'], and may leave the prefix out
	 */
	static String[] related(String prefix, String field)
	{
		return Arrays.stream(field.replaceAll("[\\[\\]'|\"\\s]", "").split(","))
				.filter(name -> !name.isEmpty() && !name.equals("N/A"))
				.map(name -> name.startsWith(prefix) ? name : prefix + name)
				.toArray(String[]::new);
	}

	/**
	 * Reads one row, which can span several lines when a quoted field does
	 *
	 * @return the fields, or null at the end of the file
	 */
	static String[] readRow(Reader in) throws IOException
	{
		List<String> fields = new ArrayList<>();
		StringBuilder field = new StringBuilder();
		boolean quoted = false, any = false;
		int c;
		while ((c = in.read()) != -1)
		{
			any = true;
			if (quoted)
			{
				if (c != '"')
				{
					field.append((char) c);
					continue;
				}
				in.mark(1);
				if (in.read() == '"') // two quotes stand for one
				{
					field.append('"');
				}
				else
				{
					in.reset();
					quoted = false;
				}
			}
			else if (c == '"')
			{
				quoted = true;
			}
			else if (c == ',')
			{
				fields.add(field.toString());
				field.setLength(0);
			}
			else if (c == '\n')
			{
				break;
			}
			else if (c != '\r')
			{
				field.append((char) c);
			}
		}
		if (!any)
			return null;
		fields.add(field.toString());
		return fields.toArray(new String[0]);
	}
}
