package com.follower.speech;

import com.follower.sim.Harness;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Nothing said while the player types in the chatbox, enters the bank PIN,
 * searches the Grand Exchange or has the world map up. The plugin folds all
 * four into one flag each tick; the engine holds a line that waits its turn
 * and drops chatter, as in a dialogue.
 */
public class QuietMomentTest
{
	@Rule
	public final TemporaryFolder folder = new TemporaryFolder();

	private final long[] ms = {1_000_000L};

	private final List<String> held = new ArrayList<>();

	private Harness harness(String... bodies) throws IOException
	{
		Harness h = new Harness(folder.newFolder().toPath(),
			"{\"version\": 1, \"rules\": [" + String.join(",", bodies) + "]}");
		h.engine.setClock(() -> ms[0]);
		h.engine.setGlobalCooldownMs(3000L);
		h.engine.setOnSuppressed((rule, why) -> held.add(rule.describe() + ":" + why));
		h.gameTicks(1);
		return h;
	}

	private static final String CHATTY = "{\"id\": \"chatty\", \"group\": \"t\", \"cooldownMs\": 0,"
		+ " \"when\": {\"type\": \"healthBelow\", \"percent\": 50}, \"say\": [\"ouch\"]}";

	private static final String QUEST = "{\"id\": \"quest\", \"group\": \"t\", \"cooldownMs\": 0,"
		+ " \"occasion\": true, \"when\": {\"type\": \"questComplete\"}, \"say\": [\"Done and witnessed.\"]}";

	private void ticks(Harness h, int count)
	{
		for (int i = 0; i < count; i++)
		{
			ms[0] += 600;
			h.gameTick();
		}
	}

	@Test
	public void chatterIsNotSaidWhileBusyAndTheTranscriptSaysWhy() throws IOException
	{
		Harness h = harness(CHATTY);
		h.engine.setQuietMoment(true);
		h.game.hitpoints(10, 99);
		ticks(h, 2);
		assertTrue("nothing said while busy", h.firedBy("chatty").isEmpty());
		assertEquals("chatty:busy", held.get(0));
	}

	@Test
	public void anOccasionIsHeldNotDroppedAndSaidOnceTheMomentEnds() throws IOException
	{
		Harness h = harness(QUEST);
		h.engine.setQuietMoment(true);
		h.dispatch(TriggerEvent.questComplete("Children of the Sun"));
		ticks(h, 100);
		assertTrue("not over the typing", h.firedBy("quest").isEmpty());

		h.engine.setQuietMoment(false);
		ticks(h, 1);
		assertEquals("said once it is over", 1, h.firedBy("quest").size());
		ticks(h, 20);
		assertEquals("and only once", 1, h.firedBy("quest").size());
	}

	@Test
	public void theMuteIsStillTheFirstReason() throws IOException
	{
		Harness h = harness(CHATTY);
		h.engine.setMuted(true);
		h.engine.setQuietMoment(true);
		h.game.hitpoints(10, 99);
		ticks(h, 2);
		assertEquals("chatty:muted", held.get(0));
	}

	@Test
	public void speechIsUnchangedWhenNotBusy() throws IOException
	{
		Harness h = harness(CHATTY);
		h.game.hitpoints(10, 99);
		ticks(h, 2);
		assertEquals(1, h.firedBy("chatty").size());
		assertTrue(held.isEmpty());
	}
}
