package com.follower;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** "Don't say that" is on the follower's menu only while the line is up and for a few seconds after. */
public class MuteMenuOfferTest
{
	@Test
	public void offeredOnlyInTheWindowAfterARuleLine()
	{
		assertTrue(FollowerPlugin.muteOffered("a line", 1_000, 2_000));
		assertFalse("window over", FollowerPlugin.muteOffered("a line", 2_000, 2_000));
		assertFalse("no rule line said", FollowerPlugin.muteOffered(null, 1_000, 2_000));
	}
}
