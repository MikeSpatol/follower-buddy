package com.follower.speech;

import com.follower.sim.Harness;
import java.io.IOException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.runelite.api.ChatMessageType;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * The 39 bosses that had nothing to say (C3, D27 to D32). Each speaks at four
 * moments: on sight before the follower has seen one die, on sight after, on
 * a hard hit while it is in view, and when it dies. The names are written out
 * here rather than read from the rules, so a misspelt name in a rule fails.
 */
public class BossMomentsTest
{
	private static final Map<String, String> BOSSES = new LinkedHashMap<>();

	static
	{
		String[][] table = {
			{"boss-tempoross", "Tempoross"}, {"boss-hespori", "Hespori"},
			{"boss-royal-titans", "Branda the Fire Queen", "Eldric the Ice King"},
			{"boss-blood-moon", "Blood Moon"}, {"boss-blue-moon", "Blue Moon"},
			{"boss-eclipse-moon", "Eclipse Moon"}, {"boss-doom-of-mokhaiotl", "Doom of Mokhaiotl"},
			{"boss-dagannoth-kings", "Dagannoth Rex", "Dagannoth Prime", "Dagannoth Supreme"},
			{"boss-tormented-demon", "Tormented Demon"}, {"boss-gemstone-crab", "Gemstone Crab"},
			{"boss-shellbane-gryphon", "Shellbane Gryphon"}, {"boss-maggot-king", "Maggot King"},
			{"boss-mimic", "The Mimic"}, {"boss-deranged-archaeologist", "Deranged Archaeologist"},
			{"boss-ahrim", "Ahrim the Blighted"}, {"boss-dharok", "Dharok the Wretched"},
			{"boss-guthan", "Guthan the Infested"}, {"boss-karil", "Karil the Tainted"},
			{"boss-torag", "Torag the Corrupted"}, {"boss-verac", "Verac the Defiled"},
			{"boss-tekton", "Tekton"}, {"boss-vasa", "Vasa Nistirio"}, {"boss-vanguard", "Vanguard"},
			{"boss-vespula", "Vespula"}, {"boss-muttadile", "Muttadile"}, {"boss-ice-demon", "Ice demon"},
			{"boss-skeletal-mystic", "Skeletal Mystic"},
			{"boss-maiden", "The Maiden of Sugadinti"}, {"boss-bloat", "Pestilent Bloat"},
			{"boss-nylocas-vasilias", "Nylocas Vasilias"}, {"boss-sotetseg", "Sotetseg"}, {"boss-xarpus", "Xarpus"},
			{"boss-akkha", "Akkha"}, {"boss-baba", "Ba-Ba"}, {"boss-kephri", "Kephri"}, {"boss-zebak", "Zebak"},
		};
		for (String[] row : table)
		{
			for (int i = 1; i < row.length; i++)
			{
				BOSSES.put(row[i], row[0]);
			}
		}
	}

	/** Never killed in front of the follower: subdued, or dug back into the ground. */
	private static boolean neverDies(String rule)
	{
		return rule.equals("boss-tempoross") || rule.equals("boss-gemstone-crab");
	}

	private static final int ID = 9000;

	@Rule
	public final TemporaryFolder folder = new TemporaryFolder();

	private final long[] ms = {1_800_000_000_000L};

	private Harness shipped() throws IOException
	{
		Harness h = new Harness(folder.newFolder().toPath());
		h.engine.setClock(() -> ms[0]);
		h.game.at(3222, 3218, 0);
		ticks(h, 20);
		h.spoken.clear();
		return h;
	}

	private void ticks(Harness h, int count)
	{
		for (int i = 0; i < count; i++)
		{
			ms[0] += 600;
			h.game.cameraMoved();
			h.gameTick();
		}
	}

	/** The boss lines said since the last look, by rule, and forgets them. */
	private List<String> said(Harness h)
	{
		List<String> ids = h.spoken.stream().map(s -> s.rule.id)
			.filter(id -> id.startsWith("boss-")).collect(Collectors.toList());
		h.spoken.clear();
		return ids;
	}

	private List<String> spawn(Harness h, String name)
	{
		h.dispatch(TriggerEvent.npc(TriggerEvent.Type.NPC_SPAWN, ID, name));
		ticks(h, 20);
		return said(h);
	}

	@Test
	public void eachIsMetWithAFirstMeetingLine() throws IOException
	{
		for (Map.Entry<String, String> boss : BOSSES.entrySet())
		{
			assertEquals(boss.getKey(), List.of(boss.getValue() + "-new"), spawn(shipped(), boss.getKey()));
		}
	}

