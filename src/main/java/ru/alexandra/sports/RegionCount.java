package ru.alexandra.sports;

public final class RegionCount {
    private final String region;
    private final int count;

    public RegionCount(String region, int count) {
        this.region = region;
        this.count = count;
    }

    public String getRegion() { return region; }
    public int getCount() { return count; }
}
