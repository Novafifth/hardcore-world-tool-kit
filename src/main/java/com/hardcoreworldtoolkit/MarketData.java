package com.hardcoreworldtoolkit;

import java.util.Collections;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import net.runelite.client.util.Text;

/**
 * Response bodies of the collection server's read API, parsed by Gson. Field names are the server's JSON contract.
 * Some fields aren't shown in the panel yet; they're kept to document what the server sends.
 * <p>
 * List fields default to empty when the server leaves them out. That only works while each class keeps its implicit
 * no-arg constructor, so don't add constructors or make the fields final.
 * <p>
 * Every class has value equality, so the panel can skip re-rendering when a refresh returns the same data.
 * <p>
 * Fields added for {@code ?include=trust,fill} are boxed and stay null when an older server leaves them out.
 */
public final class MarketData
{
	private MarketData()
	{
	}

	/**
	 * An item name from the server, as plain text: the server keeps what players' clients sent, so it is never trusted
	 * as markup (Swing renders text starting with "&lt;html&gt;" as HTML, which could even load remote images). Tags are
	 * removed and no angle bracket is left.
	 */
	static String plainName(String name)
	{
		if (name == null)
		{
			return null;
		}
		return Text.removeTags(name).replace("<", "").replace(">", "").trim();
	}

	@Getter
	@EqualsAndHashCode
	public static class Recent
	{
		private Stats stats;
		private List<FeedEvent> events = Collections.emptyList();
	}

	/** The estimated Hardcore : OSRS gold rate from Old school bond prices (v1/swap-rate). rate is null while unknown. */
	@Getter
	@EqualsAndHashCode
	public static class SwapRate
	{
		private Double rate;
		/** The rate at the highest / lowest recent Hardcore fill: the range. */
		private Double rateLow;
		private Double rateHigh;
		private long main;
		private long hardcore;
	}

	@Getter
	@EqualsAndHashCode
	public static class Stats
	{
		private int openBids;
		private int openAsks;
		private long units24;
		private long gp24;
		private int reporters24;
	}

	@Getter
	@EqualsAndHashCode
	public static class FeedEvent
	{
		private long id;
		private String kind;
		private String side;
		private int itemId;
		private String name;
		private int qty;
		private long price;
		private Long total;
		private long ts;
		private boolean late;
		/** When the server received the event (unix s). */
		private long receivedAt;
		/** Fills only, with ?include=trust: whether the fill is confirmed; null otherwise. */
		private Boolean confirmed;

		public String getName()
		{
			return plainName(name);
		}
	}

	@Getter
	@EqualsAndHashCode
	public static class ItemDetail
	{
		private int id;
		private String name;
		private Summary summary;
		private List<Trade> trades = Collections.emptyList();
		private Book book;

		public String getName()
		{
			return plainName(name);
		}
	}

	@Getter
	@EqualsAndHashCode
	public static class Summary
	{
		private Long lastBuy;
		private Long lastBuyTime;
		private Long lastSell;
		private Long lastSellTime;
		private long vol24;
		private Long avgBuy24;
		private Long avgSell24;
		private Long bestBid;
		private Long bestAsk;

		// ?include=trust (newer servers; null on older ones). "Confirmed" fills come from trusted sources at a normal
		// price, or were matched by an independent counterparty.
		/** Median price of recent confirmed fills, one vote per player; null when there aren't enough. */
		private Long trustedPrice;
		/** How many players' fills that median is based on. */
		private Integer trustedVotes;
		private Long trustedPriceTime;
		private Long confVol24;
		private Long unconfVol24;
		/** Best bid / ask among open offers from trusted sources near the trusted price. */
		private Long trustedBestBid;
		private Long trustedBestAsk;
		// ?include=fill: the latest live fills (GE History rows excluded).
		private Long lastFillBuy;
		private Long lastFillBuyTime;
		private Long lastFillSell;
		private Long lastFillSellTime;
		private Long confAvgBuy24;
		private Long confAvgSell24;
		private Long lastConfBuy;
		private Long lastConfBuyTime;
		private Long lastConfSell;
		private Long lastConfSellTime;
	}

	@Getter
	@EqualsAndHashCode
	public static class Trade
	{
		private String kind;
		private String side;
		private int qty;
		private long price;
		private long ts;
		private boolean late;
		/** Fills only, with ?include=trust: whether the fill is confirmed; null otherwise. */
		private Boolean confirmed;
	}

	@Getter
	@EqualsAndHashCode
	public static class Book
	{
		private List<Level> bids = Collections.emptyList();
		private List<Level> asks = Collections.emptyList();
	}

