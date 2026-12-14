package com.follower.speech;

import com.follower.sim.Harness;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * The places that had nothing to say (C5, D34 to D37): nine in Varlamore and
 * six minigames. The regions are written out here rather than read from the
 * rules, so a mistyped region in a rule fails.
 */
public class NewPlacesTest
{
	private static final Map<String, int[]> PLACES = new LinkedHashMap<>();

	static
	{
		PLACES.put("area-civitas-illa-fortis", new int[]{6448, 6449, 6704, 6705, 6960, 6961});
		PLACES.put("area-cam-torum", new int[]{5525, 5780, 5781, 6037});
		PLACES.put("area-aldarin", new int[]{5421});
		PLACES.put("area-auburnvale", new int[]{5428, 5684});
		PLACES.put("area-tlati-rainforest", new int[]{5168});
		PLACES.put("area-ralos-rise", new int[]{5424, 5425, 5679, 5680, 5681, 5682});
		PLACES.put("area-hunter-guild", new int[]{6191, 6291});
		PLACES.put("area-fortis-colosseum", new int[]{7216, 7316});
		PLACES.put("area-stranglewood", new int[]{4403, 4404, 4659, 4660, 4661, 4916});
		PLACES.put("area-tithe-farm", new int[]{7222});
		PLACES.put("area-soul-wars", new int[]{8493, 8748, 8749, 9005});
		PLACES.put("area-giants-foundry", new int[]{13491});
		PLACES.put("area-hallowed-sepulchre", new int[]{8797, 9051, 9052, 9053, 9054, 9309, 9563, 9565, 9821,
			10074, 10075, 10077});
		PLACES.put("area-last-man-standing", new int[]{13658, 13659, 13660, 13914, 13915, 13916, 13918, 13919,
			13920, 14174, 14175, 14176, 14430, 14431, 14432});
	}

	/** Played in an instance, where the tile you stand on is not the real region. */
	private static final List<String> INSTANCED = List.of("area-soul-wars", "area-giants-foundry",
		"area-hallowed-sepulchre", "area-last-man-standing");

	/** A region with no place rule, where every test starts. */
	private static final int NOWHERE_NAMED = 5432;

	@Rule
	public final TemporaryFolder folder = new TemporaryFolder();

	private final long[] ms = {1_800_000_000_000L};

	private Harness shipped() throws IOException
	{
		Harness h = new Harness(folder.newFolder().toPath());
		h.engine.setClock(() -> ms[0]);
		stand(h, NOWHERE_NAMED, NOWHERE_NAMED);
		h.spoken.clear();
		return h;
	}

	/** Stands on a tile in one region with others loaded round it, and says which place lines played. */
	private List<String> stand(Harness h, int on, int... loaded)
	{
		h.game.at((on >> 8) * 64 + 32, (on & 0xFF) * 64 + 32, 0);
		h.game.regions(loaded);
		for (int i = 0; i < 20; i++)
		{
			ms[0] += 600;
			h.game.cameraMoved();
			h.gameTick();
		}
		List<String> ids = h.spoken.stream().map(s -> s.rule.id)
			.filter(id -> id.startsWith("area-")).collect(Collectors.toList());
		h.spoken.clear();
		return ids;
	}

	@Test
	public void eachRegionOfEachPlaceIsAnsweredByThatPlace() throws IOException
	{
		for (Map.Entry<String, int[]> place : PLACES.entrySet())
		{
			for (int region : place.getValue())
			{
				assertEquals(place.getKey() + " " + region, List.of(place.getKey()),
					stand(shipped(), region, region));
			}
		}
	}

	@Test
	public void theInstancedPlacesAreHeardFromInsideTheInstance() throws IOException
	{
		// Inside an instance the tile is far from the real map; only the loaded
		// regions say where you are.
		for (String place : INSTANCED)
		{
			Harness h = shipped();
			h.game.instanced(true);
			assertEquals(place, List.of(place), stand(h, NOWHERE_NAMED, PLACES.get(place)[0]));
		}
	}

	@Test
	public void aPlaceNextDoorIsNotHeardJustForBeingLoaded() throws IOException
	{
		// The Colosseum's surface region borders Civitas: from the east of the
		// city you hear Civitas, not the Colosseum.
		assertEquals(List.of("area-civitas-illa-fortis"), stand(shipped(), 6960, 6960, 7216));
	}

	@Test
	public void aMahoganyHomesContractorBringsUpTheJob() throws IOException
	{
		for (String name : new String[]{"Amy", "Marlo", "Ellie", "Angelo"})
		{
			Harness h = shipped();
			h.dispatch(TriggerEvent.npc(TriggerEvent.Type.NPC_SPAWN, 9000, name));
			assertTrue(name, stand(h, NOWHERE_NAMED, NOWHERE_NAMED).contains("area-mahogany-homes"));
		}
	}

	@Test
	public void noPlaceHeardFromTheLoadedMapBordersAnotherPlace() throws IOException
	{
		// Outside an instance the loaded map takes in the regions next door, so a
		// place that listens to it must have no other place beside it (D37).
		List<SpeechRule> places = shipped().loader.getRules().stream()
			.filter(r -> "area".equals(r.group) && r.when != null).collect(Collectors.toList());
		for (SpeechRule loaded : places)
		{
			if (!Boolean.TRUE.equals(loaded.when.anyLoadedRegion))
			{
				continue;
			}
			for (int region : regions(loaded.when))
			{
				for (SpeechRule other : places)
				{
					for (int near : other == loaded ? List.<Integer>of() : regions(other.when))
					{
						assertTrue(loaded.id + " " + region + " is beside " + other.id + " " + near,
							Math.abs((near >> 8) - (region >> 8)) > 1 || Math.abs((near & 0xFF) - (region & 0xFF)) > 1);
					}
				}
			}
		}
	}

	private static List<Integer> regions(Condition c)
	{
		List<Integer> all = new ArrayList<>();
		if (c.regions != null && ("inRegion".equals(c.type) || "regionEnter".equals(c.type)))
		{
			all.addAll(c.regions);
		}
		for (Condition part : c.conditions == null ? List.<Condition>of() : c.conditions)
		{
			all.addAll(regions(part));
		}
		return all;
	}
}
