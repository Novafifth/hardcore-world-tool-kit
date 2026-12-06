package com.hardcoreworldtoolkit.ui;

import static com.hardcoreworldtoolkit.ui.PanelComponents.ALERT;
import static com.hardcoreworldtoolkit.ui.PanelComponents.GOOD;
import static com.hardcoreworldtoolkit.ui.PanelComponents.HC_RED;
import static com.hardcoreworldtoolkit.ui.PanelComponents.clickable;
import static com.hardcoreworldtoolkit.ui.PanelComponents.column;
import static com.hardcoreworldtoolkit.ui.PanelComponents.lineRow;
import static com.hardcoreworldtoolkit.ui.PanelComponents.primaryButton;
import static com.hardcoreworldtoolkit.ui.PanelComponents.sectionLabel;
import static com.hardcoreworldtoolkit.ui.PanelComponents.smallLabel;
import static com.hardcoreworldtoolkit.ui.PanelComponents.stat;
import static com.hardcoreworldtoolkit.ui.PanelComponents.wrapText;
import com.hardcoreworldtoolkit.MarketClient;
import com.hardcoreworldtoolkit.MarketData;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.function.Consumer;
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
	private static final int RECENT = 5;
	private static final int TOP = 3;
	private final MarketClient market;
	private final Consumer<String> onPlayer;
	private final JPanel root = column();
	private final JPanel body = column();
	private String current;

	PlayerView(MarketClient market, Runnable onBack, Consumer<String> onPlayer)
	{
		this.market = market;
		this.onPlayer = onPlayer;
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

	private JComponent profile(MarketData.Player p)
	{
		JPanel c = column();
		MarketData.Hiscores hs = p.getHiscores();
		boolean ok = hs != null && "ok".equals(hs.getStatus());
		MarketData.Death d = p.getLastDeath();
		String ago = d == null ? null : Format.ago(d.getAt());
		String status = (p.getLiveStreak() > 0 ? "On a " + p.getLiveStreak() + "-kill streak · "
			: p.getBestStreak() > 0 ? "Best kill streak " + p.getBestStreak() + " · " : "")
			+ (d == null ? "No deaths seen" : "Last died " + ("now".equals(ago) ? "just now" : ago + " ago"));
		c.add(wrapText(status, p.getLiveStreak() > 0 ? GOOD : ColorScheme.LIGHT_GRAY_COLOR));
		c.add(Box.createVerticalStrut(6));
		JPanel grid = new JPanel(new GridLayout(2, 2, 4, 4));
		grid.setOpaque(false);
		grid.add(stat("Total level", ok ? num(hs.getTotal()) : "-", ok && hs.getRank() != null ? "#" + num(hs.getRank()) : null, HC_RED));
		grid.add(stat("Combat", ok ? num(hs.getCombat()) : "-", null, HC_RED));
		grid.add(stat("Deaths", num(p.getDeaths()), null, ALERT));
		grid.add(stat("PK kills", num(p.getKills()), p.getKillRank() != null ? "#" + num(p.getKillRank()) : null, GOOD));
		grid.setAlignmentX(Component.LEFT_ALIGNMENT);
		c.add(grid);
		if (!ok)
		{
			c.add(Box.createVerticalStrut(6));
			c.add(wrapText(hs != null && "missing".equals(hs.getStatus()) ? "Not on the Hardcore hiscores." : "Hiscores unavailable right now.", ColorScheme.LIGHT_GRAY_COLOR));
		}
		if (!p.getRecent().isEmpty())
		{
			JPanel rows = section(c, "Recent");
			for (MarketData.Death e : p.getRecent().subList(0, Math.min(RECENT, p.getRecent().size())))
			{
				boolean kill = "kill".equals(e.getKind());
				String other = e.getOther() != null ? e.getOther() : e.isByPlayer() ? "a player" : "unknown";
				String text = (kill ? "Killed " : "Died to ") + other + (kill && e.getLevel() != null ? " (" + e.getLevel() + ")" : "");
				JComponent row = lineRow(text, Format.ago(e.getAt()), kill ? GOOD : HC_RED, ColorScheme.LIGHT_GRAY_COLOR,
					text + (e.getRegion() != null ? " · " + e.getRegion() : ""));
				rows.add(e.isByPlayer() && e.getOther() != null ? clickable(row, () -> onPlayer.accept(e.getOther())) : row);
				rows.add(Box.createVerticalStrut(2));
			}
		}
		if (!p.getKillers().isEmpty())
		{
			JPanel rows = section(c, "Killed most by");
			for (MarketData.Grave k : p.getKillers().subList(0, Math.min(TOP, p.getKillers().size())))
			{
				JComponent row = lineRow(k.getKiller(), k.getDeaths() + "x", HC_RED);
				rows.add(k.isByPlayer() && !"A player".equals(k.getKiller()) ? clickable(row, () -> onPlayer.accept(k.getKiller())) : row);
				rows.add(Box.createVerticalStrut(2));
			}
		}
		if (!p.getRegions().isEmpty())
		{
			JPanel rows = section(c, "Regions");
			for (MarketData.Grave r : p.getRegions().subList(0, Math.min(TOP, p.getRegions().size())))
			{
				rows.add(lineRow(r.getRegion(), r.getDeaths() + " deaths · " + r.getKills() + " kills", HC_RED));
				rows.add(Box.createVerticalStrut(2));
			}
		}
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
			section(c, "Skills").add(skills);
		}
		return c;
	}

	private static JPanel section(JPanel c, String title)
	{
		c.add(Box.createVerticalStrut(8));
		c.add(sectionLabel(title));
		JPanel rows = column();
		c.add(rows);
		return rows;
	}

	private static String num(Number n)
	{
		return n == null ? "-" : QuantityFormatter.formatNumber(n.longValue());
	}
}
