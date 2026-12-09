package com.follower.speech;

import com.follower.follower.FollowerEntity;
import com.follower.ui.ChatheadRenderer; // public:cut chathead
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.Player;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.game.SpriteManager;
import net.runelite.client.input.MouseAdapter;
import net.runelite.client.input.MouseManager;
import net.runelite.client.ui.FontManager; // public:cut devfonts
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

/**
 * A conversation with the follower, drawn over the chatbox in the game's own
 * dialog style: chathead, speaker name, click-to-continue pages, and "Select an
 * Option" menus that branch.
 *
 * <p>Drawn rather than driven through the game's dialog interface because the
 * real dialog widgets only exist while the game itself has a conversation open,
 * and no script exists for a plugin to open one. The chathead is genuine even so
 * - {@link ChatheadRenderer} projects the follower's actual model - which is the
 * part a widget could never have shown, since a widget takes a model id and the
 * follower's model is composed in memory.
 */
@Singleton
@lombok.extern.slf4j.Slf4j
public class FollowerDialog extends Overlay
{
	/** One step of a conversation: some pages, then either options or a jump. */
	public static final class Node
	{
		private final String[] pages;
		private final boolean playerSpeaking;
		private String[] optionText = new String[0];
		private String[] optionNext = new String[0];
		private String next;

		/** Resolved fresh on every ENTRY to the node - a re-rolled joke, say. */
		private java.util.function.Supplier<String[]> dynamicPages;

		/** Latched when the node is reached, run when the conversation ENDS. */
		private Runnable onFinish;

		// public:cut posing
		/**
		 * The face it speaks with: the chathead animations for a box of one,
		 * two, three and four lines. Null for the dialog's own talk loop.
		 */
		private int[] expression;

		// public:end posing
		private Node(boolean playerSpeaking, String[] pages)
		{
			this.playerSpeaking = playerSpeaking;
			this.pages = pages;
		}

		/** The follower speaks these pages. */
		public static Node says(String... pages)
		{
			return new Node(false, pages);
		}

		/** Pages resolved fresh on each visit instead of the fixed ones. */
		public Node dynamic(java.util.function.Supplier<String[]> pages)
		{
			dynamicPages = pages;
			return this;
		}

		/** The player speaks these pages, with their own head and name. */
		public static Node you(String... pages)
		{
			return new Node(true, pages);
		}

		// public:cut posing
		/**
		 * Speaks with this face: the chathead animations for a box of one
		 * to four lines, as the game picks among them by the lines on show.
		 */
		public Node face(int[] animations)
		{
			this.expression = animations;
			return this;
		}

		// public:end posing
		/** Continue to another node once the pages are done. */
		public Node then(String nodeId)
		{
			this.next = nodeId;
			return this;
		}

		/**
		 * Do something once the conversation is over, if this node was reached.
		 *
		 * <p>How a conversation reaches back out: reaching the node under "Go on
		 * then" is what tells the rules the player said yes.
		 *
		 * <p>Latched on arrival but run at the END, which is the whole point.
		 * The follower's reply to its own question goes overhead, and firing it
		 * the instant the branch is picked puts it above a dialog box the
		 * player is still reading - so the one line they were waiting for is
		 * the one they miss. Latched rather than run at the end unconditionally
		 * so that closing the box early still counts: the player answered, and
		 * whether they read the rest of it is their business.
		 */
		public Node onFinish(Runnable action)
		{
			this.onFinish = action;
			return this;
		}

		/**
		 * Runs the finish action now, if there is one. For the lint that
		 * cross-checks every answer a conversation can produce against the
		 * rules listening for one - the talk script's answers only exist
		 * inside these runnables, so the only honest way to enumerate them is
		 * to run them against a recording consumer.
		 */
		// public:cut testhooks
		public void runFinish()
		{
			if (onFinish != null)
			{
				onFinish.run();
			}
		}
		// public:end testhooks

		// public:cut testhooks
		/** The pages this node speaks, and the labels of any choices it offers. */
		public java.util.List<String> getLines()
		{
			java.util.List<String> lines = new java.util.ArrayList<>(
				java.util.Arrays.asList(pages));
			lines.addAll(java.util.Arrays.asList(optionText));
			return lines;
		}
		// public:end testhooks

		// public:cut testhooks
		/** Every node id this one can lead to, by continuing or by choice. */
		public java.util.List<String> getTargets()
		{
			java.util.List<String> found = new java.util.ArrayList<>(
				java.util.Arrays.asList(optionNext));
			if (next != null)
			{
				found.add(next);
			}
			return found;
		}
		// public:end testhooks

		// public:cut testhooks
		/** The choice labels, in the order they are offered. */
		public java.util.List<String> getOptionLabels()
		{
			return java.util.Arrays.asList(optionText);
		}
		// public:end testhooks

		// public:cut testhooks
		/** Where each choice leads, parallel to {@link #getOptionLabels()}. */
		public java.util.List<String> getOptionTargets()
		{
			return java.util.Arrays.asList(optionNext);
		}
		// public:end testhooks

		// public:cut testhooks
		/** The pages only, without the choice labels. */
		public java.util.List<String> getPages()
		{
			return java.util.Arrays.asList(dynamicPages != null ? dynamicPages.get() : pages);
		}
		// public:end testhooks

		/** Whether the PLAYER speaks this node, with their own head and name. */
		public boolean isPlayerSpeaking()
		{
			return playerSpeaking;
		}

		/** Offer choices once the pages are done; pairs of label and target id. */
		public Node choices(String... labelThenTarget)
		{
			int count = labelThenTarget.length / 2;
			optionText = new String[count];
			optionNext = new String[count];
			for (int i = 0; i < count; i++)
			{
				optionText[i] = labelThenTarget[i * 2];
				optionNext[i] = labelThenTarget[i * 2 + 1];
			}
			return this;
		}
	}

	/**
	 * Turns a loaded {@link DialogTree} into a runnable conversation.
	 *
	 * <p>The everyday talk script (talk.json, bundled) is built through here
	 * too. These are the ones the follower OPENS, and they are content:
	 * whoever writes them should not need a compiler, and the one thing they
	 * must be able to do from the file is say which branch counts as the
	 * answer.
	 *
	 * @param onAnswer handed "yes" or "no" the moment a branch carrying one is
	 * reached
	 */
	public static Map<String, Node> build(DialogTree tree,
		java.util.function.Consumer<String> onAnswer)
	{
		return build(tree, onAnswer, java.util.function.UnaryOperator.identity());
	}

	/**
	 * As {@link #build(DialogTree, java.util.function.Consumer)}, with every
	 * page and option passed through {@code fill}, so a tree can say the
	 * {candidate} its question is about.
	 */
	public static Map<String, Node> build(DialogTree tree,
		java.util.function.Consumer<String> onAnswer, java.util.function.UnaryOperator<String> fill)
	{
		Map<String, Node> script = new LinkedHashMap<>();
		if (tree == null || tree.nodes == null)
		{
			return script;
		}

		for (DialogTree.DialogNode source : tree.nodes)
		{
			if (source == null || source.id == null)
			{
				continue;
			}

			String[] pages = source.pages().stream().map(fill).toArray(String[]::new);
			Node node = source.isPlayerSpeaking() ? Node.you(pages) : Node.says(pages);

			if (source.choices != null && !source.choices.isEmpty())
			{
				String[] pairs = new String[source.choices.size() * 2];
				for (int i = 0; i < source.choices.size(); i++)
				{
					DialogTree.DialogChoice choice = source.choices.get(i);
					pairs[i * 2] = fill.apply(choice.label);
					pairs[i * 2 + 1] = choice.next;
				}
				node.choices(pairs);
			}
			else if (source.next != null)
			{
				node.then(source.next);
			}

			if (source.answer != null && onAnswer != null)
			{
				String answer = source.answer;
				node.onFinish(() -> onAnswer.accept(answer));
			}

			script.put(source.id, node);
		}
		return script;
	}

