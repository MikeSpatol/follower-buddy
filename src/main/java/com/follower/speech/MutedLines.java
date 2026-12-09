package com.follower.speech;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * The sentences the player has muted, as the rule's template text written in
 * {@code say}, before any {item} or {npc} is filled in. Kept in one config
 * value, one template to a line: templates are free text and may hold commas,
 * and never hold a newline.
 */
public final class MutedLines
{
	private MutedLines()
	{
	}

	/** The templates in a stored value, in order, blanks and repeats dropped. */
	public static Set<String> decode(String stored)
	{
		Set<String> templates = new LinkedHashSet<>();
		if (stored != null)
		{
			for (String line : stored.split("\n"))
			{
				String trimmed = line.trim();
				if (!trimmed.isEmpty())
				{
					templates.add(trimmed);
				}
			}
		}
		return templates;
	}

	/** The value to store for these templates. */
	public static String encode(Collection<String> templates)
	{
		return String.join("\n", templates);
	}
}
