package edu.vcu.cyber.dashboard.project;

import edu.vcu.cyber.dashboard.Application;
import edu.vcu.cyber.dashboard.Config;
import edu.vcu.cyber.dashboard.SystemConfiguration;
import edu.vcu.cyber.dashboard.cybok.CybokQueryHandler;
import edu.vcu.cyber.dashboard.cybok.queries.FullAnalysisQuery;
import edu.vcu.cyber.dashboard.data.GraphData;
import edu.vcu.cyber.dashboard.util.GraphExporter;

import java.io.File;

public class GraphAnalysis
{
	
	
	public static void analyseTopologyGraph()
	{
		String missing = SystemConfiguration.whatAnalysisNeeds();
		if (missing != null)
		{
			Application.getInstance().showProblem(missing);
			return;
		}

		GraphData graphData = AppSession.getInstance().getTopGraph();

		Config.HIDDEN_DATA.mkdirs();
		File file = new File(Config.HIDDEN_DATA, "topology.graphml");
		
		GraphExporter.exportGraph(graphData, file);
		
		CybokQueryHandler.sendQuery(new FullAnalysisQuery(file.getAbsolutePath()));
	}
	
	
}