	/**
	 * Height of the chat filter buttons along the bottom of the chatbox. The real
	 * dialog stops above them - they stay clickable while an NPC is talking - so
	 * this is subtracted from the drawing area rather than covering them.
	 */
	private static final int BUTTON_STRIP = 23;

	private static final Color PARCHMENT = new Color(0xC8, 0xB8, 0x8F);
	private static final Color TEXT = Color.BLACK; // public:cut chathead,dev

	/**
	 * The speaker's name is the client's DARKRED (0x800000). The continue prompt
	 * is full blue - the client source says DARKBLUE, but that is the 2004-era
	 * value; the modern client renders it brighter, and side-by-side screenshots
	 * agreed, so the screenshots win.
	 */
	private static final Color NAME = new Color(0x80, 0x00, 0x00);
	// public:cut chathead,dev
	private static final Color CONTINUE = new Color(0x00, 0x00, 0xFF);
	private static final Color HOVER = Color.WHITE;
	// public:end chathead,dev

	/**
	 * The dialog's text cells, sniffed off the LIVE widgets (2026-08-04): both
	 * speech dialogs share rows name=23, body=39..106, continue=103 in a
	 * 380-wide centred column - at x=115 on the NPC side, x=24 on the player
	 * side (whose head swaps to the right at (433,59)). Everything renders in
	 * the game's font id 497. Coordinates relative to the chatbox widget.
	 */
	private static final int DIALOG_FONT_ID = 497;

	/**
	 * The chatbox background sprite, 1017 (the old api SpriteID.CHATBOX,
	 * deprecated without a matching gameval name).
	 */
	private static final int CHATBOX_SPRITE = 1017;
	private static final int TEXT_WIDTH = 380;
	private static final int NPC_TEXT_X = 115;
	private static final int PLAYER_TEXT_X = 24;
	private static final int NAME_TOP = 23;
	private static final int BODY_TOP = 39;
	private static final int BODY_HEIGHT = 67;
	private static final int CONTINUE_TOP = 103;
	private static final int ROW_HEIGHT = 17;

	/**
	 * The option menu's cells, same source: header "Select an option" (dark
	 * red, lowercase o - the widget's own text) at (20,22,479,20), flanked by
	 * the sword ornaments - sprite 302 on the left at (92,24), its mirror 301
	 * on the right at (370,24). Option spacing varies with the COUNT, measured
	 * across three-, four- and five-option menus: step = 36 - 4n (24/20/16),
	 * cells capped at 20 tall, first tops 46/39/40.
	 */
	private static final int OPTION_X = 20;
	private static final int OPTION_WIDTH = 479;
	private static final int OPTION_HEADER_TOP = 22;
	private static final int SWORD_LEFT_SPRITE = 302;
	private static final int SWORD_RIGHT_SPRITE = 301;
	private static final int SWORD_LEFT_X = 92;
	private static final int SWORD_RIGHT_X = 370;
	private static final int SWORD_Y = 24;

	/**
	 * Option menu vertical layout, MEASURED for every count the real menu
	 * shows (2/3/4/5 options): steps 32/24/20/16, cell heights 24/20/20/16,
	 * first tops 52/46/39/40. The block always centres on row 80 (the 39 is
	 * the game's own rounding); the fallback uses that centring.
	 */
	private static int optionStep(int options)
	{
		switch (options)
		{
			case 2:
				return 32;
			case 3:
				return 24;
			case 4:
				return 20;
			default:
				return 16;
		}
	}

	private static int optionCellHeight(int options)
	{
		return options <= 2 ? 24 : options >= 5 ? 16 : 20;
	}

	private static int optionFirstTop(int options)
	{
		switch (options)
		{
			case 2:
				return 52;
			case 3:
				return 46;
			case 4:
				return 39;
			case 5:
				return 40;
			default:
				int step = optionStep(options);
				int cell = optionCellHeight(options);
				return 80 - ((options - 1) * step + cell) / 2;
		}
	}

	/**
	 * Body line spacing, MEASURED per line count from the live widget's
	 * lineHeight: one line 16, two lines 28, three lines 20. Not derived -
	 * the game genuinely spaces a two-line message wider than a three-line one.
	 */
	private static int measuredLineHeight(int lines)
	{
		switch (lines)
		{
			case 2:
				return 28;
			case 3:
				return 20;
			default:
				return 16;
		}
	}

	// public:cut devfonts
	/**
	 * The game's actual dialog font: RuneStar's pixel-perfect recreation of the
	 * cache's Plain 12, rebuilt glyph for glyph from the font data. RuneLite's
	 * bundled runescape.ttf is its own looser recreation, which is why the text
	 * never quite matched a real dialog. Sized 16pt: the TTF is authored so 16pt
	 * reproduces the native pixel size.
	 *
	 * <p>Only reached when the font dump fails to load, which for a bundled
	 * resource means a broken jar. The Bold 12 companion was loaded here too and
	 * never drawn with - the overhead line's own fallback uses RuneLite's bold
	 * font - so it and its resource are gone.
	 */
	private static final java.awt.Font PLAIN_12 = loadFont("RuneScape-Plain-12.ttf");

	private static java.awt.Font loadFont(String resource)
	{
		try (java.io.InputStream in =
			FollowerDialog.class.getResourceAsStream("/com/follower/" + resource))
		{
			if (in != null)
			{
				java.awt.Font font = java.awt.Font
					.createFont(java.awt.Font.TRUETYPE_FONT, in).deriveFont(16f);
				log.info("Loaded dialog font {} -> {}", resource, font.getFontName()); // public:cut logs
				return font;
			}
			log.warn("Dialog font {} missing from the jar; falling back to RuneLite's", resource);
		}
		catch (java.io.IOException | java.awt.FontFormatException e)
		{
			log.warn("Dialog font {} failed to load; falling back to RuneLite's", resource, e);
		}
		return FontManager.getRunescapeFont();
	}

	// public:end devfonts
	private final Client client;
	private final FollowerEntity follower;
	private final MouseManager mouseManager;
	private final SpriteManager spriteManager;
	private final net.runelite.client.callback.ClientThread clientThread;
	// public:cut chathead
	private final com.follower.appearance.AppearanceComposer composer;
	// public:end chathead
	private final net.runelite.client.input.KeyManager keyManager;
	private final com.follower.ui.GameFontRepository gameFonts;

	// public:cut chathead
	// public:cut dev
	/**
	 * Head-tuning mode: while on and a dialog is open, the arrow keys nudge the
	 * head live - left/right for yaw, up/down for tilt, shift for fine steps. A
	 * keyboard was needed because the chatbox input is underneath the dialog, so
	 * commands cannot be typed while the thing being tuned is visible.
	 */
	@lombok.Setter
	@lombok.Getter
	private boolean tuning;

