package ru.alexandra.sports;

public final class SportObject {
    private final int sourceId;
    private final String name;
    private final String region;
    private final String municipality;
    private final String objectType;
    private final String address;
    private final int capacity;

    public SportObject(int sourceId, String name, String region, String municipality,
                       String objectType, String address, int capacity) {
        this.sourceId = sourceId;
        this.name = name;
        this.region = region;
        this.municipality = municipality;
        this.objectType = objectType;
        this.address = address;
        this.capacity = capacity;
    }

    public int getSourceId() { return sourceId; }
    public String getName() { return name; }
    public String getRegion() { return region; }
    public String getMunicipality() { return municipality; }
    public String getObjectType() { return objectType; }
    public String getAddress() { return address; }
    public int getCapacity() { return capacity; }
}
