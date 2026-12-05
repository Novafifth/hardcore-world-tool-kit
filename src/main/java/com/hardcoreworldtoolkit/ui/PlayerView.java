package com.hardcoreworldtoolkit.ui;

import static com.hardcoreworldtoolkit.ui.PanelComponents.ALERT;
import static com.hardcoreworldtoolkit.ui.PanelComponents.GOOD;
import static com.hardcoreworldtoolkit.ui.PanelComponents.HC_RED;
import static com.hardcoreworldtoolkit.ui.PanelComponents.column;
import static com.hardcoreworldtoolkit.ui.PanelComponents.primaryButton;
import static com.hardcoreworldtoolkit.ui.PanelComponents.smallLabel;
import static com.hardcoreworldtoolkit.ui.PanelComponents.stat;
import static com.hardcoreworldtoolkit.ui.PanelComponents.wrapText;
import com.hardcoreworldtoolkit.MarketClient;
import com.hardcoreworldtoolkit.MarketData;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import javax.swing.Box;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import net.runelite.api.Skill;
import net.runelite.client.game.SkillIconManager;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;
import net.runelite.client.util.LinkBrowser;
import net.runelite.client.util.QuantityFormatter;
import okhttp3.HttpUrl;

class PlayerView
{
	private static final SkillIconManager SKILL_ICONS = new SkillIconManager();
	private final MarketClient market;
	private final JPanel root = column();
	private final JPanel body = column();
	private String current;

	PlayerView(MarketClient market, Runnable onBack)
	{
		this.market = market;
		JButton back = new JButton("< Back");
		back.addActionListener(e -> onBack.run());
		back.setAlignmentX(Component.LEFT_ALIGNMENT);
		root.add(back);
		root.add(Box.createVerticalStrut(8));
		root.add(body);
	}

	JComponent getComponent()
	{
		return root;
	}

	static String profileUrl(String name)
	{
		return HttpUrl.get("https://hcwtoolkit.com/tools/hiscores").newBuilder()
			.addQueryParameter("from", "plugin").addQueryParameter("utm_source", "plugin")
			.addQueryParameter("utm_medium", "profile_button").addQueryParameter("name", name).build().toString();
	}

	void open(String name)
	{
		current = name;
		show(name, wrapText("Loading...", ColorScheme.LIGHT_GRAY_COLOR));
		market.player(name, p -> { if (name.equals(current)) show(name, profile(p)); },
			err -> { if (name.equals(current)) show(name, wrapText("Couldn't load: " + err, ColorScheme.LIGHT_GRAY_COLOR)); });
	}

	private void show(String name, JComponent content)
	{
		body.removeAll();
		JLabel title = new JLabel(name);
		title.setFont(FontManager.getRunescapeBoldFont());
		title.setForeground(Color.WHITE);
		title.setAlignmentX(Component.LEFT_ALIGNMENT);
		body.add(title);
		body.add(Box.createVerticalStrut(6));
		body.add(content);
		body.add(Box.createVerticalStrut(8));
		JButton full = primaryButton("Full profile");
		full.addActionListener(e -> LinkBrowser.browse(profileUrl(name)));
		full.setAlignmentX(Component.LEFT_ALIGNMENT);
		full.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
		body.add(full);
		body.revalidate();
		body.repaint();
	}

	private static JComponent profile(MarketData.Player p)
	{
		JPanel c = column();
		MarketData.Hiscores hs = p.getHiscores();
		boolean ok = hs != null && "ok".equals(hs.getStatus());
		JPanel grid = new JPanel(new GridLayout(2, 2, 4, 4));
		grid.setOpaque(false);
		grid.add(stat("Total level", ok ? num(hs.getTotal()) : "-", ok && hs.getRank() != null ? "#" + num(hs.getRank()) : null, HC_RED));
		grid.add(stat("Combat", ok ? num(hs.getCombat()) : "-", null, HC_RED));
		grid.add(stat("Deaths", num(p.getDeaths()), null, ALERT));
		grid.add(stat("PK kills", num(p.getKills()), p.getKillRank() != null ? "#" + num(p.getKillRank()) : null, GOOD));
		grid.setAlignmentX(Component.LEFT_ALIGNMENT);
		c.add(grid);
		c.add(Box.createVerticalStrut(6));
		if (ok && !hs.getSkills().isEmpty())
		{
			JPanel skills = new JPanel(new GridLayout(0, 3, 4, 2));
			skills.setOpaque(false);
			for (MarketData.Skill s : hs.getSkills())
			{
				JLabel cell = smallLabel(String.valueOf(s.getLevel()), Color.WHITE);
				cell.setToolTipText(s.getName());
				try
				{
					cell.setIcon(new ImageIcon(SKILL_ICONS.getSkillImage(Skill.valueOf(s.getName().toUpperCase()), true)));
				}
				catch (IllegalArgumentException e)
				{
					cell.setText(s.getName() + " " + s.getLevel());
				}
				cell.setIconTextGap(6);
				skills.add(cell);
			}
			skills.setAlignmentX(Component.LEFT_ALIGNMENT);
			c.add(skills);
			c.add(Box.createVerticalStrut(6));
		}
		if (!ok)
		{
			c.add(wrapText(hs != null && "missing".equals(hs.getStatus()) ? "Not on the Hardcore hiscores." : "Hiscores unavailable right now.", ColorScheme.LIGHT_GRAY_COLOR));
		}
		if (p.getBestStreak() > 0)
		{
			c.add(wrapText("Best kill streak: " + p.getBestStreak(), ColorScheme.LIGHT_GRAY_COLOR));
		}
		MarketData.Death d = p.getLastDeath();
		String by = d == null ? null : d.getOther() != null ? d.getOther() : d.isByPlayer() ? "a player" : null;
		String ago = d == null ? null : Format.ago(d.getAt());
		c.add(wrapText(d == null ? "No deaths seen." : "Last died " + ("now".equals(ago) ? "just now" : ago + " ago")
			+ (by != null ? " to " + by : "") + (d.getRegion() != null ? " in " + d.getRegion() : "") + ".", ColorScheme.LIGHT_GRAY_COLOR));
		return c;
	}

	private static String num(Number n)
	{
		return n == null ? "-" : QuantityFormatter.formatNumber(n.longValue());
	}
}
