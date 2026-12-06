package com.hardcoreworldtoolkit.ui;

import static com.hardcoreworldtoolkit.ui.Format.compact;
import static com.hardcoreworldtoolkit.ui.Format.describe;
import static com.hardcoreworldtoolkit.ui.Format.when;
import static com.hardcoreworldtoolkit.ui.PanelComponents.GOOD;
import static com.hardcoreworldtoolkit.ui.PanelComponents.HC_RED;
import static com.hardcoreworldtoolkit.ui.PanelComponents.clickable;
import static com.hardcoreworldtoolkit.ui.PanelComponents.column;
import static com.hardcoreworldtoolkit.ui.PanelComponents.iconButton;
import static com.hardcoreworldtoolkit.ui.PanelComponents.lineRow;
import static com.hardcoreworldtoolkit.ui.PanelComponents.lineRow2;
import static com.hardcoreworldtoolkit.ui.PanelComponents.linkLabel;
import static com.hardcoreworldtoolkit.ui.PanelComponents.mutedLabel;
import static com.hardcoreworldtoolkit.ui.PanelComponents.segButton;
import static com.hardcoreworldtoolkit.ui.PanelComponents.styleSeg;
import static com.hardcoreworldtoolkit.ui.PanelComponents.styleTab;
import static com.hardcoreworldtoolkit.ui.PanelComponents.tabButton;
import static com.hardcoreworldtoolkit.ui.PanelComponents.tradeRow;
import static com.hardcoreworldtoolkit.ui.PanelComponents.wrapText;
import com.hardcoreworldtoolkit.MarketClient;
import com.hardcoreworldtoolkit.MarketData;
import com.hardcoreworldtoolkit.TradeEvent;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.text.JTextComponent;
import net.runelite.api.gameval.ItemID;
import net.runelite.client.game.ItemManager;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.util.QuantityFormatter;

/**
 * Home card: the "Get started" card (when there is something to set up), your open offers, your profit, Market / Trading / Hiscores tabs, an "updated" line
 * with a refresh button, a stats line and the list. The two lists are separate {@link RowList}s, so switching tabs
 * or refreshing never rebuilds rows that are already there. EDT only.
 */
class HomeView
{
	private final JPanel panel = column();
	private final JPanel tabs = new JPanel(new GridLayout(1, 3, 0, 0));
	private final JLabel statsLabel = mutedLabel("");
	/** The bond rate row, above the tabs; hidden until the server has a rate. */
	private final JPanel bond = new JPanel(new BorderLayout());
	private final ItemManager itemManager;
	private final BiConsumer<Integer, String> onOpen;
	private final JLabel updatedLabel = mutedLabel("");
	/** "Updated Xs ago" plus the refresh button; only on the Market tab once it has data. */
	private final JPanel updatedRow = new JPanel(new BorderLayout(4, 0));
	private final JTextComponent message = (JTextComponent) wrapText("", ColorScheme.LIGHT_GRAY_COLOR);
	private final RowList<MarketRows.Row> marketList;
	private final RowList<RowList.Keyed<TradeEvent>> mineList;
	private final RowList<MarketData.Flip> flipsList;
	private final RowList<MarketData.Gap> gapsList;
	private final RowList<MarketData.Grave> graveList;
	private final JPanel subTabs = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
	private final JLabel myProfile;

	/** 0 Market, 1 Trading, 2 Hiscores. */
	private int tab;
	/** Each tab's toggle: Live / My trades, Flips / Gaps, Just died / Falls / Killers. */
	private final int[] sub = new int[3];
	/** Epoch ms of the last successful market load, or 0. */
	private long lastUpdated;
	private boolean hasMarketData;
	/** The Market tab's stats text from its last load, put back when switching to it. */
	private String marketStats = "";
	/** Why the last market refresh failed, while its old data is still shown; null if it didn't. */
	private String failed;

