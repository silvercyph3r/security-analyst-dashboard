package edu.vcu.cyber.dashboard.project;

import edu.vcu.cyber.dashboard.Application;
import edu.vcu.cyber.dashboard.av.AttackVectors;
import edu.vcu.cyber.dashboard.data.GraphData;
import edu.vcu.cyber.dashboard.data.GraphType;
import edu.vcu.cyber.dashboard.util.CSVParser;
import edu.vcu.cyber.dashboard.util.EnvUtils;
import edu.vcu.cyber.dashboard.util.GraphMLParser;
import org.junit.Assume;
import org.junit.Test;

import javax.swing.SwingUtilities;
import java.awt.GraphicsEnvironment;
import java.io.File;
import java.io.IOException;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * The authors' own system and results, read the way the application reads them
 */
public class ExampleTest
{
	@Test
	public void everyRowOfTheResultsIsRead() throws IOException
	{
		File dir = Example.unpack();
		AttackVectors.clearAll();
		assertEquals(10080, CSVParser.readCSV(new File(dir, "attacks.csv")));
		assertEquals(274, CSVParser.readCSV(new File(dir, "fcs__attack_surface_evidence.csv")));
		AttackVectors.resolveAttacks();
		assertEquals(228, AttackVectors.numCapec);
		assertEquals(391, AttackVectors.numCwe);
		assertEquals(6495, AttackVectors.numCve);
		assertNotNull(AttackVectors.getAttackVector("CWE-20"));
		assertTrue(AttackVectors.getAttackVector("CVE-2017-1255").contents.endsWith("IBM X-Force ID: 124675."));
	}

	@Test
	public void theModelsAreRead() throws IOException
	{
		File dir = Example.unpack();
		GraphData topology = GraphMLParser.parse(new File(dir, "topology.graphml"), GraphType.TOPOLOGY);
		assertEquals(13, topology.getNodes().size());
		assertNotNull(topology.getNode("Primary Application Processor"));
		assertEquals(22, GraphMLParser.parse(new File(dir, "specifications.graphml"), GraphType.SPECIFICATIONS).getNodes().size());
	}

	@Test
	public void theWholeApplicationOpensIt() throws Exception
	{
		Assume.assumeFalse("needs a display", GraphicsEnvironment.isHeadless());
		EnvUtils.setLookAndFeel();
		EnvUtils.setGraphStreamRenderer();
		SwingUtilities.invokeAndWait(() -> new Application().run());

		SwingUtilities.invokeAndWait(() ->
		{
			AppSession session = AppSession.getInstance();
			assertEquals(13, session.getTopGraph().getGraph().getNodeCount());
			assertEquals(22, session.getSpecGraph().getGraph().getNodeCount());
			assertEquals("CAPEC and CWE are shown, CVE only on request", 619, session.getAvGraph().getGraph().getNodeCount());
			Application.getInstance().getGui().dispose();
		});
	}
}
