package com.follower;

import java.awt.*;
import java.util.Set;
import java.util.function.*;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.swing.*;
import net.runelite.client.ui.ColorScheme;

/**
 * The sentences the player muted with "Don't say that", one to a row with an
 * Unmute button, and Unmute all. Opened from the Messages window; it reads
 * the list afresh each time it is shown and after every change.
 */
class MutedLinesDialog extends JDialog
{
	final Supplier<Set<String>> muted;
	final Consumer<String> unmute;
	final JPanel rows = Ui.column(new JPanel());

	/** @param unmute takes one template off the list, or all of them when given null */
	MutedLinesDialog(Supplier<Set<String>> muted, Consumer<String> unmute)
	{
		super((java.awt.Frame) null, Resources.text("mutedLinesTitle"), false);
		this.muted = muted;
		this.unmute = unmute;

		var root = Ui.panel(new BorderLayout(0, 6));
		root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		root.add(Ui.scroller(rows), BorderLayout.CENTER);

		var all = new JButton(Resources.text("mutedLinesUnmuteAll"));
		all.addActionListener(e -> change(null));
		var bottom = Ui.panel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
		bottom.add(all);
		root.add(bottom, BorderLayout.SOUTH);

		setContentPane(root);
		setPreferredSize(new Dimension(520, 360));
		pack();
		setLocationRelativeTo(null);
	}

	/** Shows the window, fronting it if already open. */
	void open()
	{
		rebuild();
		setVisible(true);
		toFront();
	}

	void change(String template)
	{
		unmute.accept(template);
		rebuild();
	}

	/** One row per muted sentence, or the note that none is. */
	int rebuild()
	{
		rows.removeAll();
		var lines = muted.get();
		if (lines.isEmpty())
			rows.add(Ui.label(Ui.html(440, Resources.text("mutedLinesNone")), ColorScheme.LIGHT_GRAY_COLOR));
		for (String line : lines)
		{
			var row = Ui.panel(new BorderLayout(6, 0));
			row.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));
			var text = Ui.label(Ui.html(380, line), ColorScheme.LIGHT_GRAY_COLOR);
			var button = new JButton(Resources.text("mutedLinesUnmute"));
			button.addActionListener(e -> change(line));
			row.add(text, BorderLayout.CENTER);
			row.add(button, BorderLayout.EAST);
			rows.add(row);
		}
		Ui.relayout(rows);
		return lines.size();
	}
}
