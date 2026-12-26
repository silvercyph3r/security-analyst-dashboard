package edu.vcu.cyber.dashboard.util;

import edu.vcu.cyber.dashboard.av.AttackVector;
import edu.vcu.cyber.dashboard.av.AttackVectors;
import edu.vcu.cyber.dashboard.ui.BucketPanel;
import org.junit.Assume;
import org.junit.Test;

import java.awt.GraphicsEnvironment;
import java.io.File;
import java.io.IOException;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class BucketDataTest
{
	private static AttackVector attack(String database, String id, String contents)
	{
		AttackVector av = new AttackVector(database, id);
		av.description = "A \"quoted\", awkward name";
		av.contents = contents;
		return AttackVectors.addAttack(av, "Radio");
	}

	@Test
	public void whatIsSavedComesBack() throws IOException
	{
		Assume.assumeFalse("needs a display", GraphicsEnvironment.isHeadless());
		AttackVectors.clearAll();
		AttackVector kept = attack("CWE", "20", "one\ntwo, \"three\""), other = attack("CAPEC", "148", "x");
		kept.inBucket = true;

		File file = File.createTempFile("bucket", ".csv");
		file.deleteOnExit();
		BucketData.saveBukkitData(file);

		kept.inBucket = false;
		other.inBucket = true;
		BucketData.loadBukkitData(new BucketPanel(), file);
		assertTrue(kept.inBucket);
		assertFalse(other.inBucket);
	}
}
