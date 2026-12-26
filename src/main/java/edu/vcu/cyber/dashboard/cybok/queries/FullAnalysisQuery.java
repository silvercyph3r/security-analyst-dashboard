package edu.vcu.cyber.dashboard.cybok.queries;

import edu.vcu.cyber.dashboard.Application;
import edu.vcu.cyber.dashboard.Config;
import edu.vcu.cyber.dashboard.cybok.CybokQuery;
import edu.vcu.cyber.dashboard.project.AnalysisResults;

import java.io.IOException;

public class FullAnalysisQuery extends CybokQuery<FullAnalysisQuery> implements CybokQuery.Result<FullAnalysisQuery>
{
	private final String input;
	
	public FullAnalysisQuery(String input)
	{
		this(input, null);
	}
	
	public FullAnalysisQuery(String input, CybokQuery.Result<FullAnalysisQuery> resultHandler)
	{
		super(resultHandler);
		setResultHandler(this);
		this.input = input;
	}
	
	@Override
	public void onExecute()
	{
		Application.getInstance().setStatusLabel("Analysing system topology...");
	}
	
	@Override
	public String[] searchQuery()
	{
		Config.HIDDEN_DATA.mkdirs();
		Config.FILE_AV_GRAPH.delete(); // so that old results are never shown for a new system
		return new String[]{"-i", input, "-o", Config.HIDDEN_DATA.getAbsoluteFile().toString() + "/tmp"};
	}
	
	
	@Override
	public void onMessage(String line)
	{
		System.out.println(line);
	}

	@Override
	public void onFinish(boolean error)
	{
		super.onFinish(error);
	}
	
	@Override
	public void onResult(FullAnalysisQuery query)
	{
		if (!Config.FILE_AV_GRAPH.exists())
		{
			Application.getInstance().showProblem("cybok-cli finished without writing any results.\nTo see why, run it yourself:\n\npython3 cybok -i " + input);
			return;
		}
		try
		{
			AnalysisResults.show(Config.FILE_AV_GRAPH, Config.FILE_ATTACK_SURFACE_EV, Config.FILE_ATTACK_SURFACE);
		}
		catch (IOException e)
		{
			Application.getInstance().showProblem("Could not read the results: " + e.getMessage());
		}
	}
}