	/**
	 * @param welcome   the "Get started" card, shown above the tabs (it hides itself when not needed)
	 * @param offers    "Your offers", below the welcome card (it hides itself when you have none)
	 * @param profit    "Profit", below your offers (it hides itself until there are numbers)
	 * @param onTab     run when a tab is clicked, to load it
	 * @param onRefresh the refresh button
	 * @param onOpen    opens an item from a row
	 * @param onPlayer  opens a player's profile
	 */
	HomeView(ItemManager itemManager, JComponent welcome, JComponent offers, JComponent profit, Runnable onTab, Runnable onRefresh,
		BiConsumer<Integer, String> onOpen, Consumer<String> onPlayer, Runnable onMyProfile)
	{
		this.itemManager = itemManager;
		this.onOpen = onOpen;
		marketList = new RowList<>(r -> r.getEvent().getId(), r -> when(r.getEvent().getKind(), r.getEvent().getReceivedAt()),
			r -> marketRow(itemManager, r, onOpen));
		marketList.setEmptyText("No trades yet.");
		mineList = new RowList<>(k -> k.key, k -> when(k.value.getKind(), k.value.getTs()),
			k -> row(itemManager, k.value.getItemId(), k.value.getName(), k.value.getKind(), k.value.getSide(),
				k.value.getQty(), k.value.getPrice(), k.value.getTs(), onOpen));
		mineList.setEmptyText("No trades recorded yet. Trade on a Hardcore World or open your GE History.");
		flipsList = new RowList<>(f -> f.getId(), f -> f.getBuy() + ":" + f.getSell() + ":" + f.getQty() + ":" + f.getProfitHigh(),
			f -> tradeRow(itemManager, f.getId(), f.getName(), compact(f.getBuy()) + " \u2192 " + compact(f.getSell()) + " \u00b7 " + compact(f.getQty()),
				"+" + compact(f.getProfitLow()) + "\u2013" + compact(f.getProfitHigh()), true, onOpen));
		flipsList.setEmptyText("No flips for this much gold right now.");
		gapsList = new RowList<>(g -> g.getId(), g -> g.getWanted() + ":" + g.getBid() + ":" + g.getOffered() + ":" + g.getRevenue(),
			g -> tradeRow(itemManager, g.getId(), g.getName(), compact(g.getWanted()) + " @ " + compact(g.getBid()) + " \u00b7 " + compact(g.getOffered()) + " sell",
				compact(g.getRevenue()) + "/h", true, onOpen));
		gapsList.setEmptyText("No gaps right now.");
		graveList = new RowList<>(g -> sub[2] + ":" + g.getVictim() + ":" + g.getKiller() + ":" + g.getAt(), g -> graveRow(g, onPlayer));
		graveList.setEmptyText("No deaths seen yet.");
		myProfile = linkLabel("My profile ›", onMyProfile);
		myProfile.setAlignmentX(Component.LEFT_ALIGNMENT);

		tabs.setOpaque(false);
		JButton[] tabButtons = {tabButton("Market"), tabButton("Trading"), tabButton("Hiscores")};
		JButton[][] segs = {{segButton("Live"), segButton("My trades")}, {segButton("Flips"), segButton("Gaps")},
			{segButton("Just died"), segButton("Falls"), segButton("Killers")}};
		JPanel[] toggles = new JPanel[3];
		Runnable style = () ->
		{
			for (int t = 0; t < 3; t++)
			{
				styleTab(tabButtons[t], tab == t);
				toggles[t].setVisible(tab == t);
				for (int s = 0; s < segs[t].length; s++)
				{
					styleSeg(segs[t][s], sub[t] == s);
				}
			}
			myProfile.setVisible(tab == 2 && tabs.isVisible());
		};
		subTabs.setOpaque(false);
		subTabs.setBorder(new EmptyBorder(10, 0, 8, 0));
		for (int t = 0; t < 3; t++)
		{
			int tt = t;
			tabButtons[t].addActionListener(e -> selectTab(tt, sub[tt], style, onTab));
			tabs.add(tabButtons[t]);
			toggles[t] = new JPanel(new GridLayout(1, segs[t].length, 0, 0));
			toggles[t].setBorder(new LineBorder(ColorScheme.MEDIUM_GRAY_COLOR));
			for (int s = 0; s < segs[t].length; s++)
			{
				int ss = s;
				segs[t][s].addActionListener(e -> selectTab(tt, ss, style, onTab));
				if (segs[t].length > 2)
				{
					segs[t][s].setBorder(new EmptyBorder(6, 10, 6, 10));
				}
				toggles[t].add(segs[t][s]);
			}
			subTabs.add(toggles[t]);
		}
		style.run();
		subTabs.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
		subTabs.setAlignmentX(Component.LEFT_ALIGNMENT);
		tabs.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
		tabs.setAlignmentX(Component.LEFT_ALIGNMENT);

		updatedRow.setOpaque(false);
		updatedRow.setVisible(false);
		updatedRow.add(updatedLabel, BorderLayout.CENTER);
		JButton refresh = iconButton(Icons.refresh(), "Refresh now", 22);
		refresh.addActionListener(e -> onRefresh.run());
		updatedRow.add(refresh, BorderLayout.EAST);
		updatedRow.setAlignmentX(Component.LEFT_ALIGNMENT);
		updatedRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
		statsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

		panel.add(welcome);
		panel.add(offers);
		panel.add(profit);
		bond.setOpaque(false);
		bond.setVisible(false);
		bond.setBorder(new EmptyBorder(0, 0, 6, 0));
		bond.setAlignmentX(Component.LEFT_ALIGNMENT);
		panel.add(bond);
		panel.add(tabs);
		panel.add(subTabs);
		panel.add(myProfile);
		panel.add(Box.createVerticalStrut(4));
		panel.add(updatedRow);
		panel.add(Box.createVerticalStrut(2));
		panel.add(statsLabel);
		panel.add(Box.createVerticalStrut(6));
		message.setVisible(false);
		panel.add(message);
		panel.add(marketList.getComponent());
		panel.add(mineList.getComponent());
		mineList.getComponent().setVisible(false);
		panel.add(flipsList.getComponent());
		flipsList.getComponent().setVisible(false);
		panel.add(gapsList.getComponent());
		gapsList.getComponent().setVisible(false);
		panel.add(graveList.getComponent());
		graveList.getComponent().setVisible(false);
		// The Market tab is selected first: say it's loading rather than show an empty list.
		showLoading();
	}