	private final net.runelite.client.input.KeyListener keyAdapter =
		new net.runelite.client.input.KeyListener()
	{
		@Override
		public void keyTyped(java.awt.event.KeyEvent e)
		{
		}

		@Override
		public void keyReleased(java.awt.event.KeyEvent e)
		{
		}

		@Override
		public void keyPressed(java.awt.event.KeyEvent e)
		{
			if (!open || !tuning)
			{
				return;
			}

			int step = e.isShiftDown() ? 4 : 16;
			switch (e.getKeyCode())
			{
				case java.awt.event.KeyEvent.VK_LEFT:
					npcTurn = (npcTurn - step) & 0x7ff;
					break;
				case java.awt.event.KeyEvent.VK_RIGHT:
					npcTurn = (npcTurn + step) & 0x7ff;
					break;
				case java.awt.event.KeyEvent.VK_UP:
					headPitch = (headPitch - step) & 0x7ff;
					break;
				case java.awt.event.KeyEvent.VK_DOWN:
					headPitch = (headPitch + step) & 0x7ff;
					break;
				default:
					return;
			}
			e.consume();
		}
	};

	// public:end dev
	/**
	 * Where the dialog interface sits inside the chatbox widget - the model clips
	 * at the INTERFACE edge (the inner parchment), not the chatbox's outer frame.
	 * Measured (7, 6) off a live dialog; the sniffer keeps it calibrated.
	 */
	@lombok.Setter
	private int dialogInsetX = 7;

	@lombok.Setter
	private int dialogInsetY = 6;

	/**
	 * Extra pixels the crown is cut below the interface edge. The client clips to
	 * the interface rect exactly (drawInterface sets the clip to the component's
	 * own bounds), so in principle this is zero - but our head projects slightly
	 * larger than the real one, so it reaches higher above the same anchor and
	 * needs the difference taken off. 14 confirmed by eye against a real dialog;
	 * still tunable via {@code ::follower head cliptop <n>}.
	 */
	// public:cut dev
	@lombok.Setter
	@lombok.Getter
	// public:end dev
	private int clipTopExtra = 14;

	/** Supplies the follower's outfit so its real chathead can be composed. */
	@lombok.Setter
	private java.util.function.Supplier<com.follower.appearance.Outfit> followerOutfit;

	/**
	 * The speaker's look, and the head models it went without because the
	 * client was still fetching them: a model the client has never drawn
	 * comes from the game's servers, and the first ask gets nothing. Public
	 * QA, 27 Oct, on a fresh install: the head was missing for a whole node
	 * and only sometimes there on the next Talk-to.
	 */
	private com.follower.appearance.Outfit headOutfit;
	private final java.util.List<Integer> headDownloading = new java.util.ArrayList<>();

	/**
	 * Until when a head still missing a part is held back rather than drawn
	 * without it, as the game draws no chathead until all of it is there; 0
	 * once it is drawn. A part that never lands is gone without after that.
	 */
	private long headHeldUntil;

	private static final long HEAD_WAIT_MS = 3000;

	// public:end chathead
	private String followerName = "Follower";
	private Map<String, Node> script = new LinkedHashMap<>();
	private Node node;
	private int page;
	private boolean open;

	// public:cut posing
	/**
	 * Whether the box on show is a line of a conversation written in the
	 * film window: the follower keeps the facing the film gave it, and how
	 * the box closed is kept for the playback to read.
	 */
	private boolean scripted;

	/** Whether the last box closed by being continued past its last page. */
	private boolean continued;

	// public:end posing
	/**
	 * The tick gate: dialog input resolves ON the game tick, never instantly.
	 * A real dialog's click travels to the server and takes effect when the
	 * next tick processes it - opening, advancing, choosing and dismissing all
	 * carry that beat, and the continue line shows the client's own
	 * "Please wait..." (in its base colour, not hover white) while one is in
	 * flight. Extra clicks while waiting are ignored, as the real client does.
	 */
	private Runnable pendingAction;
	private boolean awaitingContinue;

	/** The clicked option's index while its tick is in flight; it reads "Please wait..." */
	private int pendingOptionIndex = -1;

	/** Runs the queued input, if any. Called once per game tick by the plugin. */
	public void tick()
	{
		if (pendingAction == null)
		{
			return;
		}
		Runnable action = pendingAction;
		clearInput();
		action.run();
	}

	/** Drops any input still in flight. */
	private void clearInput()
	{
		pendingAction = null;
		awaitingContinue = false;
		pendingOptionIndex = -1;
	}

	/** Opens the conversation on the NEXT game tick, like a real Talk-to. */
	public void startNextTick(String speakerName, Map<String, Node> conversation, String startId)
	{
		pendingAction = () -> start(speakerName, conversation, startId);
	}

	private Rectangle bounds = new Rectangle();
	private Rectangle[] optionBounds = new Rectangle[0];
	private Rectangle continueBounds = new Rectangle();

	private BufferedImage head; // public:cut chathead
	private boolean headIsPlayer;

	// public:cut chathead
	/**
	 * Head angles, copied live from a real NPC dialog's widget whenever one opens
	 * - the game publishes its exact rotationY (facing) and rotationX (tilt)
	 * there, which beats guessing. Defaults are the pre-sniff guess; the sniffed
	 * values overwrite them for the session and are reported so they can be baked.
	 */
	// public:cut dev
	@lombok.Setter
	@lombok.Getter
	private int headYaw = ChatheadRenderer.GAME_YAW;

	// public:end dev
	/** Camera pitch, not a model tilt - see ChatheadRenderer. */
	@lombok.Setter // public:cut dev
	@lombok.Getter
	private int headPitch = ChatheadRenderer.GAME_PITCH;

	@lombok.Setter // public:cut dev
	@lombok.Getter
	private int headZoom = ChatheadRenderer.GAME_ZOOM;

	/**
	 * The chathead's real angle: rotationZ. The game mirrors it between the two
	 * dialog sides - the NPC side (which our layout copies) uses 1882, the player
	 * side 166 - so the follower and the player face each other, as they do in a
	 * real conversation.
	 */
	@lombok.Setter // public:cut dev
	@lombok.Getter
	private int npcTurn = ChatheadRenderer.GAME_TURN_NPC;

	/**
	 * The real chathead's rectangle within the dialog, copied off a live NPC
	 * dialog widget. Null until one has been seen, in which case the fallback
	 * below is used.
	 */
	@lombok.Setter
	private java.awt.Rectangle headRect;

	/**
	 * The PLAYER side's head cell, measured off a live player dialog: the head
	 * sits on the RIGHT at (433,59) 32x32 - centre (449,75) - mirroring the
	 * NPC side. Kept calibrated by the sniffer whenever a real one opens.
	 */
	@lombok.Setter
	private java.awt.Rectangle playerHeadRect = new java.awt.Rectangle(433, 59, 32, 32);

	/**
	 * The client anchors a widget model at the widget's CENTRE (the origin point)
	 * and lets the geometry overflow, clipped by the chat surface - the declared
	 * widget is 32x32 while the head drawn around it is far larger, and tall hair
	 * cuts exactly at the dialog's top edge. So the canvas spans from the
	 * dialog's top down past the chin, the model is anchored at the measured
	 * origin, and the blit clips at the dialog bounds like the real surface.
	 */
	private int originX()
	{
		return headRect == null ? 62 : headRect.x + headRect.width / 2;
	}

	private int originY()
	{
		return headRect == null ? 69 : headRect.y + headRect.height / 2;
	}

