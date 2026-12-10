package club.range.model;

import club.range.util.Fmt;

/** Пакет клубных фишек для покупки на сайте. */
public class ChipPackage {
    private int id;
    private String name;
    private int chips;
    private int bonusChips;
    private int priceRub;
    private String description;
    private boolean popular;
    private boolean active = true;

    public int getTotalChips() { return chips + bonusChips; }
    public String getTotalChipsText() { return Fmt.num(getTotalChips()); }
    public String getChipsText() { return Fmt.num(chips); }
    public String getBonusText() { return Fmt.num(bonusChips); }
    public String getPriceText() { return Fmt.rub(priceRub); }
    /** Процент бонуса относительно основного количества фишек. */
    public int getBonusPercent() { return chips == 0 ? 0 : Math.round(bonusChips * 100f / chips); }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getChips() { return chips; }
    public void setChips(int chips) { this.chips = chips; }
    public int getBonusChips() { return bonusChips; }
    public void setBonusChips(int bonusChips) { this.bonusChips = bonusChips; }
    public int getPriceRub() { return priceRub; }
    public void setPriceRub(int priceRub) { this.priceRub = priceRub; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public boolean isPopular() { return popular; }
    public void setPopular(boolean popular) { this.popular = popular; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
