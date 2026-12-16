package com.follower;

import java.util.*;
import java.util.Set;

/**
 * The sentences the player has muted, as the rule's template text written in
 * {@code say}, before any {item} or {npc} is filled in. Kept in one config
 * value, one template to a line: templates are free text and may hold commas,
 * and never hold a newline.
 */
class MutedLines
{

	/** The templates in a stored value, in order, blanks and repeats dropped. */
	static Set<String> decode(String stored)
	{
		Set<String> templates = new LinkedHashSet<>();
		if (stored != null)
		{
			for (String line : stored.split("\n"))
			{
				String trimmed = line.trim();
				if (!trimmed.isEmpty())
					templates.add(trimmed);
			}
		}
		return templates;
	}

	/** The value to store for these templates. */
	static String encode(Collection<String> templates)
	{
		return String.join("\n", templates);
	}
}