	/** Wide enough for any hairstyle; the sides clip at the dialog if needed. */
	private int headWidth()
	{
		return 150;
	}

	/** From the dialog's top edge down past the chin. */
	private int headHeight()
	{
		return originY() + 46;
	}

	private int headTurn()
	{
		return headIsPlayer ? ChatheadRenderer.GAME_TURN_PLAYER : npcTurn;
	}

	// public:cut dev
	@lombok.Setter
	@lombok.Getter
	// public:end dev
	private double headFraction = 0.26;

	// public:end chathead
	private final MouseAdapter clickAdapter = new MouseAdapter()
	{
		@Override
		public MouseEvent mousePressed(MouseEvent event)
		{
			// Left button only: a right-click opens a menu without committing to
			// anything, so it must not dismiss the conversation - the same way a
			// real dialog survives right-clicking around it.
			if (!open || !javax.swing.SwingUtilities.isLeftMouseButton(event))
			{
				return event;
			}

			// Clicking away from the box dismisses it, as any click that starts
			// another action does in game - ON the tick that action processes.
			// The click is NOT consumed: it still walks you there or opens what
			// you aimed at.
			if (!bounds.contains(event.getPoint()))
			{
				pendingAction = FollowerDialog.this::close;
				return event;
			}

			// public:cut chathead
			// public:cut dev
			if (sweepMode)
			{
				close();
				event.consume();
				return event;
			}
			// public:end dev

			// public:end chathead
			// One input in flight at a time - the real client ignores clicks
			// while its "Please wait..." is up.
			if (pendingAction != null)
			{
				event.consume();
				return event;
			}

			// Only clicks inside the box are ours; everything else must pass
			// through to the game untouched.
			if (optionsVisible())
			{
				for (int i = 0; i < optionBounds.length; i++)
				{
					if (optionBounds[i] != null && optionBounds[i].contains(event.getPoint()))
					{
						queueOption(i);
						break;
					}
				}
			}
			else
			{
				queueContinue();
			}

			event.consume();
			return event;
		}
	};

	/**
	 * Space continues and the number keys pick an option, as in the game's own
	 * dialogues (issue #3). Not while something is typed in the chatbox under
	 * the box: a message being written keeps its spaces and digits. A key that
	 * arrives while an input is in flight is swallowed, as a click is.
	 */
	private final net.runelite.client.input.KeyListener dialogKeys = new net.runelite.client.input.KeyListener()
	{
		/** Whether the key just pressed was ours, so the character it types is too. */
		private boolean swallowTyped;

		@Override
		public void keyTyped(java.awt.event.KeyEvent e)
		{
			if (swallowTyped)
			{
				swallowTyped = false;
				e.consume();
			}
		}

		@Override
		public void keyReleased(java.awt.event.KeyEvent e)
		{
		}

		@Override
		public void keyPressed(java.awt.event.KeyEvent e)
		{
			swallowTyped = false;
			if (!open || sweepMode || node == null || !chatInputEmpty()) // public:cut chathead,dev
			// public:else if (!open || node == null || !chatInputEmpty())
			{
				return;
			}
			if (optionsVisible())
			{
				int option = optionKey(e.getKeyCode());
				if (option < 0 || option >= node.optionText.length)
				{
					return;
				}
				if (pendingAction == null)
				{
					queueOption(option);
				}
			}
			else if (e.getKeyCode() == java.awt.event.KeyEvent.VK_SPACE)
			{
				if (pendingAction == null)
				{
					queueContinue();
				}
			}
			else
			{
				return;
			}
			swallowTyped = true;
			e.consume();
		}
	};

	/** The option a number key picks, 0 for the first, or -1 for any other key. */
	private static int optionKey(int keyCode)
	{
		if (keyCode >= java.awt.event.KeyEvent.VK_1 && keyCode <= java.awt.event.KeyEvent.VK_9)
		{
			return keyCode - java.awt.event.KeyEvent.VK_1;
		}
		if (keyCode >= java.awt.event.KeyEvent.VK_NUMPAD1 && keyCode <= java.awt.event.KeyEvent.VK_NUMPAD9)
		{
			return keyCode - java.awt.event.KeyEvent.VK_NUMPAD1;
		}
		return -1;
	}

	private boolean chatInputEmpty()
	{
		String typed = client.getVarcStrValue(net.runelite.api.gameval.VarClientID.CHATINPUT);
		return typed == null || typed.isEmpty();
	}

	/** Continues on the next tick, as a click on "Click here to continue" does. */
	private void queueContinue()
	{
		awaitingContinue = true;
		pendingAction = this::advance;
	}

	/** Takes option {@code i} on the next tick, as a click on its row does. */
	private void queueOption(int i)
	{
		String target = node.optionNext[i];
		pendingOptionIndex = i;
		pendingAction = () -> goTo(target);
	}

