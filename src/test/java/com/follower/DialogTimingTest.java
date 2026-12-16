package com.follower;

import com.google.gson.Gson;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * WHEN a conversation delivers its answer.
 *
 * <p>Lives in the engine's own package because the seams it uses are: reaching
 * a node the real way needs a follower to face the player and a client to
 * compose a chathead from, and neither exists headlessly. The moment the answer
 * lands is worth pinning down on its own anyway - it is not a detail of
 * rendering, it is the difference between hearing the reply and missing it.
 */
public class DialogTimingTest
{
	@Rule
	public final TemporaryFolder folder = new TemporaryFolder();

	private DialogTree shippedTree() throws IOException
	{
		DialogLoader loader = new DialogLoader(new Gson());
		loader.initialise(folder.newFolder().toPath());
		DialogTree tree = loader.get("want-outing");
		assertNotNull("the shipped question tree", tree);
		return tree;
	}

	private static String answeringNode(DialogTree tree)
	{
		for (DialogTree.DialogNode node : tree.nodes)
		{
			if (node.answer != null)
			{
				return node.id;
			}
		}
		throw new AssertionError("the tree has no answering node");
	}




}
