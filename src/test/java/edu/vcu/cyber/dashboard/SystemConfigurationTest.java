package edu.vcu.cyber.dashboard;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class SystemConfigurationTest
{
	@Test
	public void knowsWhichPythonIsRecentEnough()
	{
		for (String version : new String[]{"Python 3.6.4", "Python 3.10.0", "Python 3.13.18", "Python 4.0"})
			assertTrue(version, SystemConfiguration.isRecentPython(version));
		for (String version : new String[]{"Python 2.7.18", "Python 3.5.1", "", "command not found"})
			assertFalse(version, SystemConfiguration.isRecentPython(version));
	}
}
