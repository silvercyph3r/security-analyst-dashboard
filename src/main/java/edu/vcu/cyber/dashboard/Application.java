package edu.vcu.cyber.dashboard;

import edu.vcu.cyber.dashboard.av.VisHandler;
import edu.vcu.cyber.dashboard.cybok.CybokQueryHandler;
import edu.vcu.cyber.dashboard.av.AttackVectors;
import edu.vcu.cyber.dashboard.data.GraphData;
import edu.vcu.cyber.dashboard.data.GraphType;
import edu.vcu.cyber.dashboard.graph.listeners.AVActionListener;
import edu.vcu.cyber.dashboard.graph.listeners.IBDActionListener;
import edu.vcu.cyber.dashboard.graph.layout.LayeredSectionsLayout;
import edu.vcu.cyber.dashboard.graph.renderer.SectionRenderer;
import edu.vcu.cyber.dashboard.project.AppSession;
import edu.vcu.cyber.dashboard.project.Example;
import edu.vcu.cyber.dashboard.ui.DashboardUI;
import edu.vcu.cyber.dashboard.av.AVGraphVisHandler;
import edu.vcu.cyber.dashboard.ui.graphpanel.GraphPanel;

import javax.swing.*;
import java.io.File;
import java.io.IOException;

public class Application
{
	
	private static Application instance;
	
	public static Application getInstance()
	{
		return instance;
	}
	
	private DashboardUI gui;
	private AppSession session;
	
	public Application()
	{
		instance = this;
	}
	
	
	/**
	 * Runs the application
	 * - Loads the UI
	 * - Loads the graphs to be displayed on the UI
	 */
	public void run(String... files)
	{
		gui = new DashboardUI();
		gui.display();
		
		
		openProject(new AppSession());

		if (files.length > 0)
		{
			session.load(new File(files[0]), new File(files.length > 1 ? files[1] : ""), false);
			setStatusLabel("Opened " + files[0]);
		}
		else
		{
			openExample();
		}
	}

	/**
	 * Shows the system from the papers, so there is something to look at from the start
	 */
	public void openExample()
	{
		try
		{
			Example.open();
		}
		catch (IOException e)
		{
			showProblem("Could not open the example: " + e.getMessage());
		}
	}

	/**
	 * Tells the user what went wrong, in a window they can copy the text from
	 */
	public void showProblem(String text)
	{
		JTextArea message = new JTextArea(text);
		message.setEditable(false);
		message.setOpaque(false);
		JOptionPane.showMessageDialog(gui, message, "Security Analyst Dashboard", JOptionPane.WARNING_MESSAGE);
	}
	
	/**
	 * Loads all the graphs to be displays on the UI
	 */
	public void openProject(AppSession session)
	{
		this.session = session;
//		session.load();
		session.createIfNotExist(GraphType.TOPOLOGY);
		session.createIfNotExist(GraphType.ATTACK_SURFACE);
		session.createIfNotExist(GraphType.SPECIFICATIONS);

		GraphData graphData = session.createIfNotExist(GraphType.ATTACKS);
		graphData.generateGraph();
		VisHandler.register(new AVGraphVisHandler(Application.getInstance().getSession().getAvGraph()));

		setupTopologyGraph();
		setupSpecificationsGraph();
		setupAttackVectorGraph();
		Application.getInstance().getGui().setUseSpecGraph(false);
		
	}
	
	/**
	 * Loads the Topology Graph data and generates the graph
	 * then adds the graph to the GraphPanel to be shown in the UI
	 */
	private void setupTopologyGraph()
	{
		GraphData graph = session.getTopGraph();
		GraphPanel gp = gui.getTopGraphPanel();
		gp.setGraph(graph);
		gp.getViewer().enableAutoLayout();
		gp.setGraphActionListener(new IBDActionListener(session));
		if (!CybokQueryHandler.isCybokInstalled())
		{
			AppSession.getInstance().toggleAttackSurfaces();
		}
	}
	
	/**
	 * Loads the Specifications data and generates the graph
	 * then adds the graph to the GraphPanel to be shown in the UI
	 */
	private void setupSpecificationsGraph()
	{
//		if (Config.USE_SPEC_GRAPH)
//		{
			GraphData graph = session.getSpecGraph();
			GraphPanel gp = gui.getSpecGraphPanel();
			gp.setGraph(graph);
			gp.setGraphActionListener(new IBDActionListener(session));
			
//			LayeredSectionsLayout sectionsLayout = new LayeredSectionsLayout(graph.getGraph());
//			sectionsLayout.registerSections("Mission", "Function", "Structure");
//			sectionsLayout.computePositions();
//
			gp.getViewer().disableAutoLayout();
//
//			gp.setBackgroundRenderer(new SectionRenderer(sectionsLayout, gp));
//		}
	}
	
	/**
	 * Loads the Attack Vector Graph data and generates the graph
	 * then adds the graph to the GraphPanel to be shown in the UI
	 */
	private void setupAttackVectorGraph()
	{
		GraphData graph = session.getAvGraph();
		GraphPanel gp = gui.getAvGraphPanel();
		gp.setGraph(graph);
		gp.setGraphActionListener(new AVActionListener(session));
		gp.getViewer().enableAutoLayout();
		
		//TODO: parse the description vector stuff and set attributes for the visual stuffs
		
//		AttackVectors.setVisualizer(new AVGraphVisHandler(graph));
		
	}
	
	/**
	 * @return the instance of the UI
	 */
	public DashboardUI getGui()
	{
		return gui;
	}
	
	/**
	 * @return an instance of the AppSession
	 */
	public AppSession getSession()
	{
		return session;
	}
	
	/**
	 * sets the text of the status label at the bottom of the UI
	 */
	public void setStatusLabel(String text)
	{
		SwingUtilities.invokeLater(() ->
		{
			if(gui != null)
			gui.setStatusLabel(text);
			else
				System.out.println("Status: " + text);
		});
	}
	
}
