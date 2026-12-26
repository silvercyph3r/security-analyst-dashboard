package edu.vcu.cyber.dashboard.util;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.io.InputStream;

public class EnvUtils
{

	public static void setGraphStreamRenderer()
	{
		System.setProperty("org.graphstream.ui.renderer", "org.graphstream.ui.j2dviewer.J2DGraphRenderer");
	}

	public static void setGlobalUIFont(javax.swing.plaf.FontUIResource f)
	{
		java.util.Enumeration keys = UIManager.getDefaults().keys();
		while (keys.hasMoreElements())
		{
			Object key = keys.nextElement();
			Object value = UIManager.get(key);
			if (value instanceof javax.swing.plaf.FontUIResource)
				UIManager.put(key, f);
		}
	}

	public static void listLookAndFeels()
	{
		for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels())
		{
			System.out.println(info.getClassName());
		}
	}

	/**
	 * Uses the look that ships with Java on every platform
	 */
	public static void setLookAndFeel()
	{
		for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels())
		{
			if (info.getName().equals("Nimbus"))
			{
				try
				{
					UIManager.put("control", new Color(245, 245, 245));
					UIManager.setLookAndFeel(info.getClassName());
				}
				catch (Exception e)
				{
					System.err.println("Keeping the default look: " + e);
				}
			}
		}
	}

	/**
	 * Registers the fonts that ship with the application, wherever it runs from
	 */
	public static void registerFonts()
	{
		GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
		for (String name : new String[]{"Light", "Regular", "Medium"})
		{
			try (InputStream in = EnvUtils.class.getResourceAsStream("/font/FiraSans-" + name + ".ttf"))
			{
				if (in != null)
					ge.registerFont(Font.createFont(Font.TRUETYPE_FONT, in));
			}
			catch (IOException | FontFormatException e)
			{
				System.err.println("Could not load the " + name + " font: " + e);
			}
		}
	}
}