	@Test
	public void onceOneHasDiedItIsMetLikeAnOldFoe() throws IOException
	{
		for (Map.Entry<String, String> boss : BOSSES.entrySet())
		{
			Harness h = shipped();
			String rule = boss.getValue();
			if (neverDies(rule))
			{
				// Met once ever, then from the next day on: a second meeting the
				// same day says nothing rather than greet it as an old foe.
				assertEquals(boss.getKey(), List.of(rule + "-new"), spawn(h, boss.getKey()));
				assertEquals(boss.getKey(), List.of(), spawn(h, boss.getKey()));
				h.engine.getContext().restoreSpokenOnce(null,
					Map.of(rule + "-new", LocalDate.now().toEpochDay() - 1));
			}
			else
			{
				// Any of a shared rule's bosses will do: the Kings are met as old
				// foes whichever of them the follower saw die.
				String other = BOSSES.entrySet().stream().filter(e -> e.getValue().equals(rule))
					.reduce((a, b) -> b).get().getKey();
				h.engine.getContext().tally("kill:" + other.toLowerCase());
			}
			assertEquals(boss.getKey(), List.of(rule + "-seen"), spawn(h, boss.getKey()));
		}
	}

	@Test
	public void aHardHitWithItInViewIsAnswered() throws IOException
	{
		for (Map.Entry<String, String> boss : BOSSES.entrySet())
		{
			Harness h = shipped();
			h.game.spawnNpc(ID, boss.getKey(), 300);
			ticks(h, 2);
			// Half the time: forty hits is a one in a trillion chance of silence.
			for (int i = 0; i < 40 && h.firedBy(boss.getValue() + "-fight").isEmpty(); i++)
			{
				h.dispatch(TriggerEvent.damageTaken(15));
				ticks(h, 1);
			}
			assertEquals(boss.getKey(), List.of(boss.getValue() + "-fight"), said(h));
		}
	}

	@Test
	public void aSmallHitOrNoBossSaysNothing() throws IOException
	{
		Harness small = shipped();
		small.game.spawnNpc(ID, "Tekton", 300);
		Harness away = shipped();
		for (int i = 0; i < 40; i++)
		{
			small.dispatch(TriggerEvent.damageTaken(14));
			away.dispatch(TriggerEvent.damageTaken(40));
			ticks(small, 1);
			ticks(away, 1);
		}
		assertTrue("a hit of 14", said(small).isEmpty());
		assertTrue("no boss in view", said(away).isEmpty());
	}

	@Test
	public void itsDeathIsAnswered() throws IOException
	{
		for (Map.Entry<String, String> boss : BOSSES.entrySet())
		{
			if (neverDies(boss.getValue()))
			{
				continue;
			}
			Harness h = shipped();
			h.dispatch(TriggerEvent.kill(ID, boss.getKey(), 300, 1));
			ticks(h, 20);
			assertEquals(boss.getKey(), List.of(boss.getValue() + "-kill"), said(h));
		}
	}

	@Test
	public void temporossIsAnsweredWhenTheGameCountsItSubdued() throws IOException
	{
		Harness h = shipped();
		h.dispatch(TriggerEvent.killCount("Tempoross", 12, 11));
		ticks(h, 20);
		assertEquals(List.of("boss-tempoross-kill"), said(h));
	}

	@Test
	public void theCrabRunningOutIsAnsweredButWalkingOffIsNot() throws IOException
	{
		Harness killed = shipped();
		killed.dispatch(TriggerEvent.kill(ID, "Gemstone Crab", 160, 1));
		ticks(killed, 20);
		assertEquals("its health bar run out", List.of("boss-gemstone-crab-kill"), said(killed));

		Harness shoved = shipped();
		shoved.dispatch(TriggerEvent.chat("The burrowing crab forces you out of its way.",
			ChatMessageType.GAMEMESSAGE.getType(), ""));
		ticks(shoved, 20);
		assertEquals("standing under it as it digs", List.of("boss-gemstone-crab-kill"), said(shoved));

		Harness passing = shipped();
		passing.dispatch(TriggerEvent.npc(TriggerEvent.Type.NPC_DESPAWN, ID, "Gemstone Crab"));
		ticks(passing, 20);
		assertTrue("left behind, not dug away", said(passing).isEmpty());
	}

	@Test
	public void bossesThatComeTogetherSayOneLine() throws IOException
	{
		for (String[] together : new String[][]{
			{"Dagannoth Rex", "Dagannoth Prime", "Dagannoth Supreme"},
			{"Branda the Fire Queen", "Eldric the Ice King"}})
		{
			Harness h = shipped();
			for (String name : together)
			{
				h.dispatch(TriggerEvent.npc(TriggerEvent.Type.NPC_SPAWN, ID, name));
			}
			ticks(h, 20);
			assertEquals(together[0], 1, said(h).size());
		}
	}
}