	@Getter
	@EqualsAndHashCode
	public static class Level
	{
		private long price;
		private int offers;
		private long qty;
	}

	@Getter
	@EqualsAndHashCode
	public static class Series
	{
		private String step;
		/** The range asked for (24h, 7d, ...). Older servers leave it out (null) and ignore the range parameter. */
		private String range;
		private List<Point> data = Collections.emptyList();
	}

	@Getter
	@EqualsAndHashCode
	public static class Point
	{
		private long timestamp;
		private Long avgBuy;
		private Long avgSell;
		private long buyVolume;
		private long sellVolume;
		// ?include=trust (null on older servers)
		private Long confAvgBuy;
		private Long confAvgSell;
		private Long confBuyVolume;
		private Long confSellVolume;
	}

	@Getter
	@EqualsAndHashCode
	public static class Flips
	{
		private long capital;
		private List<Flip> flips = Collections.emptyList();
	}

	@Getter
	@EqualsAndHashCode
	public static class Gaps
	{
		private List<Gap> gaps = Collections.emptyList();
	}

	@Getter
	@EqualsAndHashCode
	public static class Gap
	{
		private int id;
		private String name;
		private long wanted;
		private long offered;
		private long bid;
		private long revenue;
	}

	@Getter
	@EqualsAndHashCode
	public static class Flip
	{
		private int id;
		private String name;
		private long buy;
		private long sell;
		private int qty;
		private long profitLow;
		private long profitHigh;
	}

	/** GET v1/items: a summary per item. Older servers ignore the ids filter and return every item. */
	@Getter
	@EqualsAndHashCode
	public static class ItemsResponse
	{
		private long time;
		private List<ItemSummary> items = Collections.emptyList();
	}

	@Getter
	@EqualsAndHashCode
	public static class ItemSummary
	{
		private int id;
		private String name;
		private Long lastBuy;
		private Long lastBuyTime;
		private Long lastSell;
		private Long lastSellTime;
		private Long bestBid;
		private Long bestAsk;
		private int bids;
		private int asks;
		private long vol24;

		public String getName()
		{
			return plainName(name);
		}

		// ?include=trust (newer servers; null on older ones). "Confirmed" fills come from trusted sources at a normal
		// price, or were matched by an independent counterparty.
		/** Median price of recent confirmed fills, one vote per player; null when there aren't enough. */
		private Long trustedPrice;
		/** How many players' fills that median is based on. */
		private Integer trustedVotes;
		private Long trustedPriceTime;
		private Long confVol24;
		private Long unconfVol24;
		/** Best bid / ask among open offers from trusted sources near the trusted price. */
		private Long trustedBestBid;
		private Long trustedBestAsk;
		// ?include=fill: the latest live fills (GE History rows excluded).
		private Long lastFillBuy;
		private Long lastFillBuyTime;
		private Long lastFillSell;
		private Long lastFillSellTime;
	}

	@Getter
	@EqualsAndHashCode
	public static class Player
	{
		private String name;
		private int deaths;
		private int kills;
		private Integer killRank;
		private int bestStreak;
		private int liveStreak;
		private Death lastDeath;
		private Hiscores hiscores;
		private List<Death> recent = Collections.emptyList();
		private List<Grave> killers = Collections.emptyList();
		private List<Grave> regions = Collections.emptyList();

		public String getName()
		{
			return plainName(name);
		}
	}

	@Getter
	@EqualsAndHashCode
	public static class Death
	{
		private String kind;
		private long at;
		private String region;
		private String other;
		private boolean byPlayer;
		private Integer level;

		public String getOther()
		{
			return plainName(other);
		}
	}

	@Getter
	@EqualsAndHashCode
	public static class Graveyard
	{
		private List<Grave> recent = Collections.emptyList();
		private List<Grave> highest = Collections.emptyList();
		private List<Grave> topPlayers = Collections.emptyList();
	}

	@Getter
	@EqualsAndHashCode
	public static class Grave
	{
		private long at;
		private String region;
		private String victim;
		private Integer level;
		private String killer;
		private boolean byPlayer;
		private int kills;
		private int deaths;

		public String getVictim()
		{
			return plainName(victim);
		}

		public String getKiller()
		{
			return plainName(killer);
		}
	}

	@Getter
	@EqualsAndHashCode
	public static class Hiscores
	{
		private String status;
		private Integer total;
		private Integer combat;
		private Long rank;
		private List<Skill> skills = Collections.emptyList();
	}

	@Getter
	@EqualsAndHashCode
	public static class Skill
	{
		private String name;
		private int level;
	}
}
