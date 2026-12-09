package com.follower.speech;

import com.follower.sim.Harness;
import java.io.IOException;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

/**
 * "Don't say that" is offered only while the line is up and for a few seconds
 * after, on the engine's injectable clock; the follower's menu asks
 * {@code mutableLine()}.
 */
public class MuteWindowTest
{
	@Rule
	public final TemporaryFolder folder = new TemporaryFolder();

	private final long[] ms = {1_000_000L};

	@Test
	public void offeredInsideTheWindowAndNotAfterIt() throws IOException
	{
		Harness h = new Harness(folder.newFolder().toPath(), "{\"version\": 1, \"rules\": [{\"id\": \"one\","
			+ " \"group\": \"t\", \"cooldownMs\": 0, \"when\": {\"type\": \"healthBelow\", \"percent\": 50},"
			+ " \"say\": [\"only line\"]}]}");
		h.engine.setClock(() -> ms[0]);
		h.gameTicks(1);
		assertNull("nothing said yet", h.engine.mutableLine());

		h.game.hitpoints(10, 99);
		h.gameTicks(2);
		String text = h.spoken.get(0).text;
		h.engine.noteOnScreen(text, 4000);
		assertEquals("only line", h.engine.mutableLine());

		ms[0] += 4000 + SpeechEngine.MUTE_GRACE_MS - 1;
		assertEquals("still inside the grace", "only line", h.engine.mutableLine());
		ms[0] += 1;
		assertNull("window over", h.engine.mutableLine());
	}

	@Test
	public void aLineNoRuleSaidIsNeverOffered() throws IOException
	{
		Harness h = new Harness(folder.newFolder().toPath(), "{\"version\": 1, \"rules\": []}");
		h.engine.setClock(() -> ms[0]);
		h.engine.noteOnScreen("hello", 4000);
		assertNull(h.engine.mutableLine());
	}
}
