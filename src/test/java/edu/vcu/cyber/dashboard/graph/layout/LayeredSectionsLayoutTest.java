package edu.vcu.cyber.dashboard.graph.layout;

import org.graphstream.graph.Graph;
import org.graphstream.graph.implementations.AdjacencyListGraph;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class LayeredSectionsLayoutTest
{
	private final Graph graph = new AdjacencyListGraph("test");

	private void node(String id, String type)
	{
		graph.addNode(id).setAttribute("attr.type", type);
	}

	private void edge(String from, String to)
	{
		graph.addEdge(from + "-" + to, from, to, true);
	}

	private void lay()
	{
		LayeredSectionsLayout layout = new LayeredSectionsLayout(graph);
		layout.registerSections("Mission", "Function", "Structure");
		layout.computePositions();
	}

	private double y(String id)
	{
		return graph.getNode(id).getNumber("y");
	}

	private void model()
	{
		node("loss", "Mission");
		node("hazard", "Mission");
		node("control", "Function");
		node("radio", "Structure");
	}

	private void assertStacked()
	{
		assertTrue(y("loss") > y("hazard") && y("hazard") > y("control") && y("control") > y("radio"));
	}

	@Test
	public void arrowsFromMissionToParts()
	{
		model();
		edge("loss", "hazard");
		edge("hazard", "control");
		edge("control", "radio");
		lay();
		assertStacked();
	}

	@Test
	public void arrowsFromPartsToMission()
	{
		model();
		edge("radio", "control");
		edge("control", "hazard");
		edge("hazard", "loss");
		lay();
		assertStacked();
	}

	@Test
	public void nodesThatDependOnEachOther()
	{
		model();
		edge("loss", "hazard");
		edge("hazard", "loss");
		lay();
		assertEquals(y("loss"), y("hazard"), 0);
	}

	@Test
	public void nodesOfAnUnknownType()
	{
		model();
		node("stray", "Rumour");
		edge("stray", "loss");
		lay();
		assertFalse(graph.getNode("stray").hasAttribute("y"));
		assertTrue(graph.getNode("loss").hasAttribute("y"));
	}
}
