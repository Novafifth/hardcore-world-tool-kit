package com.hardcoreworldtoolkit;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Notification;
import net.runelite.client.config.Range;

@ConfigGroup(HardcoreWorldToolKitConfig.GROUP)
public interface HardcoreWorldToolKitConfig extends Config
{
	String GROUP = "hardcore-world-tool-kit";
	String KEY_CONNECTED = "connected";
	String KEY_STATS_NOTICE_SEEN = "statsNoticeSeen";
	/**
	 * The statistics button shows a red dot until it has been clicked once since this number last went up. Raise it when
	 * the website has something new to show, so everyone sees the dot again.
	 */
	int STATS_NOTICE = 3;
	String KEY_SHARE = "shareTrades";
	String KEY_SHARE_DEATHS = "shareDeaths";
	String KEY_LOCAL_LOG = "saveLocalLog";
	String KEY_AUTO_OPEN = "autoOpenFromGe";
	String KEY_GE_SWITCH = "geSwitchPanel";
	String KEY_ITEM_MENU = "itemMenuOption";
	String KEY_PLAYER_MENU = "playerMenuOption";
	String KEY_SHOW_PROFIT = "showProfit";
	String KEY_STALE_HOURS = "staleHours";
	String KEY_FLIPS_GOLD = "flipsGold";
	String KEY_OFFER_NOTIFICATION = "offerNotification";
	/** Not a setting: set once the one-time chat hint has been considered for this install. */
	String KEY_HINT_SHOWN = "chatHintShown";
	/** Not a setting: set once the "open the sidebar for GE offers?" card has been shown. */
	String KEY_GE_OPEN_ASKED = "geOpenAsked";

	String THIRD_PARTY_WARNING = "This feature submits your IP address to a 3rd-party server not controlled or verified by RuneLite developers";

	@ConfigSection(
		name = "Data sharing",
		description = "Connecting to the Hardcore World Tool Kit server and sharing your trades",
		position = 0
	)
	String SECTION_SHARING = "sharing";

	@ConfigSection(
		name = "Panel",
		description = "Side panel behaviour",
		position = 1
	)
	String SECTION_PANEL = "panel";

	@ConfigSection(
		name = "Offer alerts",
		description = "How your open Hardcore World offers are compared with the market",
		position = 2
	)
	String SECTION_ALERTS = "alerts";

	@ConfigSection(
		name = "Local",
		description = "Data kept on this computer",
		position = 3
	)
	String SECTION_LOCAL = "local";

	@ConfigSection(
		name = "Death broadcasts",
		description = "Death broadcasts in the chatbox",
		position = 4
	)
	String SECTION_CHAT = "chat";
	String KEY_HIDE_DEATHS = "hideDeathsBelow";
	String KEY_WILDERNESS_DEATHS_ONLY = "wildernessDeathsOnly";
	String KEY_SHOW_FRIENDS_DEATHS = "showFriendsDeaths";
	String KEY_DEATH_HINT_SHOWN = "deathHintShown";

	@ConfigItem(
		keyName = KEY_HIDE_DEATHS,
		name = "Hide below level",
		description = "Hide death broadcasts of players under this total level. 0 shows them all. Your own death always shows",
		position = 0,
		section = SECTION_CHAT
	)
	@Range(max = 2376)
	default int hideDeathsBelow()
	{
		return 0;
	}

	@ConfigItem(
		keyName = KEY_WILDERNESS_DEATHS_ONLY,
		name = "Wilderness only",
		description = "Hide death broadcasts from outside the Wilderness. Your own death always shows",
		position = 1,
		section = SECTION_CHAT
	)
	default boolean wildernessDeathsOnly()
	{
		return false;
	}

	@ConfigItem(
		keyName = KEY_SHOW_FRIENDS_DEATHS,
		name = "Always show friends and clan",
		description = "Show the deaths of friends and clan mates whatever their total level or area",
		position = 2,
		section = SECTION_CHAT
	)
	default boolean showFriendsDeaths()
	{
		return true;
	}

	/**
	 * Opt-in to contacting the Hardcore World Tool Kit server at all (viewing market data and sharing trades).
	 */
	@ConfigItem(
		keyName = KEY_CONNECTED,
		name = "Connect to Hardcore World Tool Kit server",
		description = "Show Hardcore World market data from all plugin users and share your trades. Shared: item, price,"
			+ " quantity, time, a hashed account ID and a random install ID. Never your name. IP addresses are"
			+ " never stored.",
		warning = THIRD_PARTY_WARNING,
		position = 0,
		section = SECTION_SHARING
	)
	default boolean connected()
	{
		return false;
	}