	@Inject
	public FollowerDialog(Client client, FollowerEntity follower,
		MouseManager mouseManager, SpriteManager spriteManager,
		net.runelite.client.callback.ClientThread clientThread,
		com.follower.appearance.AppearanceComposer composer,
		net.runelite.client.input.KeyManager keyManager,
		com.follower.ui.GameFontRepository gameFonts)
	{
		this.client = client;
		this.follower = follower;
		this.mouseManager = mouseManager;
		this.spriteManager = spriteManager;
		this.clientThread = clientThread;
		// public:cut chathead
		this.composer = composer;
		// public:end chathead
		this.keyManager = keyManager;
		this.gameFonts = gameFonts;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_WIDGETS);
	}

	public void register()
	{
		mouseManager.registerMouseListener(clickAdapter);
		keyManager.registerKeyListener(dialogKeys);
		keyManager.registerKeyListener(keyAdapter); // public:cut chathead,dev
	}

	public void unregister()
	{
		mouseManager.unregisterMouseListener(clickAdapter);
		keyManager.unregisterKeyListener(dialogKeys);
		keyManager.unregisterKeyListener(keyAdapter); // public:cut chathead,dev
	}

	public boolean isOpen()
	{
		return open;
	}

	/**
	 * Whatever the conversation reached that should happen once it is over.
	 * Held rather than run on arrival so the follower's spoken reply lands
	 * after the box is gone rather than over the top of it.
	 */
	private Runnable pendingFinish;

	private void latch(Node reached)
	{
		if (reached != null && reached.onFinish != null)
		{
			pendingFinish = reached.onFinish;
		}
	}

	/**
	 * Test seams. Reaching a node the real way needs a follower to face the
	 * player and a client to compose a chathead from, neither of which exists
	 * headlessly - and the behaviour worth pinning down here is only which
	 * moment the answer is delivered at. These touch the same fields and the
	 * same {@link #latch} and {@link #close} the real path does.
	 */
	// public:cut testhooks
	void openForTest(Map<String, Node> conversation)
	{
		script = conversation;
		open = true;
		pendingFinish = null;
	}
	// public:end testhooks

	// public:cut testhooks
	void reachForTest(String nodeId)
	{
		latch(script.get(nodeId));
	}
	// public:end testhooks

	// public:cut testhooks
	/** Shows a node's first page, as goTo does without the facing and the chathead. */
	void showForTest(String nodeId)
	{
		node = script.get(nodeId);
		pages = node.pages;
		page = 0;
	}
	// public:end testhooks

	// public:cut testhooks
	int pageForTest()
	{
		return page;
	}
	// public:end testhooks

	// public:cut testhooks
	/** The option whose tick is in flight, or -1. */
	int optionInFlightForTest()
	{
		return pendingAction == null ? -1 : pendingOptionIndex;
	}
	// public:end testhooks

	public void close()
	{
		open = false;
		scripted = false; // public:cut posing
		// public:cut chathead
		head = null;
		chatheadBase = null;
		talkAnimation = null;
		headOutfit = null;
		headDownloading.clear();
		// public:cut dev
		sweepMode = false;
		sweep = null;
		// public:end dev
		// public:end chathead
		// An interrupt-close cancels any input still in flight, or a stale
		// queued action would fire a tick after the box is gone.
		clearInput();

		// Cleared before it runs: whatever it does, it must not be able to
		// arrive here a second time.
		Runnable finish = pendingFinish;
		pendingFinish = null;
		if (finish != null)
		{
			finish.run();
		}
	}

	/** Starts a conversation at {@code startId}. */
	public void start(String speakerName, Map<String, Node> conversation, String startId)
	{
		// public:cut posing
		begin(speakerName, conversation, startId, false);
	}

	/**
	 * Shows one line of a conversation written in the film window, at once
	 * and over anything queued: a Talk-to clicked a moment before is dropped
	 * rather than opened over it a tick later.
	 */
	public void showScripted(String speakerName, Node line)
	{
		clearInput();
		Map<String, Node> single = new LinkedHashMap<>();
		single.put("line", line);
		begin(speakerName, single, "line", true);
	}

	/** The page of the box on show, or -1 when none is. */
	public int pageShown()
	{
		return open && !sweepMode && node != null ? page : -1; // public:cut chathead,dev
		// public:else return open && node != null ? page : -1;
	}

	/** The text of the page on show, or "" when none is. */
	public String pageText()
	{
		return pageShown() >= 0 && page < pages.length ? pages[page] : "";
	}

	/** Whether the last box closed by being continued past its last page, rather than closed. */
	public boolean wasContinued()
	{
		return continued;
	}

	/** Continues a page now, as a click does a tick later. */
	public void continueNow()
	{
		if (pageShown() >= 0 && !optionsVisible())
		{
			pendingAction = null;
			awaitingContinue = false;
			advance();
		}
	}

	private void begin(String speakerName, Map<String, Node> conversation, String startId, boolean scripted)
	{
		// public:end posing
		followerName = speakerName;
		script = conversation;
		open = true;
		// public:cut posing
		this.scripted = scripted;
		continued = false;
		// public:end posing
		// A fresh conversation inherits nothing from the last one; a leftover
		// would fire on the wrong ending entirely.
		pendingFinish = null;
		goTo(startId);
	}

	/** The current node's pages, resolved per ENTRY so dynamic nodes re-roll. */
	private String[] pages = new String[0];

	private void goTo(String nodeId)
	{
		node = nodeId == null ? null : script.get(nodeId);
		if (node == null)
		{
			close();
			return;
		}

		latch(node);

		pages = node.dynamicPages != null ? node.dynamicPages.get() : node.pages;
		page = 0;
		// public:cut posing
		// A written line keeps the facing the film gave it: the shot is set up.
		if (!scripted)
		{
		// public:end posing
			follower.facePlayer(); // public:cut posing
		// public:else follower.facePlayer();
		} // public:cut posing
		refreshHead(); // public:cut chathead
		// public:else headIsPlayer = node.playerSpeaking;
	}

	private void advance()
	{
		page++;
		if (page < pages.length || optionsVisible())
		{
			return;
		}
		if (node.next != null)
		{
			goTo(node.next);
		}
		else
		{
			continued = true; // public:cut posing
			close();
		}
	}

	private boolean optionsVisible()
	{
		return node != null && page >= pages.length && node.optionText.length > 0;
	}
	// public:cut chathead

	/** The composed dialogue-head model of the current speaker; null = fallback. */
	private net.runelite.api.Model chatheadBase;

	// public:cut dev
	/**
	 * Angle-picker mode: the head drawn at every 45 degrees at once, labelled, so
	 * the right facing can be chosen by eye instead of guessed one value per
	 * rebuild. The game's own dialogs use yaw 0, but that is the client widget
	 * renderer's zero, which need not be this renderer's.
	 */
	private BufferedImage[] sweep;
	private boolean sweepMode;

	private static final int SWEEP_COUNT = 8;
	private static final int SWEEP_SIZE = 58;

	/** Yaw of each sweep cell, so the labels and the picked value always agree. */
	private int[] sweepYaws = new int[0];

	/**
	 * Builds the angle picker centred on {@code centre}, {@code step} apart, so it
	 * can go from a coarse eight-way sweep down to a fine one around a candidate.
	 * Client thread only - it composes a model.
	 */
	public void showSweep(com.follower.appearance.Outfit outfit, int centre, int step,
		boolean pitchAxis)
	{
		chatheadBase = outfit == null ? null : composer.composeChathead(outfit, null);
		net.runelite.api.Model crop = follower.getBaseModel();

		sweep = new BufferedImage[SWEEP_COUNT];
		sweepYaws = new int[SWEEP_COUNT];
		sweepIsPitch = pitchAxis;

		for (int i = 0; i < SWEEP_COUNT; i++)
		{
			int value = (centre + (i - SWEEP_COUNT / 2) * step) & 0x7ff;
			sweepYaws[i] = value;

			int yaw = pitchAxis ? headYaw : value;
			int pitch = pitchAxis ? value : headPitch;

			sweep[i] = chatheadBase != null
				? ChatheadRenderer.render(chatheadBase, null, SWEEP_SIZE, SWEEP_SIZE,
					yaw, pitch, headZoom, 1.0)
				: ChatheadRenderer.render(crop, null, SWEEP_SIZE, SWEEP_SIZE,
					yaw, pitch, headZoom, headFraction);
		}

		sweepMode = true;
		open = true;
	}

	private boolean sweepIsPitch;

	private void drawSweep(Graphics2D graphics)
	{
		graphics.setFont(PLAIN_12);
		int columns = 4;
		int cellW = bounds.width / columns;
		int rowH = (bounds.height - 18) / 2;

		for (int i = 0; i < SWEEP_COUNT; i++)
		{
			int cx = bounds.x + (i % columns) * cellW;
			int cy = bounds.y + (i / columns) * rowH + 6;

			if (sweep[i] != null)
			{
				graphics.drawImage(sweep[i], cx + (cellW - SWEEP_SIZE) / 2, cy, null);
			}
			drawCentred(graphics, String.valueOf(sweepYaws[i]),
				cx, cellW, cy + SWEEP_SIZE + 11, TEXT);
		}

		drawCentred(graphics, sweepIsPitch
				? "Best tilt? ::follower head pitch <number>"
				: "Best facing? ::follower head yaw <number>",
			bounds.x, bounds.width, bounds.y + bounds.height - 4, CONTINUE);
	}

	// public:end dev
	/** The talking animation state, advanced on the wall clock while drawing. */
	private net.runelite.api.Animation talkAnimation;
	/** The id {@link #talkAnimation} was loaded for. */
	private int talkLoadedId = -1;
	/** The page an expression was started on: each page starts its face again, as each box does in game. */
	private int talkPage = -1;
	private int talkFrame;
	private long talkCarryMs;
	private long lastTalkMs;

	/**
	 * The last head drawn, and what it was drawn from. A talk frame is held
	 * for several frames of the overlay, and posing and rasterising the head
	 * again for each was a new 150 px image every frame the box was open.
	 */
	private BufferedImage lastFace;
	private net.runelite.api.Model lastFaceBase;
	private net.runelite.api.Animation lastFaceAnimation;
	private int[] lastFacePose;

	/**
	 * A chathead talking sequence forced by {@code ::follower head talk}, for
	 * testing. 0, the default, plays the neutral face for the lines on show.
	 */
	@lombok.Setter // public:cut dev
	@lombok.Getter
	private int talkAnimationId;
	// public:cut posing

	// public:end posing
	// public:else
	// public:else /** The neutral talk, CHATNEU1-4, for a box of one to four lines. */
	// public:else static final int[] NEUTRAL_TALK = {588, 589, 590, 591};
	// public:else
	/**
	 * The clip a box plays: the line's own face, else a forced one, else the // public:cut posing
	 // public:else * The clip a box plays: a forced one, else the neutral face, at the
	 * neutral face, each at the game's length for the lines on show. // public:cut posing
	 // public:else * game's length for the lines on show.
	 */
	static int talkClip(int[] face, int forced, int lines) // public:cut posing
	// public:else static int talkClip(int forced, int lines)
	{
		int[] clips = face != null ? face // public:cut posing
		// public:else int[] clips = forced > 0 ? new int[]{forced} : NEUTRAL_TALK;
			: forced > 0 ? new int[]{forced} : Conversation.Expression.NEUTRAL.animations(); // public:cut posing
		return clips[Math.max(1, Math.min(clips.length, lines)) - 1];
	}

	/**
	 * The frame after this one, wrapping as the game wraps a clip: back by
	 * its frame step, so a box left open loops the talk's tail and does not
	 * start the mouth again from the top. A clip with no step goes back to 0.
	 */
	static int nextTalkFrame(int frame, int frames, int frameStep)
	{
		int next = frame + 1;
		if (next >= frames)
		{
			next -= frameStep;
			if (next < 0 || next >= frames)
			{
				next = 0;
			}
		}
		return next;
	}

	/**
	 * Takes a live NPC dialog's head turn, pitch and zoom, but only off the
	 * human head's neutral talk (CHATNEU1-4): any other clip may belong to
	 * another skeleton or a boss's or pet's framing, which would bend or
	 * resize the follower's head. The NPC's clip itself is never adopted.
	 */
	public void adoptNpcHead(int animationId, int turn, int pitch, int zoom)
	{
		for (int neutral : Conversation.Expression.NEUTRAL.animations()) // public:cut posing
		// public:else for (int neutral : NEUTRAL_TALK)
		{
			if (animationId == neutral)
			{
				npcTurn = turn & 0x7ff;
				headPitch = pitch & 0x7ff;
				headZoom = Math.max(1, zoom);
				return;
			}
		}
	}

	/**
	 * Rebuilds the head for whoever is speaking, on the client thread - model
	 * loading is client-thread-only, and clicks that change speaker arrive on the
	 * AWT thread.
	 *
	 * <p>Prefers the game's own dialogue-head models (helm head variant, hair and
	 * jaw chatheads, coloured through the same palette as the body); falls back to
	 * cropping the body model when the dump has no head data for the outfit.
	 */
	private void refreshHead()
	{
		boolean player = node.playerSpeaking;
		headIsPlayer = player;

		clientThread.invoke(() ->
		{
			chatheadBase = null;
			head = null;
			restartTalk();

			com.follower.appearance.Outfit outfit = null;
			net.runelite.api.Model cropModel = null;

			if (player)
			{
				Player local = client.getLocalPlayer();
				if (local != null && local.getPlayerComposition() != null)
				{
					outfit = com.follower.appearance.Outfit.from(local.getPlayerComposition());
					// The live actor model is shared and recycled, so on the fallback
					// path it is rendered to an image immediately and never held.
					cropModel = local.getModel();
				}
			}
			else
			{
				outfit = followerOutfit == null ? null : followerOutfit.get();
				cropModel = follower.getBaseModel();
			}

			headOutfit = outfit;
			headDownloading.clear();
			headHeldUntil = System.currentTimeMillis() + HEAD_WAIT_MS;
			if (outfit != null)
			{
				composeHead();
			}
			// Not while a part is on its way: the head comes when it lands.
			if (chatheadBase == null && headDownloading.isEmpty())
			{
				head = renderHead(cropModel, null, headFraction);
			}
		});
	}

	/**
	 * Composes the speaker's head, holding it back while a part is still
	 * downloading. The render asks again as the parts land, so the head is
	 * there the frame the last one does, on the node it was missing from.
	 */
	private void composeHead()
	{
		headDownloading.clear();
		net.runelite.api.Model built = composer.composeChathead(headOutfit, headDownloading);
		if (headDownloading.isEmpty() || System.currentTimeMillis() >= headHeldUntil)
		{
			headHeldUntil = 0;
			chatheadBase = built;
		}
	}

	/**
	 * Asks for both heads' models without drawing them, so a part the client
	 * has never drawn is on its way before the box needs it: the follower's
	 * and the player's look as they are now. Client thread only.
	 */
	public void fetchHeads()
	{
		if (followerOutfit != null)
		{
			composer.composeChathead(followerOutfit.get(), null);
		}
		Player local = client.getLocalPlayer();
		if (local != null && local.getPlayerComposition() != null)
		{
			composer.composeChathead(com.follower.appearance.Outfit.from(local.getPlayerComposition()), null);
		}
	}

	/** Starts the talking face again from its first frame. */
	private void restartTalk()
	{
		talkAnimation = null;
		talkFrame = 0;
		talkCarryMs = 0;
		lastTalkMs = System.currentTimeMillis();
	}

	/** The head at the box's size and angles, framed by {@code base} when it is given. */
	private BufferedImage renderHead(net.runelite.api.Model model, net.runelite.api.Model base, double fraction)
	{
		return ChatheadRenderer.render(model, base, headWidth(), headHeight(),
			headTurn(), headPitch, headZoom, fraction, headWidth() / 2, originY());
	}

	/**
	 * The current animated head image, posed at the talking animation's current
	 * frame. Called from the overlay render pass, which runs on the client thread,
	 * so posing here is legal. The posed model comes back on the client's shared
	 * scratch buffer and is rendered to pixels immediately, never held.
	 */
	private BufferedImage animatedHead(int lines)
	{
		// A part landed, or the wait for one is over: the head again, whole or
		// as near as it gets. Nothing is asked once every part is there.
		if (!headDownloading.isEmpty() && (composer.anyArrived(headDownloading)
			|| headHeldUntil != 0 && System.currentTimeMillis() >= headHeldUntil))
		{
			composeHead();
			restartTalk();
		}
		if (chatheadBase == null)
		{
			return head;
		}

		// public:cut posing
		// A face chosen for the line plays the game's own length for the
		// lines on show, from its first frame on each page.
		// public:end posing
		int wanted = talkClip(node.expression, talkAnimationId, lines); // public:cut posing
		// public:else int wanted = talkClip(talkAnimationId, lines);
		if (talkAnimation != null && (wanted != talkLoadedId || page != talkPage))
		{
			restartTalk();
		}
		if (talkAnimation == null)
		{
			talkLoadedId = wanted;
			talkPage = page;
			talkAnimation = client.loadAnimation(wanted);
			if (talkAnimation == null || talkAnimation.getFrameLengths() == null)
			{
				talkAnimation = null;
				return renderHead(chatheadBase, null, 1.0);
			}
		}

		// Advance on the wall clock: frame lengths are in 20ms client cycles.
		int[] lengths = talkAnimation.getFrameLengths();
		long now = System.currentTimeMillis();
		talkCarryMs += Math.min(now - lastTalkMs, 600);
		lastTalkMs = now;
		while (talkCarryMs >= lengths[talkFrame] * 20L)
		{
			talkCarryMs -= lengths[talkFrame] * 20L;
			talkFrame = nextTalkFrame(talkFrame, lengths.length, talkAnimation.getFrameStep());
		}

		int[] pose = {talkFrame, headTurn(), headPitch, headZoom, headWidth(), headHeight(), originY()};
		if (lastFace != null && lastFaceBase == chatheadBase && lastFaceAnimation == talkAnimation
			&& java.util.Arrays.equals(pose, lastFacePose))
		{
			return lastFace;
		}
		net.runelite.api.Model posed = client.applyTransformations(
			chatheadBase, talkAnimation, talkFrame, null, 0);
		lastFace = renderHead(posed == null ? chatheadBase : posed, chatheadBase, 1.0);
		lastFaceBase = chatheadBase;
		lastFaceAnimation = talkAnimation;
		lastFacePose = pose;
		return lastFace;
	}

	// public:end chathead
	private String speakerName()
	{
		if (!headIsPlayer)
		{
			return followerName;
		}
		Player local = client.getLocalPlayer();
		return local == null || local.getName() == null ? "You" : local.getName();
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!open || (node == null && !sweepMode)) // public:cut chathead,dev
		// public:else if (!open || node == null)
		{
			return null;
		}

		Widget chat = client.getWidget(InterfaceID.CHATBOX, 0);
		Rectangle area = chat != null && !chat.isHidden()
			? chat.getBounds()
			: new Rectangle(0, client.getCanvasHeight() - 165, 519, 165);
		if (area.width <= 0 || area.height <= BUTTON_STRIP)
		{
			return null;
		}

		// Stop short of the filter buttons, as the game's own dialog does - and
		// because bounds is also the click region, this leaves them clickable.
		bounds = new Rectangle(area.x, area.y, area.width, area.height - BUTTON_STRIP);

		// The game draws its text with a bitmap font and no antialiasing. Leaving
		// AA on softens and visibly thickens every glyph, which is what made this
		// box read as "bolder" than a real one even with the right typeface.
		graphics.setRenderingHint(java.awt.RenderingHints.KEY_TEXT_ANTIALIASING,
			java.awt.RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
		graphics.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
			java.awt.RenderingHints.VALUE_ANTIALIAS_OFF);

		drawBackground(graphics);

		// public:cut dev
		// public:cut chathead
		if (sweepMode)
		{
			drawSweep(graphics);
			return null;
		}
		// public:end chathead

		// public:end dev
		if (optionsVisible())
		{
			drawOptions(graphics);
		}
		else
		{
			drawSpeech(graphics);
		}

		// public:cut dev
		// public:cut chathead
		if (tuning)
		{
			graphics.setFont(PLAIN_12);
			graphics.setColor(HOVER);
			graphics.drawString("turn " + npcTurn + "  pitch " + headPitch
				+ "  (arrows adjust, shift = fine)", bounds.x + 6, bounds.y + 12);
		}
		// public:end chathead

		// public:end dev
		return null;
	}

	private void drawBackground(Graphics2D graphics)
	{
		BufferedImage sprite = spriteManager.getSprite(CHATBOX_SPRITE, 0);
		if (sprite != null)
		{
			graphics.drawImage(sprite, bounds.x, bounds.y, bounds.width, bounds.height, null);
		}
		else
		{
			// The sprite loads asynchronously; a matched fill covers the first frames.
			graphics.setColor(PARCHMENT);
			graphics.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
		}
	}

	private void drawSpeech(Graphics2D graphics)
	{
		com.follower.ui.GameFont font = gameFonts.get(DIALOG_FONT_ID);
		String[] wrapped = wrap(graphics, font, pages[page], TEXT_WIDTH); // public:cut devfonts
		// public:else String[] wrapped = wrap(pages[page], font::stringWidth, TEXT_WIDTH);
		// public:cut chathead
		BufferedImage face = animatedHead(wrapped.length);

		// The canvas is anchored so the model's origin lands at the measured
		// widget centre, its top row IS the dialog's top row, and the blit clips
		// at the dialog bounds - so tall hair is cut exactly where the real chat
		// surface cuts it. The PLAYER'S head anchors at the measured right-side
		// cell, the way a real player dialog mirrors the NPC one.
		int headCentreX = headIsPlayer
			? playerHeadRect.x + playerHeadRect.width / 2
			: originX();
		if (face != null)
		{
			// Clip at the dialog INTERFACE edge - the inner parchment - which is
			// the surface the real client cuts models at. Clipping at the outer
			// chatbox frame let hair run about six pixels too high, over the
			// border, which a real head never does.
			java.awt.Shape oldClip = graphics.getClip();
			int clipTop = bounds.y + dialogInsetY + clipTopExtra;
			graphics.setClip(bounds.x + dialogInsetX, clipTop,
				bounds.width - dialogInsetX * 2, bounds.y + bounds.height - clipTop);
			graphics.drawImage(face,
				bounds.x + headCentreX - face.getWidth() / 2, bounds.y, null);
			graphics.setClip(oldClip);
		}

		// public:end chathead
		// The measured text column: 380 wide at x=115 beside an NPC head on the
		// left, x=24 with the player's head on the right.
		int cellX = bounds.x + (headIsPlayer ? PLAYER_TEXT_X : NPC_TEXT_X);

		drawCell(graphics, font, speakerName(), cellX, TEXT_WIDTH,
			bounds.y + NAME_TOP, NAME.getRGB() & 0xFFFFFF);

		int lineHeight = measuredLineHeight(wrapped.length);
		int top = bounds.y + BODY_TOP + (BODY_HEIGHT - wrapped.length * lineHeight) / 2;
		for (String line : wrapped)
		{
			drawCell(graphics, font, line, cellX, TEXT_WIDTH, top, 0x000000);
			top += lineHeight;
		}

		// The client's own in-flight text: after a continue click, the prompt
		// reads "Please wait..." in its BASE colour (no hover white) until the
		// tick lands.
		String prompt = awaitingContinue ? "Please wait..." : "Click here to continue";
		int promptTop = bounds.y + CONTINUE_TOP;
		int promptWidth = textWidth(graphics, font, prompt); // public:cut devfonts
		// public:else int promptWidth = font.stringWidth(prompt);
		continueBounds = new Rectangle(
			cellX + (TEXT_WIDTH - promptWidth) / 2, promptTop, promptWidth, ROW_HEIGHT);

		drawCell(graphics, font, prompt, cellX, TEXT_WIDTH, promptTop,
			!awaitingContinue && hovered(continueBounds) ? 0xFFFFFF : 0x0000FF);
	}

	/**
	 * One line centred in a measured cell: the game's own glyphs when the font
	 * dump is loaded, the bundled TTF otherwise. {@code top} is the line's top
	 * edge - the glyphs' baked offsets place them within it, exactly as the
	 * client's font renderer does.
	 */
	private void drawCell(Graphics2D graphics, com.follower.ui.GameFont font,
		String text, int cellX, int cellWidth, int top, int rgb)
	{
		// public:cut devfonts
		if (font != null)
		{
		// public:end devfonts
			font.drawTop(graphics, text,
				cellX + (cellWidth - font.stringWidth(text)) / 2, top, rgb, false);
			// public:cut devfonts
			return;
		}
		graphics.setFont(PLAIN_12);
		graphics.setColor(new Color(rgb));
		int width = graphics.getFontMetrics().stringWidth(text);
		graphics.drawString(text, cellX + (cellWidth - width) / 2, top + 13);
			// public:end devfonts
	}
	// public:cut devfonts

	private int textWidth(Graphics2D graphics, com.follower.ui.GameFont font, String text)
	{
		if (font != null)
		{
			return font.stringWidth(text);
		}
		graphics.setFont(PLAIN_12);
		return graphics.getFontMetrics().stringWidth(text);
	}
	// public:end devfonts

	/** True when the mouse is inside {@code area} on the canvas. */
	private boolean hovered(Rectangle area)
	{
		net.runelite.api.Point mouse = client.getMouseCanvasPosition();
		return mouse != null && area.contains(mouse.getX(), mouse.getY());
	}

	private void drawOptions(Graphics2D graphics)
	{
		com.follower.ui.GameFont font = gameFonts.get(DIALOG_FONT_ID);
		int cellX = bounds.x + OPTION_X;

		drawCell(graphics, font, "Select an option", cellX, OPTION_WIDTH,
			bounds.y + OPTION_HEADER_TOP, NAME.getRGB() & 0xFFFFFF);

		// The game's own sword ornaments beside the header, at their measured
		// cells - sprite 302 left, mirror 301 right.
		BufferedImage swordLeft = spriteManager.getSprite(SWORD_LEFT_SPRITE, 0);
		BufferedImage swordRight = spriteManager.getSprite(SWORD_RIGHT_SPRITE, 0);
		if (swordLeft != null)
		{
			graphics.drawImage(swordLeft, bounds.x + SWORD_LEFT_X, bounds.y + SWORD_Y, null);
		}
		if (swordRight != null)
		{
			graphics.drawImage(swordRight, bounds.x + SWORD_RIGHT_X, bounds.y + SWORD_Y, null);
		}

		int count = node.optionText.length;
		int step = optionStep(count);
		int cellHeight = optionCellHeight(count);
		optionBounds = new Rectangle[count];
		int top = bounds.y + optionFirstTop(count);
		for (int i = 0; i < count; i++)
		{
			Rectangle row = new Rectangle(cellX, top, OPTION_WIDTH, cellHeight);
			optionBounds[i] = row;

			// Options are vertically centred in their cell (yAlign=1); the
			// 16-tall cell is the font's own line box, so only taller cells
			// push the text down. A clicked option shows the client's own
			// "Please wait..." until the tick lands - and unlike the continue
			// button (whose colour the client forces to base), options keep
			// their hover white while waiting.
			String label = i == pendingOptionIndex ? "Please wait..." : node.optionText[i];
			drawCell(graphics, font, label, cellX, OPTION_WIDTH,
				top + (cellHeight - 16) / 2, hovered(row) ? 0xFFFFFF : 0x000000);
			top += step;
		}
	}

	// public:cut chathead
	// public:cut dev
	/**
	 * Crisp flat text, centred in its column. Deliberately NO shadow: dialog text
	 * on parchment has none in the real client, and a shadow visibly fattens the
	 * glyphs - it was what made this box read "bolder" than a real one.
	 */
	private void drawCentred(Graphics2D graphics, String text,
		int left, int width, int y, Color color)
	{
		int textWidth = graphics.getFontMetrics().stringWidth(text);
		graphics.setColor(color);
		graphics.drawString(text, left + (width - textWidth) / 2, y);
	}

	// public:end dev
	// public:cut devfonts
	/**
	 * Greedy word wrap measured with the GAME's own advances when available -
	 * wrap decisions have to agree with the renderer or lines land wrong.
	 */
	// public:end devfonts
	// public:end chathead
	// public:cut devfonts
	private String[] wrap(Graphics2D graphics, com.follower.ui.GameFont font,
		String text, int maxWidth)
	{
		return wrap(text, candidate -> textWidth(graphics, font, candidate), maxWidth);
	}

	// public:end devfonts
	/**
	 * The wrap itself, against any measure. A line break typed into the text
	 * starts a new line, as the game's own break tag does, and a blank one
	 * is kept. A word wider than the column alone, such as a pasted link,
	 * is cut where it stops fitting and carried on to the next line; QA2,
	 * 15 Oct: left whole, it ran over the chathead and out of the box.
	 */
	static String[] wrap(String text, java.util.function.ToIntFunction<String> width, int maxWidth)
	{
		java.util.List<String> out = new java.util.ArrayList<>();
		for (String paragraph : text.split("\n", -1))
		{
			StringBuilder line = new StringBuilder();
			for (String word : paragraph.split(" "))
			{
				String candidate = line.length() == 0 ? word : line + " " + word;
				if (width.applyAsInt(candidate) > maxWidth && line.length() > 0)
				{
					out.add(line.toString());
					line = new StringBuilder(word);
				}
				else
				{
					line = new StringBuilder(candidate);
				}
				while (line.length() > 1 && width.applyAsInt(line.toString()) > maxWidth)
				{
					int cut = line.length() - 1;
					while (cut > 1 && width.applyAsInt(line.substring(0, cut)) > maxWidth)
					{
						cut--;
					}
					out.add(line.substring(0, cut));
					line = new StringBuilder(line.substring(cut));
				}
			}
			if (line.length() > 0 || (paragraph.isEmpty() && text.contains("\n")))
			{
				out.add(line.toString());
			}
		}
		return out.toArray(new String[0]);
	}
	// public:cut posing

	/**
	 * The most lines a box holds. Four, at the spacing the game gives four,
	 * fill the body's 67 rows; the chathead animations come in lengths for
	 * one to four lines, and no more.
	 */
	static final int LINES_PER_PAGE = 4;

	/**
	 * A text cut into the pages a box shows it on: wrapped to the box's
	 * column as it is drawn, and four lines to a page, each page its lines
	 * joined by line breaks so it wraps the same again when drawn.
	 */
	public String[] pagesFor(String text)
	{
		com.follower.ui.GameFont font = gameFonts.get(DIALOG_FONT_ID);
		java.awt.FontMetrics metrics = font != null ? null : FALLBACK_METRICS;
		return pages(text, candidate -> font != null ? font.stringWidth(candidate)
			: metrics.stringWidth(candidate), TEXT_WIDTH);
	}

	static String[] pages(String text, java.util.function.ToIntFunction<String> width, int maxWidth)
	{
		String[] lines = wrap(text, width, maxWidth);
		java.util.List<String> out = new java.util.ArrayList<>();
		for (int at = 0; at < lines.length; at += LINES_PER_PAGE)
		{
			out.add(String.join("\n",
				java.util.Arrays.copyOfRange(lines, at, Math.min(lines.length, at + LINES_PER_PAGE))));
		}
		if (out.isEmpty())
		{
			out.add("");
		}
		return out.toArray(new String[0]);
	}

	/** The fallback font's measure, for paging before anything is drawn. */
	private static final java.awt.FontMetrics FALLBACK_METRICS =
		new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB).createGraphics().getFontMetrics(PLAIN_12);
	// public:end posing
}
