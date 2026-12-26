package edu.vcu.cyber.dashboard.project;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * The unmanned aircraft system from the authors' papers, together with the analysis they ran on it
 */
public class Example
{
	private static final String[] FILES = {"topology.graphml", "specifications.graphml", "attacks.csv", "fcs__attack_surface_evidence.csv", "attack_surface.graphml"};

	public static void open() throws IOException
	{
		File dir = unpack();
		AppSession.getInstance().load(new File(dir, FILES[0]), new File(dir, FILES[1]), false);
		AnalysisResults.show(new File(dir, FILES[2]), new File(dir, FILES[3]), new File(dir, FILES[4]));
	}

	/**
	 * Copies the example out of the application, so it opens like any other files
	 */
	static File unpack() throws IOException
	{
		Path dir = Files.createTempDirectory("dashboard-example");
		dir.toFile().deleteOnExit();
		for (String name : FILES)
		{
			Path file = dir.resolve(name);
			file.toFile().deleteOnExit();
			try (InputStream in = Example.class.getResourceAsStream("/example/" + name))
			{
				if (in == null)
					throw new IOException("the example is missing " + name);
				Files.copy(in, file, StandardCopyOption.REPLACE_EXISTING);
			}
		}
		return dir.toFile();
	}
}
