package DataObjects.enumData;

public enum Station {

    SAIGON("Sài Gòn"),
    NHA_TRANG("Nha Trang"),
    HUE("Huế");

    private final String value;

    Station(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}