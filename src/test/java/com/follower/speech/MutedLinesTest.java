package com.follower.speech;

import com.follower.sim.Harness;
import java.io.IOException;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** A sentence the player muted is never said again, whatever fills its placeholders. */
public class MutedLinesTest
{
	@Rule
	public final TemporaryFolder folder = new TemporaryFolder();

	private final long[] ms = {1_000_000L};

	private static final String THREE = "{\"id\": \"three\", \"group\": \"t\", \"cooldownMs\": 0,"
		+ " \"when\": {\"type\": \"healthBelow\", \"percent\": 50},"
		+ " \"say\": [\"alpha, with a comma\", \"beta\", \"gamma\"]}";

	private static final String ONE = "{\"id\": \"one\", \"group\": \"t\", \"cooldownMs\": 0,"
		+ " \"when\": {\"type\": \"healthBelow\", \"percent\": 50}, \"say\": [\"only line\"]}";

	private Harness harness(String body) throws IOException
	{
		Harness h = new Harness(folder.newFolder().toPath(), "{\"version\": 1, \"rules\": [" + body + "]}");
		h.engine.setClock(() -> ms[0]);
		h.engine.setGlobalCooldownMs(3000L);
		h.gameTicks(1);
		return h;
	}

	private void ticks(Harness h, int count)
	{
		for (int i = 0; i < count; i++)
		{
			ms[0] += 600;
			h.gameTick();
		}
	}

	private static Set<String> set(String... lines)
	{
		return new LinkedHashSet<>(java.util.Arrays.asList(lines));
	}

	@Test
	public void thePickerNeverDrawsAMutedLine() throws IOException
	{
		Harness h = harness(THREE);
		SpeechRule rule = h.rule("three");
		Set<String> muted = set("beta");
		for (int i = 0; i < 60; i++)
		{
			String line = rule.pickPhrase(new HashSet<>(), l -> 0, muted::contains);
			assertFalse("beta is muted", "beta".equals(line));
			assertFalse(line.isEmpty());
		}
	}

	@Test
	public void aRuleWithEveryLineMutedPicksNothingAndDoesNotSpin() throws IOException
	{
		Harness h = harness(THREE);
		SpeechRule rule = h.rule("three");
		Set<String> all = set("alpha, with a comma", "beta", "gamma");
		assertEquals("", rule.pickPhrase(new HashSet<>(), l -> 0, all::contains));
		assertTrue(rule.allLinesMuted(all::contains));
		assertEquals("", harness(ONE).rule("one").pickPhrase(new HashSet<>(), l -> 0, set("only line")::contains));
	}

	@Test
	public void aRuleWithEveryLineMutedStaysSilentInTheEngine() throws IOException
	{
		Harness h = harness(ONE);
		h.engine.setMutedLines(set("only line"));
		h.game.hitpoints(10, 99);
		ticks(h, 5);
		assertTrue(h.spoken.isEmpty());
	}

	@Test
	public void unmutingRestoresTheLine() throws IOException
	{
		Harness h = harness(ONE);
		h.engine.setMutedLines(set("only line"));
		h.game.hitpoints(10, 99);
		ticks(h, 3);
		assertTrue(h.spoken.isEmpty());
		h.engine.setMutedLines(Collections.emptySet());
		h.game.hitpoints(99, 99);
		ticks(h, 3);
		h.game.hitpoints(10, 99);
		ticks(h, 3);
		assertEquals(1, h.firedBy("one").size());
	}

	@Test
	public void theEngineRemembersTheTemplateOfTheLineJustSaid() throws IOException
	{
		Harness h = harness(ONE);
		h.game.hitpoints(10, 99);
		ticks(h, 3);
		assertEquals("only line", h.engine.templateOf(h.spoken.get(0).text));
		assertNull(h.engine.templateOf("something else"));
	}

	@Test
	public void mutesSurviveARestartAndCommasAndForgetting() throws IOException
	{
		String stored = MutedLines.encode(set("alpha, with a comma", "beta"));
		assertEquals(set("alpha, with a comma", "beta"), MutedLines.decode(stored));
		assertTrue(MutedLines.decode(null).isEmpty());
		assertTrue(MutedLines.decode("\n \n").isEmpty());

		// A new engine fed the stored value skips them.
		Harness h = harness(THREE);
		h.engine.setMutedLines(MutedLines.decode(stored));
		for (int i = 0; i < 30; i++)
		{
			assertEquals("gamma", h.rule("three").pickPhrase(new HashSet<>(), l -> 0,
				MutedLines.decode(stored)::contains));
		}
		// Forgetting everything is not a way to hear them again.
		h.engine.forget();
		h.game.hitpoints(10, 99);
		ticks(h, 5);
		for (Harness.Spoken said : h.spoken)
		{
			assertEquals("gamma", said.text);
		}
	}
}
