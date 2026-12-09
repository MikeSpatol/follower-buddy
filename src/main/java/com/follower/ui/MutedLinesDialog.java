package com.follower.ui;

import com.follower.Resources;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import net.runelite.client.ui.ColorScheme;

/**
 * The sentences the player muted with "Don't say that", one to a row with an
 * Unmute button, and Unmute all. Opened from the Messages window; it reads
 * the list afresh each time it is shown and after every change.
 */
final class MutedLinesDialog extends JDialog
{
	private final Supplier<Set<String>> muted;
	private final Consumer<String> unmute;
	private final JPanel rows = Ui.column(new JPanel());

	/** @param unmute takes one template off the list, or all of them when given null */
	MutedLinesDialog(Supplier<Set<String>> muted, Consumer<String> unmute)
	{
		super((java.awt.Frame) null, Resources.text("mutedLinesTitle"), false);
		this.muted = muted;
		this.unmute = unmute;

		JPanel root = Ui.panel(new BorderLayout(0, 6));
		root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		root.add(Ui.scroller(rows), BorderLayout.CENTER);

		JButton all = new JButton(Resources.text("mutedLinesUnmuteAll"));
		all.addActionListener(e -> change(null));
		JPanel bottom = Ui.panel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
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

	private void change(String template)
	{
		unmute.accept(template);
		rebuild();
	}

	/** One row per muted sentence, or the note that none is. */
	int rebuild()
	{
		rows.removeAll();
		Set<String> lines = muted.get();
		if (lines.isEmpty())
		{
			rows.add(Ui.label(Ui.html(440, Resources.text("mutedLinesNone")), ColorScheme.LIGHT_GRAY_COLOR));
		}
		for (String line : lines)
		{
			JPanel row = Ui.panel(new BorderLayout(6, 0));
			row.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));
			JLabel text = Ui.label(Ui.html(380, line), ColorScheme.LIGHT_GRAY_COLOR);
			JButton button = new JButton(Resources.text("mutedLinesUnmute"));
			button.addActionListener(e -> change(line));
			row.add(text, BorderLayout.CENTER);
			row.add(button, BorderLayout.EAST);
			rows.add(row);
		}
		Ui.relayout(rows);
		return lines.size();
	}
}