	@ConfigItem(
		keyName = KEY_SHARE,
		name = "Share my trades",
		description = "While connected, upload your Hardcore World trades (never your name)",
		position = 1,
		section = SECTION_SHARING
	)
	default boolean shareTrades()
	{
		return true;
	}

	@ConfigItem(
		keyName = KEY_SHARE_DEATHS,
		name = "Share deaths",
		description = "While connected, upload the death broadcasts you see and where you die",
		position = 2,
		section = SECTION_SHARING
	)
	default boolean shareDeaths()
	{
		return true;
	}

	@ConfigItem(
		keyName = KEY_AUTO_OPEN,
		name = "Open item when setting up a GE offer",
		description = "Show the item in the side panel when you set up a buy or sell offer on a Hardcore World",
		position = 0,
		section = SECTION_PANEL
	)
	default boolean autoOpenFromGe()
	{
		return true;
	}

	@ConfigItem(
		keyName = KEY_GE_SWITCH,
		name = "Open the sidebar for GE offers",
		description = "Open the sidebar on this panel when you set up a GE offer. Off: the sidebar stays as it is, and the item is"
			+ " ready here when you open the panel yourself",
		position = 1,
		section = SECTION_PANEL
	)
	default boolean geSwitchPanel()
	{
		return true;
	}

	@ConfigItem(
		keyName = KEY_ITEM_MENU,
		name = "Right-click \"HC prices\"",
		description = "Add \"HC prices\" to the right-click menu of tradeable items",
		position = 2,
		section = SECTION_PANEL
	)
	default boolean itemMenuOption()
	{
		return true;
	}

	@ConfigItem(
		keyName = KEY_PLAYER_MENU,
		name = "Right-click \"HCW Hiscore\"",
		description = "Add \"HCW Hiscore\" to the right-click menu of players and chat names (only while connected)",
		position = 2,
		section = SECTION_PANEL
	)
	default boolean playerMenuOption()
	{
		return true;
	}

	@ConfigItem(
		keyName = KEY_SHOW_PROFIT,
		name = "Show profit",
		description = "Show your profit (today, 7 days, all time) in the side panel",
		position = 3,
		section = SECTION_PANEL
	)
	default boolean showProfit()
	{
		return false;
	}

	@Range(min = 100, max = 100000)
	@ConfigItem(
		keyName = KEY_FLIPS_GOLD,
		name = "Gold for flips (K)",
		description = "How much gold the Flips tab plans for, in thousands",
		position = 4,
		section = SECTION_PANEL
	)
	default int flipsGold()
	{
		return 1000;
	}

	@Range(min = 1, max = 72)
	@ConfigItem(
		keyName = KEY_STALE_HOURS,
		name = "Flag offers with no fill for (hours)",
		description = "Mark an open offer as stale when nothing of it has filled for this many hours",
		position = 0,
		section = SECTION_ALERTS
	)
	default int staleHours()
	{
		return 6;
	}

	@ConfigItem(
		keyName = KEY_OFFER_NOTIFICATION,
		name = "Notify when undercut or outbid",
		description = "While connected, notify when someone sells below your sell offer or bids above your buy offer",
		position = 1,
		section = SECTION_ALERTS
	)
	default Notification offerNotification()
	{
		return Notification.OFF;
	}

	@ConfigItem(
		keyName = KEY_LOCAL_LOG,
		name = "Save local trade log",
		description = "Keep a monthly file of your trades in this plugin's data folder (works without connecting)",
		position = 0,
		section = SECTION_LOCAL
	)
	default boolean saveLocalLog()
	{
		return true;
	}

	/** The last STATS_NOTICE the player clicked the statistics button for (its red dot shows while this is lower). */
	@ConfigItem(keyName = KEY_STATS_NOTICE_SEEN, name = "", description = "", hidden = true)
	default int statsNoticeSeen()
	{
		return 0;
	}

	/** True once the player answered the card asking whether GE offers should open the sidebar. */
	@ConfigItem(keyName = KEY_GE_OPEN_ASKED, name = "", description = "", hidden = true)
	default boolean geOpenAsked()
	{
		return false;
	}

	@ConfigItem(keyName = KEY_DEATH_HINT_SHOWN, name = "", description = "", hidden = true)
	default boolean deathHintShown()
	{
		return false;
	}
}
