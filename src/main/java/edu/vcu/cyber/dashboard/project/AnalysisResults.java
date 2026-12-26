package edu.vcu.cyber.dashboard.project;

import edu.vcu.cyber.dashboard.Application;
import edu.vcu.cyber.dashboard.av.AttackVectors;
import edu.vcu.cyber.dashboard.av.VisHandler;
import edu.vcu.cyber.dashboard.data.GraphData;
import edu.vcu.cyber.dashboard.data.GraphType;
import edu.vcu.cyber.dashboard.data.NodeData;
import edu.vcu.cyber.dashboard.util.Attributes;
import edu.vcu.cyber.dashboard.util.CSVParser;
import edu.vcu.cyber.dashboard.util.GraphMLParser;
import edu.vcu.cyber.dashboard.util.Utils;

import java.io.File;
import java.io.IOException;

/**
 * Shows what cybok-cli found, whether it ran just now or somewhere else
 */
public class AnalysisResults
{
	private static final String SUFFIX = "_full_analysis.csv";

	/**
	 * Opens NAME_full_analysis.csv, and the files cybok-cli writes next to it if they are there
	 */
	public static void open(File attacks) throws IOException
	{
		String name = attacks.getName();
		String prefix = name.endsWith(SUFFIX) ? name.substring(0, name.length() - SUFFIX.length()) : name;
		File folder = attacks.getAbsoluteFile().getParentFile();
		show(attacks, new File(folder, prefix + "__attack_surface_evidence.csv"), new File(folder, prefix + "_attack_surface_graph.graphml"));
	}

	/**
	 * @param attacks  the attack vectors that apply to the system
	 * @param evidence the attack vectors that apply to its attack surface (may be missing)
	 * @param surface  the attack surface itself (may be missing)
	 */
	public static void show(File attacks, File evidence, File surface) throws IOException
	{
		AttackVectors.clearAll();
		int read = CSVParser.readCSV(attacks);
		if (evidence.exists())
			read += CSVParser.readCSV(evidence);
		AttackVectors.resolveAttacks();
		VisHandler.dataUpdate();

		if (surface.exists())
		{
			GraphData top = AppSession.getInstance().getTopGraph();
			GraphMLParser.parse(surface, GraphType.ATTACK_SURFACE).getNodes().forEach(node ->
			{
				if (top.getNode(node.getId()) == null)
				{
					NodeData added = top.addNode(node.getId());
					node.getTargets().forEach(t -> top.addEdge(node.getId(), t.getId()));
					added.setAttribute(Attributes.ATTACK_SURFACE, "true");
				}
			});
		}
		Utils.updateAttackSurfaces();

		Application.getInstance().setStatusLabel(read == 0 ? "No attack vectors found in " + attacks.getName()
				: String.format("%d attack patterns, %d weaknesses and %d vulnerabilities", AttackVectors.numCapec, AttackVectors.numCwe, AttackVectors.numCve));
	}
}