	/** A Market row: an item's latest trade, as one "Traded" row when both sides of it were reported. */
	private static JComponent marketRow(ItemManager itemManager, MarketRows.Row r, BiConsumer<Integer, String> onOpen)
	{
		MarketData.FeedEvent e = r.getEvent();
		if (!r.isBothSides())
		{
			return row(itemManager, e.getItemId(), e.getName(), e.getKind(), e.getSide(), e.getQty(), e.getPrice(),
				e.getReceivedAt(), onOpen);
		}
		return tradeRow(itemManager, e.getItemId(), e.getName(), Format.traded(e.getQty(), e.getPrice()),
			Format.when(e.getKind(), e.getReceivedAt()), onOpen);
	}

	/** An item row. */
	private static JComponent row(ItemManager itemManager, int itemId, String name, String kind, String side, int qty,
		long price, long ts, BiConsumer<Integer, String> onOpen)
	{
		String line2 = describe(kind, side, qty, price);
		return tradeRow(itemManager, itemId, name, line2, Format.when(kind, ts), onOpen);
	}

	private JComponent graveRow(MarketData.Grave g, Consumer<String> onPlayer)
	{
		if (sub[2] == 2)
		{
			return clickable(lineRow(g.getKiller(), g.getKills() + " kills", GOOD), () -> onPlayer.accept(g.getKiller()));
		}
		String by = g.getKiller() != null ? g.getKiller() : g.isByPlayer() ? "a player" : g.getRegion();
		String name = g.getVictim() != null ? g.getVictim() : "A player";
		String line2 = (g.getLevel() != null ? "Total " + g.getLevel() + (by != null ? " \u00b7 " : "") : "") + (by != null ? by : "");
		JComponent row = lineRow2(name, line2, Format.ago(g.getAt()), HC_RED,
			name + ": " + line2 + (g.getRegion() != null && !g.getRegion().equals(by) ? " \u00b7 " + g.getRegion() : ""));
		return g.getVictim() != null ? clickable(row, () -> onPlayer.accept(g.getVictim())) : row;
	}

