package edu.vcu.cyber.dashboard;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Finds cybok-cli, the separate program that works out which attacks apply to a system
 */
public class SystemConfiguration
{
	private static final Pattern VERSION = Pattern.compile("(\\d+)\\.(\\d+)");

	/**
	 * Analysing a system needs cybok-cli. Everything else in the dashboard works without it.
	 *
	 * @return what is missing, in words for the user, or null if nothing is
	 */
	public static String whatAnalysisNeeds()
	{
		File cybok = findCybokInstall();
		if (cybok == null)
			return "Analysing a system needs cybok-cli, a separate program:\n"
					+ "https://github.com/bakirtzisg/cybok-cli\n\n"
					+ "Put it in a folder called cybok next to this application, or start with\n"
					+ "-DCYBOK_INSTALL=/path/to/cybok-cli\n\n"
					+ "To look at results from another computer, use File > Open Results.";
		if (!isIndexed(cybok))
			return "cybok-cli has not built its search index yet. In " + cybok.getPath() + ", run:\n\npython3 cybok --update";
		if (!isRecentPython(pythonVersion()))
			return "cybok-cli needs Python 3.6 or later, started as python3.";
		return null;
	}

	public static File findCybokInstall()
	{
		String set = System.getProperty("CYBOK_INSTALL");
		String[] places = set != null ? new String[]{set} : new String[]{"./cybok", "./cybok-cli", "../cybok", "../cybok-cli"};
		for (String place : places)
		{
			if (new File(place, "cybok/__main__.py").exists())
				return new File(place);
		}
		return null;
	}

	private static boolean isIndexed(File cybok)
	{
		String[] files = new File(cybok, "indexdir").list();
		return files != null && files.length > 0;
	}

	static boolean isRecentPython(String version)
	{
		Matcher m = VERSION.matcher(version);
		if (!m.find())
			return false;
		int major = Integer.parseInt(m.group(1)), minor = Integer.parseInt(m.group(2));
		return major > 3 || major == 3 && minor >= 6;
	}

	private static String pythonVersion()
	{
		try
		{
			Process process = new ProcessBuilder("python3", "--version").redirectErrorStream(true).start();
			try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream())))
			{
				String line = reader.readLine();
				return line == null ? "" : line;
			}
		}
		catch (IOException e)
		{
			return "";
		}
	}
}
