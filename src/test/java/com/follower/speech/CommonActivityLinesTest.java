package com.follower.speech;

import com.follower.sim.Harness;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;
import net.runelite.api.ChatMessageType;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Clue scrolls and Slayer, heard in the game's own words. The messages are
 * RuneLite's, from the tests of its Screenshot and Slayer plugins, colour tags
 * included: the tag falls between "completed" and the number, and a rule that
 * forgets it never fires and says nothing about it.
 */
public class CommonActivityLinesTest
{
	private static final String CLUE = "<col=3300ff>You have completed %s</col>";
	private static final String TASK = "<col=ef1020>You've completed %s<col=ef1020>; return to a Slayer master.";
	private static final int EASY_CASKET = 20546;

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

	/** The clue and Slayer rules that answered a message, over the next half minute. */
	private List<String> answers(ChatMessageType type, String message) throws IOException
	{
		Harness h = shipped();
		h.dispatch(TriggerEvent.chat(message, type.getType(), ""));
		ticks(h, 50);
		return h.spoken.stream().map(s -> s.rule.id)
			.filter(id -> id.startsWith("clue-") || id.startsWith("slayer-"))
			.collect(Collectors.toList());
	}

	private void answeredBy(String rule, String message) throws IOException
	{
		for (ChatMessageType type : new ChatMessageType[]{ChatMessageType.GAMEMESSAGE, ChatMessageType.SPAM})
		{
			assertEquals(type + ": " + message, List.of(rule), answers(type, message));
		}
		assertTrue("a player typing it: " + message, answers(ChatMessageType.PUBLICCHAT, message).isEmpty());
	}

	@Test
	public void aFinishedClueIsAnsweredByItsTier() throws IOException
	{
		answeredBy("clue-done", String.format(CLUE, "12 beginner Treasure Trails"));
		answeredBy("clue-done", String.format(CLUE, "7 easy Treasure Trails"));
		answeredBy("clue-done", String.format(CLUE, "2,823 medium Treasure Trails"));
		answeredBy("clue-done-hard", String.format(CLUE, "31 hard Treasure Trails"));
		answeredBy("clue-done-hard", String.format(CLUE, "8 elite Treasure Trails"));
		answeredBy("clue-done-master", String.format(CLUE, "3 master Treasure Trails"));
	}

	@Test
	public void theFirstAndTheRoundCluesHaveTheirOwnLines() throws IOException
	{
		answeredBy("clue-first", String.format(CLUE, "1 easy Treasure Trail"));
		answeredBy("clue-first", String.format(CLUE, "1 master Treasure Trail"));
		answeredBy("clue-round", String.format(CLUE, "50 hard Treasure Trails"));
		answeredBy("clue-round", String.format(CLUE, "1,000 medium Treasure Trails"));
		answeredBy("clue-done", String.format(CLUE, "1,050 medium Treasure Trails"));
	}

	@Test
	public void aFinishedTaskIsAnsweredThroughTheColourTags() throws IOException
	{
		answeredBy("slayer-task-done", String.format(TASK, "</col>1 task<col=ef1020> and will need</col> 4 more"));
		answeredBy("slayer-task-done", String.format(TASK, "</col>9 tasks <col=ef1020>and received </col>10 points"));
		answeredBy("slayer-task-done", String.format(TASK, "at least </col>16,000 tasks <col=ef1020>and received </col>15 points"));
		answeredBy("slayer-task-done-wild", String.format(TASK, "</col>9 Wilderness tasks <col=ef1020>and received </col>10 points"));
		answeredBy("slayer-streak", String.format(TASK, "</col>100 tasks <col=ef1020>and received </col>150 points"));
		answeredBy("slayer-streak", String.format(TASK, "</col>50 Wilderness tasks <col=ef1020>and received </col>125 points"));
	}

	@Test
	public void aSuperiorIsNoticed() throws IOException
	{
		answeredBy("slayer-superior", "A superior foe has appeared...");
	}

	@Test
	public void theMessagesThatOnlyLookAlikeAreLeftAlone() throws IOException
	{
		for (String message : new String[]{
			"Congratulations, you've completed an easy combat task: @ach_comp@Into the Den of Giants</col>.",
			"Your task has been cancelled.",
			"You have completed Charlie's task, here is your reward."})
		{
			assertTrue(message, answers(ChatMessageType.GAMEMESSAGE, message).isEmpty());
		}
	}

	@Test
	public void anUnopenedCasketIsMentionedAtMostOnceAnHour() throws IOException
	{
		Harness h = shipped();
		ticks(h, 3000);
		assertTrue("with none in the bag", h.firedBy("clue-casket").isEmpty());

		h.game.inventoryContaining(EASY_CASKET);
		// An hour and three quarters with it in the bag: once, then once more.
		ticks(h, 10_500);
		int said = h.firedBy("clue-casket").size();
		assertTrue("said " + said + " times in an hour and three quarters", said == 1 || said == 2);
	}
}