	private RowList<?> shown()
	{
		return tab == 1 ? (sub[1] == 0 ? flipsList : gapsList) : tab == 2 ? graveList : sub[0] == 1 ? mineList : marketList;
	}

	private void selectTab(int newTab, int newSub, Runnable style, Runnable onTab)
	{
		if (newTab != tab || newSub != sub[newTab])
		{
			tab = newTab;
			sub[tab] = newSub;
			// A different tab starts at its first page and doesn't flash rows as new.
			shown().reset();
			showOnly(null);
			if (tab != 0)
			{
				setStats("");
				showMessage("Loading\u2026");
			}
			else if (sub[0] == 0)
			{
				if (hasMarketData)
				{
					// Show the feed we have right away; the load that follows only adds what's new.
					setStats(marketStats);
					message.setVisible(false);
					marketList.getComponent().setVisible(true);
				}
				else
				{
					showLoading();
				}
			}
		}
		style.run();
		onTab.run();
	}

	/** Shows the estimated Hardcore : OSRS rate as a bond row (it opens the bond), or hides it without a rate. */
	void showBond(MarketData.SwapRate s)
	{
		bond.removeAll();
		boolean show = s != null && s.getRate() != null && s.getRate() > 0;
		if (show)
		{
			String avg = Format.ratio(s.getRate());
			String range = avg;
			if (s.getRateLow() != null && s.getRateHigh() != null
				&& !Format.ratio(s.getRateLow()).equals(Format.ratio(s.getRateHigh())))
			{
				range = Format.ratio(s.getRateLow()) + "\u2013" + Format.ratio(s.getRateHigh());
			}
			JComponent row = tradeRow(itemManager, ItemID.OSRS_BOND, "Est. Swap Rate  1 : " + range,
				"Average 1 : " + avg, null, onOpen);
			row.setToolTipText("Based off bond prices (Hardcore : OSRS GP)");
			bond.add(row, BorderLayout.CENTER);
			bond.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height + 6));
		}
		bond.setVisible(show);
		bond.revalidate();
		bond.repaint();
	}

	JComponent getComponent()
	{
		return panel;
	}

	/** True when the "My trades" tab is selected. */
	boolean isShowingMine()
	{
		return tab == 0 && sub[0] == 1;
	}

	void showMine(List<TradeEvent> trades)
	{
		setStats("Your Hardcore World trades");
		message.setVisible(false);
		showOnly(mineList);
		mineList.setItems(RowList.withOccurrenceKeys(trades, ItemSections::tradeKey));
		tick();
	}

	void showNotConnected()
	{
		tabs.setVisible(false);
		subTabs.setVisible(false);
		myProfile.setVisible(false);
		bond.setVisible(false);
		setStats("");
		message.setVisible(false);
		showOnly(null);
		tick();
	}

	void showTabs()
	{
		tabs.setVisible(true);
		subTabs.setVisible(true);
		myProfile.setVisible(tab == 2);
	}

	boolean isShowingLive()
	{
		return tab == 0 && sub[0] == 0;
	}

	boolean isShowingFlips()
	{
		return tab == 1 && sub[1] == 0;
	}

	boolean isShowingGaps()
	{
		return tab == 1 && sub[1] == 1;
	}

	void showFlips(List<MarketData.Flip> flips, long capital)
	{
		setStats(flips.size() + " flips \u00b7 " + compact(capital) + " gold \u00b7 profit over 4h");
		message.setVisible(false);
		showOnly(flipsList);
		flipsList.setItems(flips);
		tick();
	}

	void showGaps(List<MarketData.Gap> gaps)
	{
		setStats(gaps.size() + " gaps \u00b7 gp an hour for the supplier");
		message.setVisible(false);
		showOnly(gapsList);
		gapsList.setItems(gaps);
		tick();
	}

	boolean isShowingHiscores()
	{
		return tab == 2;
	}

	void showGraves(MarketData.Graveyard g)
	{
		setStats(sub[2] == 0 ? "The newest Hardcore deaths" : sub[2] == 1 ? "The highest-level deaths" : "Most player kills");
		message.setVisible(false);
		showOnly(graveList);
		graveList.setItems(sub[2] == 0 ? g.getRecent() : sub[2] == 1 ? g.getHighest() : g.getTopPlayers());
		tick();
	}

	/** A failed Trading or Hiscores load: said only while nothing has loaded. */
	void showTabError(String text)
	{
		if (shown().getComponent().isVisible())
		{
			return;
		}
		setStats("");
		showMessage(text);
	}

	private void showOnly(RowList<?> list)
	{
		marketList.getComponent().setVisible(list == marketList);
		mineList.getComponent().setVisible(list == mineList);
		flipsList.getComponent().setVisible(list == flipsList);
		gapsList.getComponent().setVisible(list == gapsList);
		graveList.getComponent().setVisible(list == graveList);
	}

	/** Show the merged Market feed ({@link FeedMerge}): each item's latest trade ({@link MarketRows}), newest first. */
	void showMarket(MarketData.Stats s, List<MarketData.FeedEvent> events)
	{
		marketStats = s == null ? "" : "<html>" + s.getOpenBids() + " bids · " + s.getOpenAsks() + " asks open<br>"
			+ QuantityFormatter.quantityToStackSize(s.getUnits24()) + " units / " + QuantityFormatter.quantityToStackSize(s.getGp24())
			+ " gp traded in 24h</html>";
		setStats(marketStats);
		message.setVisible(false);
		showOnly(marketList);
		marketList.setItems(MarketRows.latestPerItem(events));
		hasMarketData = true;
		failed = null;
		lastUpdated = System.currentTimeMillis();
		tick();
	}

	/** A market refresh failed: replace the list only if nothing was loaded yet, otherwise just say so. */
	void showError(String text)
	{
		if (!hasMarketData)
		{
			setStats("");
			showMessage(text);
			marketList.getComponent().setVisible(false);
			mineList.getComponent().setVisible(false);
		}
		else
		{
			failed = text;
		}
		tick();
	}

	/** Forget the loaded market (connection changed); the next load starts fresh. */
	void resetMarket()
	{
		// Empty first, then reset: the first real load must not count as new rows.
		marketList.setItems(new ArrayList<>());
		marketList.reset();
		hasMarketData = false;
		marketStats = "";
		lastUpdated = 0;
		failed = null;
		if (isShowingLive())
		{
			showLoading();
		}
	}

	/** The Market tab before its first load: no list (not "No trades yet."), just a loading line. */
	private void showLoading()
	{
		setStats("");
		showMessage("Loading…");
		marketList.getComponent().setVisible(false);
		mineList.getComponent().setVisible(false);
		tick();
	}

	/** Once a second while shown: update the "updated Xs ago" text (market tab only). */
	void tick()
	{
		String text;
		Color color = ColorScheme.LIGHT_GRAY_COLOR;
		if (!isShowingLive() || !hasMarketData)
		{
			text = "";
		}
		else if (failed != null)
		{
			// The reason in a few words; the full sentence is in the tooltip.
			text = failedText(failed);
			color = ColorScheme.PROGRESS_ERROR_COLOR;
		}
		else
		{
			text = "Updated " + Format.updatedAgo(lastUpdated, System.currentTimeMillis());
		}
		boolean rowShown = isShowingLive() && hasMarketData;
		if (updatedRow.isVisible() != rowShown)
		{
			updatedRow.setVisible(rowShown);
		}
		if (!text.equals(updatedLabel.getText()))
		{
			updatedLabel.setText(text);
			updatedLabel.setForeground(color);
			updatedLabel.setToolTipText(failed != null ? failed + " Showing the last data received." : null);
		}
	}

	/** The status line after a failed refresh, e.g. "Update failed: server unreachable". */
	static String failedText(String error)
	{
		return "Update failed: " + MarketClient.shortReason(error);
	}

	void stop()
	{
		marketList.stop();
		mineList.stop();
		flipsList.stop();
		gapsList.stop();
		graveList.stop();
	}

	private void setStats(String text)
	{
		if (!text.equals(statsLabel.getText()))
		{
			statsLabel.setText(text);
		}
	}

	private void showMessage(String text)
	{
		if (!text.equals(message.getText()))
		{
			message.setText(text);
		}
		message.setVisible(true);
	}
}
